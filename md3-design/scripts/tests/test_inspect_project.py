import contextlib
import hashlib
import io
import json
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parents[1]
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import inspect_project  # noqa: E402


def write_files(root: Path, files: dict[str, str]) -> None:
    for relative, content in files.items():
        path = root / relative
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8")


def tree_hash(root: Path) -> dict[str, str]:
    hashes = {}
    for path in sorted(root.rglob("*")):
        if path.is_file():
            relative = str(path.relative_to(root))
            hashes[relative] = hashlib.sha256(path.read_bytes()).hexdigest()
    return hashes


class InspectProjectTests(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.tmp = Path(self._tmp.name)

    def tearDown(self):
        self._tmp.cleanup()

    def _project(self, name: str, files: dict[str, str]) -> Path:
        root = self.tmp / name
        write_files(root, files)
        return root

    def test_detects_expressive_150(self):
        project = self._project(
            "expressive",
            {
                "app/build.gradle.kts": (
                    "dependencies {\n"
                    "    implementation(\"androidx.compose.material3:material3:1.5.0\")\n"
                    "}\n"
                )
            },
        )
        before = tree_hash(project)
        result = inspect_project.inspect_project(project)
        self.assertEqual(result["material3_version"], "1.5.0")
        self.assertEqual(result["capability_tier"], "expressive_supported")
        self.assertTrue(result["expressive_supported"])
        self.assertEqual(result["conflicts"], [])
        self.assertFalse(result["mutates_project"])
        self.assertEqual(before, tree_hash(project))

    def test_prerelease_150_is_unknown_not_expressive_supported(self):
        for suffix in ("alpha26", "beta01", "rc01"):
            with self.subTest(suffix=suffix):
                project = self._project(
                    f"prerelease-{suffix}",
                    {
                        "app/build.gradle.kts": (
                            "dependencies {\n"
                            f"    implementation(\"androidx.compose.material3:material3:1.5.0-{suffix}\")\n"
                            "}\n"
                        )
                    },
                )
                result = inspect_project.inspect_project(project)
                self.assertEqual(result["capability_tier"], "unknown")
                self.assertFalse(result["expressive_supported"])
                self.assertTrue(any("pre-release" in warning for warning in result["warnings"]))

    def test_stable_boundaries(self):
        for version, expected in (("1.4.9", "baseline_only"), ("1.5.0", "expressive_supported"), ("1.6.0", "expressive_supported")):
            with self.subTest(version=version):
                project = self._project(
                    f"boundary-{version}",
                    {
                        "app/build.gradle.kts": (
                            "dependencies {\n"
                            f"    implementation(\"androidx.compose.material3:material3:{version}\")\n"
                            "}\n"
                        )
                    },
                )
                result = inspect_project.inspect_project(project)
                self.assertEqual(result["capability_tier"], expected)

    def test_detects_baseline_131(self):
        project = self._project(
            "baseline",
            {
                "app/build.gradle": (
                    "dependencies {\n"
                    "    implementation 'androidx.compose.material3:material3:1.3.1'\n"
                    "}\n"
                )
            },
        )
        result = inspect_project.inspect_project(project)
        self.assertEqual(result["material3_version"], "1.3.1")
        self.assertEqual(result["capability_tier"], "baseline_only")
        self.assertFalse(result["expressive_supported"])

    def test_detects_version_catalog_alias(self):
        project = self._project(
            "catalog",
            {
                "gradle/libs.versions.toml": (
                    "[versions]\n"
                    "composeMaterial3 = \"1.5.0\"\n"
                    "[libraries]\n"
                    "compose-material3 = { group = \"androidx.compose.material3\", "
                    "name = \"material3\", version.ref = \"composeMaterial3\" }\n"
                ),
                "app/build.gradle.kts": (
                    "dependencies {\n"
                    "    implementation(libs.compose.material3)\n"
                    "}\n"
                ),
            },
        )
        result = inspect_project.inspect_project(project)
        self.assertEqual(result["material3_version"], "1.5.0")
        self.assertEqual(result["capability_tier"], "expressive_supported")

    def test_bom_only_reports_unknown_and_next_commands(self):
        project = self._project(
            "bom",
            {
                "app/build.gradle.kts": (
                    "dependencies {\n"
                    "    implementation(platform(\"androidx.compose:compose-bom:2026.11.00\"))\n"
                    "    implementation(\"androidx.compose.material3:material3\")\n"
                    "}\n"
                )
            },
        )
        result = inspect_project.inspect_project(project)
        self.assertEqual(result["capability_tier"], "unknown")
        self.assertEqual(result["bom_version"], "2026.11.00")
        self.assertTrue(result["next_commands"])
        self.assertTrue(any("dependencyInsight" in cmd for cmd in result["next_commands"]))
        self.assertTrue(any("BOM" in warning for warning in result["warnings"]))

    def test_conflicting_versions_request_dependency_insight_without_modifying_files(self):
        project = self._project(
            "conflict",
            {
                "build.gradle.kts": (
                    "dependencies {\n"
                    "    implementation(\"androidx.compose.material3:material3:1.5.0\")\n"
                    "}\n"
                ),
                "app/build.gradle": (
                    "dependencies {\n"
                    "    implementation 'androidx.compose.material3:material3:1.3.1'\n"
                    "}\n"
                ),
            },
        )
        before = tree_hash(project)
        result = inspect_project.inspect_project(project)
        self.assertEqual(result["capability_tier"], "unknown")
        self.assertIsNone(result["material3_version"])
        self.assertFalse(result["expressive_supported"])
        self.assertTrue(result["conflicts"])
        self.assertTrue(any("dependencyInsight" in cmd for cmd in result["next_commands"]))
        self.assertTrue(any("dependencyInsight" in warning for warning in result["warnings"]))
        self.assertEqual(before, tree_hash(project))

    def test_resolved_output_supplies_effective_version(self):
        project = self._project(
            "resolved",
            {
                "app/build.gradle.kts": (
                    "dependencies {\n"
                    "    implementation(platform(\"androidx.compose:compose-bom:2026.11.00\"))\n"
                    "    implementation(\"androidx.compose.material3:material3\")\n"
                    "}\n"
                )
            },
        )
        resolved = project / "resolved.txt"
        resolved.write_text(
            "+--- androidx.compose.material3:material3:1.3.1 -> 1.5.0\n", encoding="utf-8"
        )
        result = inspect_project.inspect_project(project, resolved_file=Path("resolved.txt"))
        self.assertEqual(result["resolved_versions"], ["1.5.0"])
        self.assertEqual(result["material3_version"], "1.5.0")
        self.assertEqual(result["capability_tier"], "expressive_supported")

    def test_cli_json_output(self):
        project = self._project(
            "cli",
            {
                "app/build.gradle.kts": (
                    "dependencies {\n"
                    "    implementation(\"androidx.compose.material3:material3:1.5.0\")\n"
                    "}\n"
                )
            },
        )
        stream = io.StringIO()
        with contextlib.redirect_stdout(stream):
            code = inspect_project.main([str(project), "--json"])
        self.assertEqual(code, 0)
        payload = json.loads(stream.getvalue())
        self.assertEqual(payload["capability_tier"], "expressive_supported")
        self.assertTrue(payload["read_only"])


if __name__ == "__main__":
    unittest.main()
