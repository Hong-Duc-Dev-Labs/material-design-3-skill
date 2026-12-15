import contextlib
import hashlib
import io
import json
import os
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parents[1]
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import update_references  # noqa: E402


def write_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2), encoding="utf-8")


def file_hash(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


class UpdateReferencesTests(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.tmp = Path(self._tmp.name)
        self.old_path = self.tmp / "old.json"
        self.new_path = self.tmp / "new.json"
        self.old_data = {
            "read_date": "2026-12-15",
            "pages": {
                "buttons": {
                    "title": "Buttons",
                    "url": "https://m3.material.io/components/buttons/overview",
                    "text": "Buttons\nOld copy",
                },
                "cards": {
                    "title": "Cards",
                    "url": "https://m3.material.io/components/cards/overview",
                    "text": "Cards copy",
                },
                "removed-slug": {
                    "title": "Removed",
                    "url": "https://m3.material.io/components/removed-slug/overview",
                    "text": "Removed copy",
                },
            },
        }
        self.new_data = {
            "read_date": "2026-12-16",
            "pages": {
                "buttons": {
                    "title": "Buttons updated",
                    "url": "https://m3.material.io/components/buttons/overview",
                    "text": "Buttons\nNew copy",
                },
                "cards": {
                    "title": "Cards",
                    "url": "https://m3.material.io/components/cards/overview",
                    "text": "Cards copy",
                },
                "added-slug": {
                    "title": "Added",
                    "url": "https://m3.material.io/components/added-slug/overview",
                    "text": "Added copy",
                },
            },
        }
        write_json(self.old_path, self.old_data)
        write_json(self.new_path, self.new_data)

    def tearDown(self):
        self._tmp.cleanup()

    def test_diff_snapshots_identifies_add_change_remove(self):
        diff = update_references.diff_snapshots(self.old_data, self.new_data)
        self.assertEqual([item["slug"] for item in diff["added"]], ["added-slug"])
        self.assertEqual([item["slug"] for item in diff["removed"]], ["removed-slug"])
        self.assertEqual([item["slug"] for item in diff["changed"]], ["buttons"])
        changes = diff["changed"][0]["changes"]
        self.assertTrue(any(change.startswith("title:") for change in changes))
        self.assertTrue(any(change.startswith("text: changed") for change in changes))
        self.assertEqual(diff["summary"], {"added": 1, "changed": 1, "removed": 1})
        self.assertTrue(diff["manual_review_required"])
        self.assertFalse(diff["references_modified"])
        self.assertEqual(diff["changed"][0]["details"]["text_first_diff"]["old"], "Old copy")
        self.assertEqual(diff["changed"][0]["details"]["text_first_diff"]["new"], "New copy")

    def test_cli_markdown_output_does_not_mutate_snapshots(self):
        old_hash = file_hash(self.old_path)
        new_hash = file_hash(self.new_path)
        stream = io.StringIO()
        with contextlib.redirect_stdout(stream):
            code = update_references.main(["--old", str(self.old_path), "--new", str(self.new_path)])
        self.assertEqual(code, 0)
        output = stream.getvalue()
        self.assertIn("# Reference snapshot diff report", output)
        self.assertIn("Manual review required", output)
        self.assertIn("added-slug", output)
        self.assertIn("removed-slug", output)
        self.assertIn("buttons", output)
        self.assertIn("Added: 1", output)
        self.assertIn("Changed: 1", output)
        self.assertIn("Removed: 1", output)
        self.assertEqual(old_hash, file_hash(self.old_path))
        self.assertEqual(new_hash, file_hash(self.new_path))

    def test_cli_json_output(self):
        stream = io.StringIO()
        with contextlib.redirect_stdout(stream):
            code = update_references.main(
                ["--old", str(self.old_path), "--new", str(self.new_path), "--json"]
            )
        self.assertEqual(code, 0)
        payload = json.loads(stream.getvalue())
        self.assertEqual(payload["summary"], {"added": 1, "changed": 1, "removed": 1})

    def test_refuses_to_write_report_inside_references_dir(self):
        refs = self.tmp / "references"
        refs.mkdir()
        out_inside = refs / "catalog.json"
        err = io.StringIO()
        with contextlib.redirect_stderr(err):
            code = update_references.main(
                [
                    "--old",
                    str(self.old_path),
                    "--new",
                    str(self.new_path),
                    "--out",
                    str(out_inside),
                    "--references-dir",
                    str(refs),
                ]
            )
        self.assertEqual(code, 2)
        self.assertFalse(out_inside.exists())
        self.assertIn("refusing", err.getvalue().lower())

    def test_writes_report_outside_references_dir(self):
        refs = self.tmp / "references"
        refs.mkdir()
        out = self.tmp / "review" / "diff.md"
        stream = io.StringIO()
        with contextlib.redirect_stdout(stream):
            code = update_references.main(
                [
                    "--old",
                    str(self.old_path),
                    "--new",
                    str(self.new_path),
                    "--out",
                    str(out),
                    "--references-dir",
                    str(refs),
                ]
            )
        self.assertEqual(code, 0)
        self.assertTrue(out.exists())
        report = out.read_text(encoding="utf-8")
        self.assertIn("added-slug", report)
        self.assertIn("Manual review required", report)
        self.assertEqual(list(refs.iterdir()), [])

    def test_refuses_to_write_through_hardlink_to_input_snapshot(self):
        out = self.tmp / "hardlinked-report.md"
        try:
            os.link(self.old_path, out)
        except OSError as exc:
            self.skipTest(f"hard links unavailable: {exc}")
        old_hash = file_hash(self.old_path)
        err = io.StringIO()
        with contextlib.redirect_stderr(err):
            code = update_references.main(
                ["--old", str(self.old_path), "--new", str(self.new_path), "--out", str(out)]
            )
        self.assertEqual(code, 2)
        self.assertIn("refusing", err.getvalue().lower())
        self.assertEqual(old_hash, file_hash(self.old_path))

    def test_refuses_to_write_through_hardlink_to_protected_reference(self):
        refs = self.tmp / "references"
        refs.mkdir()
        protected = refs / "catalog.json"
        protected.write_text('{"keep": true}', encoding="utf-8")
        out = self.tmp / "alias.md"
        try:
            os.link(protected, out)
        except OSError as exc:
            self.skipTest(f"hard links unavailable: {exc}")
        protected_hash = file_hash(protected)
        err = io.StringIO()
        with contextlib.redirect_stderr(err):
            code = update_references.main(
                [
                    "--old",
                    str(self.old_path),
                    "--new",
                    str(self.new_path),
                    "--out",
                    str(out),
                    "--references-dir",
                    str(refs),
                ]
            )
        self.assertEqual(code, 2)
        self.assertIn("multiply-linked", err.getvalue().lower())
        self.assertEqual(protected_hash, file_hash(protected))

    def test_atomic_write_leaves_no_temp_files(self):
        out = self.tmp / "review" / "diff.md"
        stream = io.StringIO()
        with contextlib.redirect_stdout(stream):
            code = update_references.main(
                ["--old", str(self.old_path), "--new", str(self.new_path), "--out", str(out)]
            )
        self.assertEqual(code, 0)
        self.assertTrue(out.exists())
        self.assertEqual(sorted(p.name for p in out.parent.iterdir()), ["diff.md"])

    def test_missing_input_returns_error(self):
        err = io.StringIO()
        with contextlib.redirect_stderr(err):
            code = update_references.main(
                ["--old", str(self.tmp / "missing.json"), "--new", str(self.new_path)]
            )
        self.assertEqual(code, 2)


if __name__ == "__main__":
    unittest.main()
