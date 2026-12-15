import contextlib
import io
import json
import os
import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parents[1]
PACKAGE_DIR = SCRIPTS_DIR.parent
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import install_essentials  # noqa: E402

ESSENTIALS_DIR = PACKAGE_DIR / "assets" / "essentials"
MANIFEST_PATH = ESSENTIALS_DIR / "manifest.json"
GROUP_FILES = {
    "grouped-settings": "ui/essentials/GroupedSettings.kt",
    "adaptive-list-detail": "ui/essentials/AdaptiveListDetail.kt",
    "floating-toolbar": "ui/essentials/FloatingPillToolbar.kt",
}


def tree_hashes(root: Path) -> dict[str, str]:
    return {
        str(p.relative_to(root)).replace("\\", "/"): install_essentials.sha256_file(p)
        for p in sorted(root.rglob("*"))
        if p.is_file()
    }


class InstallEssentialsTests(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.tmp = Path(self._tmp.name)
        self.module = self.tmp / "app"
        (self.module / "src" / "main").mkdir(parents=True)
        self.package = "com.acme.demo"
        self.package_dir = self.module / "src" / "main" / "kotlin" / "com" / "acme" / "demo"

    def tearDown(self):
        self._tmp.cleanup()

    def run_install(self, **kwargs):
        defaults = dict(
            module=self.module,
            package=self.package,
            groups=list(GROUP_FILES),
            manifest_path=MANIFEST_PATH,
            assets_dir=ESSENTIALS_DIR,
        )
        defaults.update(kwargs)
        return install_essentials.install(**defaults)

    def test_dry_run_writes_nothing(self):
        before = tree_hashes(self.tmp)
        result = self.run_install(dry_run=True)
        self.assertEqual(result["written"], 3)
        self.assertEqual(tree_hashes(self.tmp), before)
        self.assertFalse(self.package_dir.exists())

    def test_installs_all_groups_with_package_substitution(self):
        result = self.run_install()
        self.assertEqual(result["written"], 3)
        self.assertEqual(result["skipped"], 0)
        for rel in GROUP_FILES.values():
            dst = self.package_dir / rel
            self.assertTrue(dst.is_file(), dst)
            text = dst.read_text(encoding="utf-8")
            self.assertIn(f"package {self.package}.ui.essentials", text)
            self.assertNotIn("__PACKAGE__", text)
        self.assertFalse(list(self.package_dir.rglob(".md3-essentials-*.tmp")))

    def test_second_run_preserves_user_edits_without_force(self):
        self.run_install()
        target = self.package_dir / GROUP_FILES["grouped-settings"]
        target.write_text("// user edit\n" + target.read_text(encoding="utf-8"), encoding="utf-8")
        edited_hash = install_essentials.sha256_file(target)
        result = self.run_install()
        self.assertEqual(result["written"], 0)
        self.assertEqual(result["skipped"], 3)
        self.assertEqual(install_essentials.sha256_file(target), edited_hash)

    def test_only_selected_group_installed(self):
        result = self.run_install(groups=["floating-toolbar"])
        self.assertEqual(result["written"], 1)
        self.assertTrue((self.package_dir / GROUP_FILES["floating-toolbar"]).is_file())
        self.assertFalse((self.package_dir / GROUP_FILES["grouped-settings"]).exists())

    def test_force_replaces_regular_file_atomically(self):
        self.run_install()
        target = self.package_dir / GROUP_FILES["grouped-settings"]
        target.write_text("// stale\n", encoding="utf-8")
        before_names = sorted(p.name for p in target.parent.iterdir())
        result = self.run_install(force=True)
        self.assertEqual(result["written"], 3)
        self.assertIn(f"package {self.package}.ui.essentials", target.read_text(encoding="utf-8"))
        self.assertEqual(sorted(p.name for p in target.parent.iterdir()), before_names)

    def test_missing_manifest_source_fails_before_any_write(self):
        payload = json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))
        missing = "kotlin/DoesNotExist.kt"
        payload["groups"]["grouped-settings"]["files"][0]["source"] = missing
        payload["groups"]["grouped-settings"]["files"][0]["sha256"] = "0" * 64
        manifest = self.tmp / "broken-manifest.json"
        manifest.write_text(json.dumps(payload), encoding="utf-8")
        with self.assertRaises(install_essentials.InstallError) as ctx:
            self.run_install(manifest_path=manifest)
        self.assertIn("missing required source file", str(ctx.exception))
        self.assertFalse(self.package_dir.exists())

    def test_manifest_hash_mismatch_fails_before_any_write(self):
        payload = json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))
        payload["groups"]["grouped-settings"]["files"][0]["sha256"] = "0" * 64
        manifest = self.tmp / "bad-hash-manifest.json"
        manifest.write_text(json.dumps(payload), encoding="utf-8")
        with self.assertRaises(install_essentials.InstallError) as ctx:
            self.run_install(manifest_path=manifest)
        self.assertIn("hash mismatch", str(ctx.exception))
        self.assertFalse(self.package_dir.exists())

    def test_cli_returns_nonzero_when_group_sources_missing(self):
        payload = json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))
        payload["groups"]["grouped-settings"]["files"] = []
        manifest = self.tmp / "empty-group.json"
        manifest.write_text(json.dumps(payload), encoding="utf-8")
        err = io.StringIO()
        with contextlib.redirect_stderr(err), contextlib.redirect_stdout(io.StringIO()):
            code = install_essentials.main(
                [
                    "--module", str(self.module),
                    "--package", self.package,
                    "--manifest", str(manifest),
                    "--assets", str(ESSENTIALS_DIR),
                ]
            )
        self.assertEqual(code, 2)
        self.assertIn("no source files", err.getvalue())
        self.assertFalse(self.package_dir.exists())

    def test_rejects_symlink_file_escape_and_keeps_external_hash(self):
        external = self.tmp / "outside.txt"
        external.write_text("do not touch", encoding="utf-8")
        before = install_essentials.sha256_file(external)
        target = self.package_dir / GROUP_FILES["grouped-settings"]
        target.parent.mkdir(parents=True, exist_ok=True)
        try:
            os.symlink(external, target)
        except (OSError, NotImplementedError):
            self.skipTest("symlinks unavailable on this host")
        with self.assertRaises(install_essentials.InstallError) as ctx:
            self.run_install(force=True)
        self.assertIn("symlink/junction", str(ctx.exception))
        self.assertEqual(install_essentials.sha256_file(external), before)
        self.assertFalse((self.package_dir / GROUP_FILES["adaptive-list-detail"]).exists())

    def test_rejects_symlink_directory_escape_and_keeps_external_hash(self):
        outside_dir = self.tmp / "outside_dir"
        outside_dir.mkdir()
        (self.package_dir / "ui").mkdir(parents=True)
        try:
            os.symlink(outside_dir, self.package_dir / "ui" / "essentials", target_is_directory=True)
        except (OSError, NotImplementedError):
            self.skipTest("directory symlinks unavailable on this host")
        with self.assertRaises(install_essentials.InstallError) as ctx:
            self.run_install()
        self.assertIn("symlink/junction", str(ctx.exception))
        self.assertEqual(list(outside_dir.iterdir()), [])

    @unittest.skipUnless(os.name == "nt", "NTFS junction test only runs on Windows")
    def test_rejects_junction_escape_and_keeps_external_hash(self):
        outside_dir = self.tmp / "outside_junction_target"
        outside_dir.mkdir()
        (self.package_dir / "ui").mkdir(parents=True)
        junction = self.package_dir / "ui" / "essentials"
        subprocess.run(
            ["cmd", "/c", "mklink", "/J", str(junction), str(outside_dir)],
            check=True,
            capture_output=True,
        )
        try:
            with self.assertRaises(install_essentials.InstallError) as ctx:
                self.run_install(force=True)
            self.assertIn("symlink/junction", str(ctx.exception))
            self.assertEqual(list(outside_dir.iterdir()), [])
        finally:
            if junction.exists():
                junction.rmdir()

    def test_hard_link_destination_replacement_leaves_other_link_unchanged(self):
        self.run_install()
        target = self.package_dir / GROUP_FILES["grouped-settings"]
        other = self.tmp / "external-hardlink.kt"
        try:
            os.link(target, other)
        except OSError:
            self.skipTest("hard links unavailable on this host")
        target.write_text("// stale\n", encoding="utf-8")
        other_before = install_essentials.sha256_file(other)
        self.assertGreaterEqual(os.stat(other).st_nlink, 2)

        self.run_install(force=True)
        self.assertEqual(install_essentials.sha256_file(other), other_before)
        self.assertEqual(other.read_text(encoding="utf-8"), "// stale\n")
        self.assertIn(f"package {self.package}.ui.essentials", target.read_text(encoding="utf-8"))

    def test_rejects_non_regular_destination(self):
        target = self.package_dir / GROUP_FILES["grouped-settings"]
        target.mkdir(parents=True)
        with self.assertRaises(install_essentials.InstallError) as ctx:
            self.run_install(force=True)
        self.assertIn("not a regular file", str(ctx.exception))

    def test_installs_from_copied_package_into_empty_module(self):
        packaged = self.tmp / "packaged-skill"
        shutil.copytree(
            PACKAGE_DIR,
            packaged,
            ignore=shutil.ignore_patterns("tests", "__pycache__"),
        )
        module = self.tmp / "fresh-module"
        (module / "src" / "main").mkdir(parents=True)
        script = packaged / "scripts" / "install_essentials.py"
        # Execute the copied script so asset resolution is relative to the package.
        proc = subprocess.run(
            [sys.executable, str(script), "--module", str(module), "--package", "com.fresh.app"],
            capture_output=True,
            text=True,
        )
        self.assertEqual(proc.returncode, 0, proc.stderr)
        self.assertIn("3 written", proc.stdout)
        dst = module / "src" / "main" / "kotlin" / "com" / "fresh" / "app" / GROUP_FILES["floating-toolbar"]
        self.assertIn("package com.fresh.app.ui.essentials", dst.read_text(encoding="utf-8"))

    def test_rejects_bad_package_and_missing_src_main(self):
        with self.assertRaises(install_essentials.InstallError):
            self.run_install(package="NotAPackage")
        with self.assertRaises(install_essentials.InstallError):
            install_essentials.install(
                module=self.tmp,
                package=self.package,
                groups=["grouped-settings"],
                manifest_path=MANIFEST_PATH,
                assets_dir=ESSENTIALS_DIR,
            )


if __name__ == "__main__":
    unittest.main()
