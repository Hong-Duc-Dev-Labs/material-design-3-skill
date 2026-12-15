import contextlib
import copy
import io
import json
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parents[1]
PACKAGE_DIR = SCRIPTS_DIR.parent
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import validate_catalog  # noqa: E402

CATALOG_PATH = PACKAGE_DIR / "references" / "components" / "catalog.json"
REFERENCES_DIR = PACKAGE_DIR / "references"


def write_json(path: Path, data: dict) -> None:
    path.write_text(json.dumps(data, indent=2), encoding="utf-8")


class ValidateCatalogTests(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.tmp = Path(self._tmp.name)
        self.base_data = json.loads(CATALOG_PATH.read_text(encoding="utf-8"))

    def tearDown(self):
        self._tmp.cleanup()

    def _write_variant(self, data: dict) -> Path:
        path = self.tmp / "catalog.json"
        write_json(path, data)
        return path

    def test_real_catalog_passes(self):
        result = validate_catalog.validate_catalog(CATALOG_PATH, references_dir=REFERENCES_DIR)
        self.assertTrue(result["ok"], result["errors"])
        self.assertEqual(result["errors"], [])
        self.assertGreaterEqual(result["summary"]["components"], 36)
        self.assertEqual(result["summary"]["snapshot_slugs"], 36)

    def test_cli_returns_zero_on_real_catalog(self):
        stream = io.StringIO()
        with contextlib.redirect_stdout(stream):
            code = validate_catalog.main(["--catalog", str(CATALOG_PATH), "--references-dir", str(REFERENCES_DIR)])
        self.assertEqual(code, 0)
        self.assertIn("PASS", stream.getvalue())

    def test_missing_id_fails(self):
        data = copy.deepcopy(self.base_data)
        del data["components"][0]["id"]
        path = self._write_variant(data)
        result = validate_catalog.validate_catalog(path, references_dir=REFERENCES_DIR)
        self.assertFalse(result["ok"])
        self.assertTrue(any("missing required field 'id'" in err for err in result["errors"]))

    def test_duplicate_id_fails(self):
        data = copy.deepcopy(self.base_data)
        data["components"][1]["id"] = data["components"][0]["id"]
        path = self._write_variant(data)
        result = validate_catalog.validate_catalog(path, references_dir=REFERENCES_DIR)
        self.assertFalse(result["ok"])
        self.assertTrue(any("duplicate component id" in err for err in result["errors"]))

    def test_missing_required_field_fails(self):
        data = copy.deepcopy(self.base_data)
        del data["components"][2]["motion"]
        path = self._write_variant(data)
        result = validate_catalog.validate_catalog(path, references_dir=REFERENCES_DIR)
        self.assertFalse(result["ok"])
        self.assertTrue(any("missing required field 'motion'" in err for err in result["errors"]))
        self.assertTrue(any("motion" in err for err in result["errors"]))

    def test_mapping_without_sources_or_evidence_fails(self):
        data = copy.deepcopy(self.base_data)
        target = next(c for c in data["components"] if c["id"] == "buttons")
        target["sources"] = []
        target["compose"]["evidence_ref"] = ""
        path = self._write_variant(data)
        result = validate_catalog.validate_catalog(path, references_dir=REFERENCES_DIR)
        self.assertFalse(result["ok"])
        self.assertTrue(any("sources" in err for err in result["errors"]))
        self.assertTrue(any("evidence_ref" in err for err in result["errors"]))

    def test_broken_internal_markdown_link_fails(self):
        temp_refs = self.tmp / "references"
        (temp_refs / "components").mkdir(parents=True)
        (temp_refs / "components" / "guide.md").write_text(
            "# Guide\n\nSee [missing target](../platforms/nope.md).\n", encoding="utf-8"
        )
        result = validate_catalog.validate_catalog(CATALOG_PATH, references_dir=temp_refs)
        self.assertFalse(result["ok"])
        self.assertTrue(
            any("broken internal markdown link" in err and "nope.md" in err for err in result["errors"])
        )

    def test_unknown_snapshot_slug_fails(self):
        data = copy.deepcopy(self.base_data)
        data["components"][0]["snapshot_slug"] = "definitely-not-a-real-slug"
        path = self._write_variant(data)
        result = validate_catalog.validate_catalog(path, references_dir=REFERENCES_DIR)
        self.assertFalse(result["ok"])
        self.assertTrue(any("unknown snapshot slug" in err for err in result["errors"]))

    def test_snapshot_coverage_gap_fails(self):
        data = copy.deepcopy(self.base_data)
        # Remove the only entry covering the tooltips snapshot slug.
        data["components"] = [c for c in data["components"] if c["snapshot_slug"] != "tooltips"]
        path = self._write_variant(data)
        result = validate_catalog.validate_catalog(path, references_dir=REFERENCES_DIR)
        self.assertFalse(result["ok"])
        self.assertTrue(any("tooltips" in err and "not covered" in err for err in result["errors"]))

    def test_compose_mapping_requires_verification_fields(self):
        data = copy.deepcopy(self.base_data)
        target = next(c for c in data["components"] if c["id"] == "switch")
        target["compose"]["verification_level"] = "made_up"
        target["compose"]["fallback"]["import"] = "not.a.real.Import"
        path = self._write_variant(data)
        result = validate_catalog.validate_catalog(path, references_dir=REFERENCES_DIR)
        self.assertFalse(result["ok"])
        self.assertTrue(any("verification_level" in err for err in result["errors"]))
        self.assertTrue(
            any("fallback" in err and "import" in err for err in result["errors"])
        )


if __name__ == "__main__":
    unittest.main()
