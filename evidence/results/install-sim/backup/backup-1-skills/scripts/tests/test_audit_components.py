import contextlib
import io
import json
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parents[1]
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import audit_components  # noqa: E402


class AuditComponentsTests(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.tmp = Path(self._tmp.name)

    def tearDown(self):
        self._tmp.cleanup()

    def _write(self, name: str, content: str) -> Path:
        path = self.tmp / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8")
        return path

    def _audit(self, paths: list[Path], tier: str = "expressive_supported") -> dict:
        files = audit_components.collect_kotlin_files([str(p) for p in paths])
        return audit_components.audit_files(files, tier=tier)

    def test_flags_deprecated_and_discouraged_apis_with_locations(self):
        path = self._write(
            "DeprecatedApis.kt",
            "\n".join(
                [
                    "package demo",
                    "import androidx.compose.material3.BottomAppBar",
                    "import androidx.compose.material3.SegmentedButton",
                    "import androidx.compose.material3.LocalMotionScheme",
                    "import androidx.compose.material3.SplitButton",
                    "",
                    "fun Demo() {",
                    "    BottomAppBar { }",
                    "    SegmentedButton(selected = true, onClick = {}, shape = SegmentedButtonDefaults.itemShape(0, 1)) { }",
                    "    val scheme = LocalMotionScheme.current",
                    "    SplitButton(leadingButton = {}, trailingButton = {})",
                    "}",
                    "",
                ]
            ),
        )
        result = self._audit([path])
        findings = result["findings"]
        symbols = {finding["symbol"] for finding in findings}
        self.assertIn("BottomAppBar", symbols)
        self.assertIn("SegmentedButton", symbols)
        self.assertIn("LocalMotionScheme", symbols)
        self.assertIn("SplitButton", symbols)
        for finding in findings:
            self.assertIn("file", finding)
            self.assertIsInstance(finding["line"], int)
            self.assertGreater(finding["line"], 0)
            self.assertTrue(finding["reason"])
            self.assertTrue(finding["suggestion"])
        bottom = next(f for f in findings if f["symbol"] == "BottomAppBar")
        self.assertEqual(bottom["line"], 8)
        self.assertIn("no longer recommended", bottom["reason"].lower())
        split_layout = next(f for f in findings if f["symbol"] == "SplitButton")
        self.assertEqual(split_layout["kind"], "alpha_only_removed")
        self.assertIn("SplitButtonLayout", split_layout["suggestion"])

    def test_detects_import_alias_usage(self):
        path = self._write(
            "Alias.kt",
            "\n".join(
                [
                    "package demo",
                    "import androidx.compose.material3.BottomAppBar as LegacyBar",
                    "",
                    "fun Screen() {",
                    "    LegacyBar { }",
                    "}",
                    "",
                ]
            ),
        )
        result = self._audit([path])
        bottom_findings = [f for f in result["findings"] if f["symbol"] == "BottomAppBar"]
        self.assertEqual(len(bottom_findings), 1)
        finding = bottom_findings[0]
        self.assertTrue(finding["via_alias"])
        self.assertEqual(finding["matched_token"], "LegacyBar")
        self.assertEqual(finding["line"], 5)

    def test_detects_simple_wrapper_and_call_sites(self):
        path = self._write(
            "Wrapper.kt",
            "\n".join(
                [
                    "package demo",
                    "import androidx.compose.material3.SegmentedButton",
                    "",
                    "@Composable",
                    "fun LegacySegments() {",
                    "    SegmentedButton(selected = true, onClick = {}, shape = SegmentedButtonDefaults.itemShape(0, 1)) { }",
                    "}",
                    "",
                    "fun Screen() {",
                    "    LegacySegments()",
                    "}",
                    "",
                ]
            ),
        )
        result = self._audit([path])
        kinds = {(f["kind"], f["symbol"]) for f in result["findings"]}
        self.assertIn(("wrapper_definition", "LegacySegments"), kinds)
        self.assertIn(("wrapper_call", "LegacySegments"), kinds)
        wrapper_def = next(
            f for f in result["findings"] if f["kind"] == "wrapper_definition" and f["symbol"] == "LegacySegments"
        )
        self.assertEqual(wrapper_def["line"], 5)
        self.assertIn("SegmentedButton", wrapper_def["wrapped_symbols"])
        call = next(f for f in result["findings"] if f["kind"] == "wrapper_call" and f["symbol"] == "LegacySegments")
        self.assertEqual(call["line"], 10)

    def test_wrapper_detection_across_files(self):
        wrapper_file = self._write(
            "Wrappers.kt",
            "\n".join(
                [
                    "package demo",
                    "import androidx.compose.material3.BottomAppBar",
                    "@Composable",
                    "fun LegacyBottomBar() {",
                    "    BottomAppBar { }",
                    "}",
                    "",
                ]
            ),
        )
        caller_file = self._write(
            "Caller.kt",
            "\n".join(
                [
                    "package demo",
                    "fun Screen() {",
                    "    LegacyBottomBar()",
                    "}",
                    "",
                ]
            ),
        )
        result = self._audit([wrapper_file, caller_file])
        call_findings = [f for f in result["findings"] if f["kind"] == "wrapper_call"]
        self.assertEqual(len(call_findings), 1)
        self.assertTrue(call_findings[0]["file"].endswith("Caller.kt"))
        self.assertEqual(call_findings[0]["line"], 3)

    def test_does_not_flag_switch_checkbox_radio_button(self):
        path = self._write(
            "Settings.kt",
            "\n".join(
                [
                    "package demo",
                    "import androidx.compose.material3.Switch",
                    "import androidx.compose.material3.Checkbox",
                    "import androidx.compose.material3.RadioButton",
                    "",
                    "@Composable",
                    "fun NotificationSettings(notificationsEnabled: Boolean, checked: Boolean, selected: Boolean) {",
                    "    Switch(checked = notificationsEnabled, onCheckedChange = {})",
                    "    Checkbox(checked = checked, onCheckedChange = {})",
                    "    RadioButton(selected = selected, onClick = {})",
                    "}",
                    "",
                ]
            ),
        )
        result = self._audit([path])
        self.assertEqual(result["findings"], [])
        self.assertIn("Switch", result["still_valid_traditional"])

    def test_aliased_switch_is_not_flagged(self):
        path = self._write(
            "NotificationSwitch.kt",
            "\n".join(
                [
                    "package demo",
                    "import androidx.compose.material3.Switch as NotificationSwitch",
                    "",
                    "@Composable",
                    "fun NotificationToggle(enabled: Boolean, onChange: (Boolean) -> Unit) {",
                    "    NotificationSwitch(checked = enabled, onCheckedChange = onChange)",
                    "}",
                    "",
                ]
            ),
        )
        result = self._audit([path])
        self.assertEqual(result["findings"], [])

    def test_baseline_tier_suppresses_expressive_only_recommendations(self):
        path = self._write(
            "Baseline.kt",
            "\n".join(
                [
                    "package demo",
                    "import androidx.compose.material3.BottomAppBar",
                    "import androidx.compose.material3.SegmentedButton",
                    "import androidx.compose.material3.LocalMotionScheme",
                    "import androidx.compose.material3.SplitButton",
                    "",
                    "fun Screen() {",
                    "    BottomAppBar { }",
                    "    SegmentedButton(selected = true, onClick = {}, shape = SegmentedButtonDefaults.itemShape(0, 1)) { }",
                    "    val scheme = LocalMotionScheme.current",
                    "    SplitButton(leadingButton = {}, trailingButton = {})",
                    "}",
                    "",
                ]
            ),
        )
        result = self._audit([path], tier="baseline_only")
        symbols = {f["symbol"] for f in result["findings"]}
        self.assertNotIn("BottomAppBar", symbols)
        self.assertNotIn("SegmentedButton", symbols)
        self.assertIn("LocalMotionScheme", symbols)
        self.assertNotIn("SplitButton", symbols)

    def test_ignores_comments_and_strings(self):
        path = self._write(
            "Comments.kt",
            "\n".join(
                [
                    "package demo",
                    "// BottomAppBar and SegmentedButton are mentioned here",
                    "/* LocalMotionScheme and SplitButtonLayout in a block comment */",
                    "val note = \"BottomAppBar LocalMotionScheme\"",
                    "fun Example() { println(\"SegmentedButton\") }",
                    "",
                ]
            ),
        )
        result = self._audit([path])
        self.assertEqual(result["findings"], [])

    def test_cli_json_and_strict_exit_codes(self):
        clean = self._write(
            "Clean.kt",
            "package demo\nimport androidx.compose.material3.Switch\nfun Screen() { Switch(checked = true, onCheckedChange = {}) }\n",
        )
        dirty = self._write(
            "Dirty.kt",
            "package demo\nimport androidx.compose.material3.LocalMotionScheme\nfun Screen() { val s = LocalMotionScheme.current }\n",
        )
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            code = audit_components.main([str(clean), "--json", "--strict"])
        self.assertEqual(code, 0)
        payload = json.loads(out.getvalue())
        self.assertEqual(payload["findings"], [])

        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            code = audit_components.main([str(dirty), "--json", "--strict", "--tier", "expressive_supported"])
        self.assertEqual(code, 1)
        payload = json.loads(out.getvalue())
        self.assertEqual(payload["findings"][0]["symbol"], "LocalMotionScheme")

        text_out = io.StringIO()
        with contextlib.redirect_stdout(text_out):
            code = audit_components.main([str(dirty), "--tier", "expressive_supported"])
        self.assertEqual(code, 0)
        self.assertIn("Dirty.kt:", text_out.getvalue())
        self.assertIn("Suggestion:", text_out.getvalue())


if __name__ == "__main__":
    unittest.main()
