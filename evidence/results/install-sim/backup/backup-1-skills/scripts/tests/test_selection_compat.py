import contextlib
import io
import json
import sys
import unittest
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parents[1]
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import lookup_component  # noqa: E402

CATALOG_PATH = SCRIPTS_DIR.parent / "references" / "components" / "catalog.json"


class SelectionCompatibilityTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.catalog = lookup_component.load_catalog(CATALOG_PATH)
        cls.by_id = lookup_component.components_by_id(cls.catalog)

    def test_save_with_options_branches_are_distinct(self):
        expressive = lookup_component.select_task(self.catalog, "Save with options", "expressive_supported")
        baseline = lookup_component.select_task(self.catalog, "Save with options", "baseline_only")

        self.assertIsNotNone(expressive)
        self.assertIsNotNone(baseline)
        self.assertEqual(expressive["rule_id"], "save-with-options")
        self.assertEqual(baseline["rule_id"], "save-with-options")

        expressive_ids = [brief["id"] for brief in expressive["components"]]
        baseline_ids = [brief["id"] for brief in baseline["components"]]

        # Expressive branch must select SplitButtonLayout, not collapse to fallback.
        self.assertEqual(expressive["branch"]["components"], ["split-button"])
        self.assertIn("SplitButtonLayout", expressive["branch"]["symbols"])
        self.assertEqual(expressive_ids, ["split-button"])
        self.assertNotIn("buttons", expressive_ids)
        self.assertNotIn("menus", expressive_ids)

        # Baseline branch must select Button + DropdownMenu fallback.
        self.assertEqual(sorted(baseline["branch"]["components"]), ["buttons", "menus"])
        self.assertIn("Button", baseline["branch"]["symbols"])
        self.assertIn("DropdownMenu", baseline["branch"]["symbols"])
        self.assertEqual(sorted(baseline_ids), ["buttons", "menus"])

        # The two branches must never be identical (regression guard against fallback collapse).
        self.assertNotEqual(set(expressive_ids), set(baseline_ids))
        self.assertNotEqual(expressive["branch"]["symbols"], baseline["branch"]["symbols"])

        expressive_compose = expressive["components"][0]["compose"]
        self.assertEqual(expressive_compose["symbol"], "SplitButtonLayout")
        self.assertEqual(expressive_compose["import"], "androidx.compose.material3.SplitButtonLayout")
        self.assertIsNone(expressive_compose["opt_in"])
        baseline_buttons = next(b for b in baseline["components"] if b["id"] == "buttons")
        baseline_menus = next(b for b in baseline["components"] if b["id"] == "menus")
        self.assertEqual(baseline_buttons["compose"]["symbol"], "Button")
        self.assertEqual(baseline_menus["compose"]["symbol"], "DropdownMenu")
        self.assertIn("DropdownMenu", baseline_menus["compose"]["minimal_snippet"])
        self.assertIn("DropdownMenu", baseline_menus["compose"]["fallback"]["minimal_snippet"])

    def test_save_with_options_unknown_requires_inspection(self):
        unknown = lookup_component.select_task(self.catalog, "Save with options", "unknown")
        self.assertIsNotNone(unknown)
        self.assertEqual(sorted(unknown["branch"]["components"]), ["buttons", "menus"])
        self.assertIn("inspect_project.py", unknown["branch"]["note"])
        self.assertNotIn("split-button", unknown["branch"]["components"])

    def test_toggle_notifications_accepts_switch_on_all_tiers(self):
        for tier in ("expressive_supported", "baseline_only", "unknown"):
            result = lookup_component.select_task(self.catalog, "Toggle notifications", tier)
            self.assertIsNotNone(result, tier)
            self.assertEqual(result["branch"]["components"], ["switch"], tier)
            self.assertIn("Switch", result["branch"]["symbols"], tier)
            ids = [brief["id"] for brief in result["components"]]
            self.assertEqual(ids, ["switch"], tier)
            compose = result["components"][0]["compose"]
            self.assertEqual(compose["symbol"], "Switch")
            self.assertEqual(compose["status"], "official")
        switch_entry = self.by_id["switch"]
        self.assertEqual(switch_entry["expressive_status"], "baseline")
        self.assertIn("must not flag Switch", switch_entry["compose"]["notes"])

    def test_lookup_by_id_returns_exact_import_opt_in_snippet_motion_fallback(self):
        briefs = lookup_component.lookup_by_ids(self.catalog, ["split-button"], "baseline_only")
        self.assertEqual(len(briefs), 1)
        brief = briefs[0]
        compose = brief["compose"]
        self.assertEqual(compose["import"], "androidx.compose.material3.SplitButtonLayout")
        self.assertEqual(compose["fallback"]["import"], "androidx.compose.material3.Button")
        self.assertIn("DropdownMenu", compose["fallback"]["minimal_snippet"])
        self.assertIn("MaterialTheme.motionScheme", brief["motion"]["compose_api"])
        self.assertIn("spring(dampingRatio", brief["motion"]["fallback"])
        self.assertIn("baseline_only", brief["tier_guidance"])

    def test_lookup_category_and_intent_limit_results(self):
        navigation = lookup_component.lookup_category(self.catalog, "navigation", "unknown", limit=3)
        self.assertGreater(len(navigation), 0)
        self.assertLessEqual(len(navigation), 3)
        for brief in navigation:
            self.assertEqual(brief["category"], "navigation")
            self.assertIn("import", brief["compose"])
            self.assertIn("fallback", brief["compose"])

        matches = lookup_component.lookup_intent(self.catalog, "confirm destructive action", "expressive_supported", limit=4)
        self.assertGreater(len(matches), 0)
        self.assertLessEqual(len(matches), 4)
        brief, matched = matches[0]
        self.assertTrue(matched)
        for field in ("compose", "motion", "alternatives", "states"):
            self.assertIn(field, brief)

    def test_all_task_rule_components_exist(self):
        for rule in self.catalog["task_rules"]:
            for tier, branch in rule["branches"].items():
                for cid in branch["components"]:
                    self.assertIn(cid, self.by_id, f"{rule['id']}/{tier} missing {cid}")

    def test_lookup_cli_text_and_json(self):
        stream = io.StringIO()
        with contextlib.redirect_stdout(stream):
            code = lookup_component.main(
                ["--id", "split-button", "--tier", "expressive_supported", "--catalog", str(CATALOG_PATH)]
            )
        self.assertEqual(code, 0)
        text = stream.getvalue()
        self.assertIn("androidx.compose.material3.SplitButtonLayout", text)
        self.assertIn("fallback", text.lower())
        self.assertIn("spring(dampingRatio", text)

        json_stream = io.StringIO()
        with contextlib.redirect_stdout(json_stream):
            code = lookup_component.main(
                [
                    "--task",
                    "Save with options",
                    "--tier",
                    "expressive_supported",
                    "--catalog",
                    str(CATALOG_PATH),
                    "--json",
                ]
            )
        self.assertEqual(code, 0)
        payload = json.loads(json_stream.getvalue())
        self.assertEqual(payload["branch"]["components"], ["split-button"])
        self.assertEqual(payload["components"][0]["compose"]["symbol"], "SplitButtonLayout")

        baseline_stream = io.StringIO()
        with contextlib.redirect_stdout(baseline_stream):
            code = lookup_component.main(
                [
                    "--task",
                    "Save with options",
                    "--tier",
                    "baseline_only",
                    "--catalog",
                    str(CATALOG_PATH),
                    "--json",
                ]
            )
        self.assertEqual(code, 0)
        baseline_payload = json.loads(baseline_stream.getvalue())
        self.assertEqual(sorted(baseline_payload["branch"]["components"]), ["buttons", "menus"])


if __name__ == "__main__":
    unittest.main()
