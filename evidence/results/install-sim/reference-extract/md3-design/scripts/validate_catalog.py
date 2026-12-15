#!/usr/bin/env python3
"""Validate the md3-design component catalog.

Checks:
- required schema fields, enums, and value shapes
- duplicate or missing IDs
- alternatives and task-rule component references
- Compose mapping evidence/sources and version-verification fields
- internal markdown links under references/ and root package docs (SKILL.md)
- coverage of every Phase 1 M3 snapshot slug (when the snapshot is present);
  falls back to catalog metadata snapshot.slugs when packaged standalone

Exits non-zero when any error is found.
"""

from __future__ import annotations

import argparse
import datetime as dt
import json
import re
import sys
from pathlib import Path
from urllib.parse import unquote

DEFAULT_CATALOG = Path(__file__).resolve().parent.parent / "references" / "components" / "catalog.json"
REQUIRED_CATEGORIES = (
    "actions",
    "communication",
    "containment",
    "navigation",
    "selection",
    "text_input",
)
REQUIRED_COMPONENT_FIELDS = (
    "id",
    "name",
    "snapshot_slug",
    "category",
    "expressive_status",
    "intent",
    "when_to_use",
    "contraindications",
    "alternatives",
    "states",
    "semantics",
    "tokens",
    "motion",
    "sources",
    "compose",
)
REQUIRED_COMPOSE_FIELDS = (
    "status",
    "artifact",
    "tested_version",
    "verification_level",
    "verified_date",
    "symbol",
    "import",
    "opt_in",
    "minimal_snippet",
    "fallback",
    "evidence_ref",
)
REQUIRED_FALLBACK_FIELDS = (
    "symbol",
    "import",
    "opt_in",
    "tested_version",
    "verification_level",
    "minimal_snippet",
)
ALLOWED_COMPOSE_STATUS = {"official", "custom", "deprecated", "unknown"}
ALLOWED_EXPRESSIVE_STATUS = {
    "expressive_only",
    "expressive_variant",
    "baseline",
    "no_longer_recommended",
    "unverified",
}
ALLOWED_VERIFICATION_LEVELS = {
    "verified_from_release_notes",
    "compile_verified_in_phase_4",
}
ALLOWED_MOTION_TYPES = {"spatial", "effects", "mixed"}
ALLOWED_SPEEDS = {"fast", "default", "slow"}
TIER_KEYS = ("expressive_supported", "baseline_only", "unknown")
ID_RE = re.compile(r"^[a-z0-9]+(?:-[a-z0-9]+)*$")
SYMBOL_RE = re.compile(r"^[A-Za-z_][A-Za-z0-9_]*$")
DATE_RE = re.compile(r"^\d{4}-\d{2}-\d{2}$")
MD_LINK_RE = re.compile(r"\[[^\]]*\]\(([^)]+)\)")


def _is_non_empty_str(value) -> bool:
    return isinstance(value, str) and bool(value.strip())


def _is_valid_date(value) -> bool:
    if not isinstance(value, str) or not DATE_RE.match(value):
        return False
    try:
        dt.date.fromisoformat(value)
    except ValueError:
        return False
    return True


def _has_word(text: str, word: str) -> bool:
    return bool(re.search(rf"\b{re.escape(word)}\b", text or ""))


def load_snapshot_slugs(path: Path) -> tuple[set[str] | None, list[str]]:
    warnings: list[str] = []
    if not path.exists():
        return None, [f"Snapshot not found at {path}"]
    if path.suffix.lower() == ".json":
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except Exception as exc:  # noqa: BLE001
            return None, [f"Could not parse snapshot JSON {path}: {exc}"]
        pages = data.get("pages") if isinstance(data, dict) else None
        if isinstance(pages, dict):
            return set(pages.keys()), warnings
        if isinstance(data, dict) and data:
            return set(data.keys()), warnings
        return None, [f"Snapshot JSON {path} has no pages mapping"]
    # Markdown inventory fallback: parse first column of table rows.
    slugs: set[str] = set()
    for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
        if not line.lstrip().startswith("|"):
            continue
        cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if not cells:
            continue
        slug = cells[0].strip("` ")
        if slug == "Component slug":
            continue
        if ID_RE.match(slug):
            slugs.add(slug)
    if not slugs:
        return None, [f"No component slugs found in snapshot markdown {path}"]
    return slugs, warnings


def discover_snapshot(catalog_path: Path) -> Path | None:
    candidates = []
    try:
        workspace_root = catalog_path.parents[3]
        candidates.extend(
            [
                workspace_root / "evidence" / "baseline" / "raw" / "m3-components-pages.json",
                workspace_root / "evidence" / "baseline" / "m3-components-inventory.md",
            ]
        )
    except IndexError:
        pass
    # Also check cwd-relative evidence for runs from the workspace root.
    cwd = Path.cwd()
    candidates.extend(
        [
            cwd / "evidence" / "baseline" / "raw" / "m3-components-pages.json",
            cwd / "evidence" / "baseline" / "m3-components-inventory.md",
        ]
    )
    for candidate in candidates:
        if candidate.exists():
            return candidate
    return None


def _validate_sources(component_label: str, entry: dict, errors: list[str]) -> None:
    sources = entry.get("sources")
    if not isinstance(sources, list) or not sources:
        errors.append(f"{component_label}: sources must be a non-empty list (mapping lacks evidence/sources)")
        return
    snapshot_slug = entry.get("snapshot_slug")
    has_m3 = False
    has_androidx = False
    for idx, source in enumerate(sources):
        if not isinstance(source, dict):
            errors.append(f"{component_label}: sources[{idx}] must be an object")
            continue
        for key in ("title", "url", "read_date"):
            if not _is_non_empty_str(source.get(key)):
                errors.append(f"{component_label}: sources[{idx}] missing non-empty '{key}'")
        if not _is_valid_date(source.get("read_date")):
            errors.append(f"{component_label}: sources[{idx}] read_date must be YYYY-MM-DD")
        url = source.get("url") if isinstance(source.get("url"), str) else ""
        if url.startswith("https://m3.material.io/components/") and isinstance(snapshot_slug, str) and snapshot_slug in url:
            has_m3 = True
        if "developer.android.com/jetpack/androidx/releases/compose-material3" in url:
            has_androidx = True
    if not has_m3:
        errors.append(
            f"{component_label}: sources must include the dated M3 component page URL containing snapshot slug "
            f"'{snapshot_slug}'"
        )
    if not has_androidx:
        errors.append(
            f"{component_label}: sources must include the dated AndroidX Compose Material3 release notes URL"
        )


def _validate_compose_mapping(
    component_label: str,
    entry: dict,
    errors: list[str],
    *,
    fallback: bool = False,
) -> None:
    if fallback:
        compose_mapping = entry.get("compose")
        mapping = compose_mapping.get("fallback") if isinstance(compose_mapping, dict) else None
    else:
        mapping = entry.get("compose")
    mapping_label = f"{component_label}.compose.fallback" if fallback else f"{component_label}.compose"
    if not isinstance(mapping, dict):
        errors.append(f"{mapping_label}: must be an object")
        return
    required_fields = REQUIRED_FALLBACK_FIELDS if fallback else REQUIRED_COMPOSE_FIELDS
    for field in required_fields:
        if field not in mapping:
            errors.append(f"{mapping_label}: missing required field '{field}'")
    if not fallback:
        if mapping.get("status") not in ALLOWED_COMPOSE_STATUS:
            errors.append(
                f"{mapping_label}: status must be one of {sorted(ALLOWED_COMPOSE_STATUS)}"
            )
    if not fallback:
        if not _is_non_empty_str(mapping.get("artifact")) or "androidx.compose.material3" not in mapping.get("artifact", ""):
            errors.append(f"{mapping_label}: artifact must reference androidx.compose.material3")
    if not _is_non_empty_str(mapping.get("tested_version")):
        errors.append(f"{mapping_label}: tested_version must be non-empty")
    if mapping.get("verification_level") not in ALLOWED_VERIFICATION_LEVELS:
        errors.append(
            f"{mapping_label}: verification_level must be one of {sorted(ALLOWED_VERIFICATION_LEVELS)}"
        )
    if not fallback and not _is_valid_date(mapping.get("verified_date")):
        errors.append(f"{mapping_label}: verified_date must be YYYY-MM-DD")
    symbol = mapping.get("symbol")
    if not isinstance(symbol, str) or not SYMBOL_RE.match(symbol):
        errors.append(f"{mapping_label}: symbol must be a valid Kotlin identifier")
    import_path = mapping.get("import")
    if not _is_non_empty_str(import_path) or not import_path.startswith("androidx.compose.material3"):
        errors.append(f"{mapping_label}: import must start with androidx.compose.material3")
    elif isinstance(symbol, str) and SYMBOL_RE.match(symbol) and not import_path.endswith("." + symbol):
        errors.append(
            f"{mapping_label}: import '{import_path}' must end with '.{symbol}' to match symbol"
        )
    opt_in = mapping.get("opt_in")
    if opt_in is not None and not _is_non_empty_str(opt_in):
        errors.append(f"{mapping_label}: opt_in must be null or a non-empty string")
    snippet = mapping.get("minimal_snippet")
    if not _is_non_empty_str(snippet):
        errors.append(f"{mapping_label}: minimal_snippet must be non-empty")
    elif isinstance(symbol, str) and SYMBOL_RE.match(symbol) and not _has_word(snippet, symbol):
        errors.append(f"{mapping_label}: minimal_snippet must reference symbol '{symbol}'")
    if not fallback:
        if not _is_non_empty_str(mapping.get("evidence_ref")):
            errors.append(f"{mapping_label}: evidence_ref must be non-empty (mapping lacks evidence)")
        if isinstance(mapping.get("fallback"), dict):
            _validate_compose_mapping(component_label, entry, errors, fallback=True)
        elif "fallback" in mapping:
            errors.append(f"{mapping_label}.fallback: must be an object")


def _validate_motion(component_label: str, entry: dict, errors: list[str]) -> None:
    motion = entry.get("motion")
    if not isinstance(motion, dict):
        errors.append(f"{component_label}: motion must be an object")
        return
    for field in ("type", "speeds", "shape_morphing", "compose_api", "fallback", "notes"):
        if field not in motion:
            errors.append(f"{component_label}.motion: missing required field '{field}'")
    if motion.get("type") not in ALLOWED_MOTION_TYPES:
        errors.append(f"{component_label}.motion: type must be one of {sorted(ALLOWED_MOTION_TYPES)}")
    speeds = motion.get("speeds")
    if not isinstance(speeds, list) or not speeds or any(speed not in ALLOWED_SPEEDS for speed in speeds):
        errors.append(f"{component_label}.motion: speeds must be a non-empty subset of {sorted(ALLOWED_SPEEDS)}")
    if not isinstance(motion.get("shape_morphing"), bool):
        errors.append(f"{component_label}.motion: shape_morphing must be boolean")
    api = motion.get("compose_api")
    if not _is_non_empty_str(api) or "MaterialTheme.motionScheme" not in api:
        errors.append(f"{component_label}.motion: compose_api must reference MaterialTheme.motionScheme")
    fallback = motion.get("fallback")
    if not _is_non_empty_str(fallback) or "spring(dampingRatio" not in fallback or "stiffness" not in fallback:
        errors.append(
            f"{component_label}.motion: fallback must include spring(dampingRatio = ..., stiffness = ...)"
        )
    if not _is_non_empty_str(motion.get("notes")):
        errors.append(f"{component_label}.motion: notes must be non-empty")


def validate_catalog(
    catalog_path: Path,
    references_dir: Path | None = None,
    snapshot_path: Path | None = None,
) -> dict:
    errors: list[str] = []
    warnings: list[str] = []
    catalog_path = Path(catalog_path)

    try:
        catalog = json.loads(catalog_path.read_text(encoding="utf-8"))
    except Exception as exc:  # noqa: BLE001
        return {
            "ok": False,
            "errors": [f"Could not load catalog {catalog_path}: {exc}"],
            "warnings": [],
            "summary": {},
        }

    if not isinstance(catalog, dict):
        return {
            "ok": False,
            "errors": ["Catalog root must be a JSON object"],
            "warnings": [],
            "summary": {},
        }

    categories = catalog.get("categories")
    if not isinstance(categories, dict):
        errors.append("Top-level 'categories' must be an object")
    else:
        missing_categories = [c for c in REQUIRED_CATEGORIES if c not in categories]
        extra_categories = [c for c in categories if c not in REQUIRED_CATEGORIES]
        if missing_categories:
            errors.append(f"categories missing required keys: {', '.join(missing_categories)}")
        if extra_categories:
            errors.append(f"categories contains unknown keys: {', '.join(extra_categories)}")

    catalog_snapshot = catalog.get("snapshot")
    metadata_slugs: set[str] = set()
    if not isinstance(catalog_snapshot, dict) or not isinstance(catalog_snapshot.get("slugs"), list) or not catalog_snapshot.get("slugs"):
        errors.append("Top-level 'snapshot.slugs' must be a non-empty list")
    else:
        metadata_slugs = {slug for slug in catalog_snapshot["slugs"] if isinstance(slug, str)}
        if len(metadata_slugs) != len(catalog_snapshot["slugs"]):
            errors.append("snapshot.slugs must contain unique non-empty strings")

    components = catalog.get("components")
    if not isinstance(components, list) or not components:
        errors.append("Top-level 'components' must be a non-empty list")
        components = []

    # Duplicate ID detection.
    id_counts: dict[str, int] = {}
    for idx, entry in enumerate(components):
        if isinstance(entry, dict) and _is_non_empty_str(entry.get("id")):
            id_counts[entry["id"]] = id_counts.get(entry["id"], 0) + 1
    duplicate_ids = sorted(cid for cid, count in id_counts.items() if count > 1)
    for cid in duplicate_ids:
        errors.append(f"duplicate component id: '{cid}' ({id_counts[cid]} entries)")

    all_ids = set(id_counts.keys())

    for idx, entry in enumerate(components):
        if not isinstance(entry, dict):
            errors.append(f"components[{idx}] must be an object")
            continue
        label = f"component '{entry.get('id')}'" if _is_non_empty_str(entry.get("id")) else f"components[{idx}]"
        for field in REQUIRED_COMPONENT_FIELDS:
            if field not in entry:
                errors.append(f"{label}: missing required field '{field}'")
        cid = entry.get("id")
        if not _is_non_empty_str(cid):
            errors.append(f"{label}: missing required field 'id'")
        elif not ID_RE.match(cid):
            errors.append(f"{label}: id must match lowercase-kebab-case pattern")
        if not _is_non_empty_str(entry.get("name")):
            errors.append(f"{label}: name must be a non-empty string")
        snapshot_slug = entry.get("snapshot_slug")
        if not _is_non_empty_str(snapshot_slug):
            errors.append(f"{label}: snapshot_slug must be a non-empty string")
        category = entry.get("category")
        if category not in REQUIRED_CATEGORIES:
            errors.append(f"{label}: category '{category}' is not one of {list(REQUIRED_CATEGORIES)}")
        if entry.get("expressive_status") not in ALLOWED_EXPRESSIVE_STATUS:
            errors.append(
                f"{label}: expressive_status must be one of {sorted(ALLOWED_EXPRESSIVE_STATUS)}"
            )
        if not _is_non_empty_str(entry.get("intent")):
            errors.append(f"{label}: intent must be a non-empty string")
        for list_field in ("when_to_use", "states"):
            value = entry.get(list_field)
            if not isinstance(value, list) or not value or not all(_is_non_empty_str(item) for item in value):
                errors.append(f"{label}: {list_field} must be a non-empty list of strings")
        contraindications = entry.get("contraindications")
        if not isinstance(contraindications, list) or not all(_is_non_empty_str(item) for item in contraindications):
            errors.append(f"{label}: contraindications must be a list of strings")
        alternatives = entry.get("alternatives")
        if not isinstance(alternatives, list) or not alternatives or not all(_is_non_empty_str(item) for item in alternatives):
            errors.append(f"{label}: alternatives must be a non-empty list of component IDs")
        else:
            for alt in alternatives:
                if alt == cid:
                    errors.append(f"{label}: alternatives must not include itself")
                elif alt not in all_ids:
                    errors.append(f"{label}: alternative '{alt}' is not a catalog component id")
        semantics = entry.get("semantics")
        if not isinstance(semantics, dict) or not _is_non_empty_str(semantics.get("role")):
            errors.append(f"{label}: semantics must be an object with non-empty 'role'")
        elif "notes" in semantics and not _is_non_empty_str(semantics.get("notes")):
            errors.append(f"{label}: semantics.notes must be a non-empty string when present")
        tokens = entry.get("tokens")
        if not isinstance(tokens, (dict, list)) or not tokens:
            errors.append(f"{label}: tokens must be a non-empty object or list")
        _validate_motion(label, entry, errors)
        _validate_sources(label, entry, errors)
        _validate_compose_mapping(label, entry, errors)
        if "expressive_variants" in entry:
            variants = entry["expressive_variants"]
            if not isinstance(variants, list) or not all(_is_non_empty_str(item) for item in variants):
                errors.append(f"{label}: expressive_variants must be a list of strings")

    # Task rules validation.
    task_rules = catalog.get("task_rules")
    if not isinstance(task_rules, list) or not task_rules:
        errors.append("Top-level 'task_rules' must be a non-empty list")
        task_rules = []
    rule_ids: dict[str, int] = {}
    for idx, rule in enumerate(task_rules):
        rlabel = f"task_rules[{idx}]"
        if not isinstance(rule, dict):
            errors.append(f"{rlabel}: must be an object")
            continue
        if _is_non_empty_str(rule.get("id")):
            if rule["id"] in rule_ids:
                errors.append(f"duplicate task rule id: '{rule['id']}'")
            rule_ids[rule["id"]] = rule_ids.get(rule["id"], 0) + 1
            rlabel = f"task rule '{rule['id']}'"
        else:
            errors.append(f"{rlabel}: missing required field 'id'")
        for field in ("task", "keywords", "branches"):
            if field not in rule:
                errors.append(f"{rlabel}: missing required field '{field}'")
        if not _is_non_empty_str(rule.get("task")):
            errors.append(f"{rlabel}: task must be a non-empty string")
        keywords = rule.get("keywords")
        if not isinstance(keywords, list) or not keywords or not all(_is_non_empty_str(k) for k in keywords):
            errors.append(f"{rlabel}: keywords must be a non-empty list of strings")
        branches = rule.get("branches")
        if not isinstance(branches, dict):
            errors.append(f"{rlabel}: branches must be an object")
            continue
        for tier in TIER_KEYS:
            if tier not in branches:
                errors.append(f"{rlabel}: branches missing tier '{tier}'")
        for tier, branch in branches.items():
            blabel = f"{rlabel}.branches.{tier}"
            if not isinstance(branch, dict):
                errors.append(f"{blabel}: must be an object")
                continue
            comps = branch.get("components")
            if not isinstance(comps, list) or not comps or not all(_is_non_empty_str(c) for c in comps):
                errors.append(f"{blabel}: components must be a non-empty list of IDs")
            else:
                for cid in comps:
                    if cid not in all_ids:
                        errors.append(f"{blabel}: unknown component id '{cid}'")
            symbols = branch.get("symbols")
            if not isinstance(symbols, list) or not symbols or not all(_is_non_empty_str(s) for s in symbols):
                errors.append(f"{blabel}: symbols must be a non-empty list of strings")
            if not (_is_non_empty_str(branch.get("rationale")) or _is_non_empty_str(branch.get("note"))):
                errors.append(f"{blabel}: must include a non-empty rationale or note")

    # Snapshot coverage cross-check.
    resolved_snapshot = snapshot_path
    if resolved_snapshot is None:
        resolved_snapshot = discover_snapshot(catalog_path)
    snapshot_source = "catalog metadata snapshot.slugs"
    snapshot_slugs = set(metadata_slugs)
    if resolved_snapshot is not None:
        loaded, snap_warnings = load_snapshot_slugs(resolved_snapshot)
        warnings.extend(snap_warnings)
        if loaded is not None:
            snapshot_slugs = loaded
            snapshot_source = str(resolved_snapshot)
    else:
        warnings.append(
            "Phase 1 snapshot file not found; validated coverage against catalog metadata snapshot.slugs."
        )

    if snapshot_slugs:
        covered_slugs = {
            entry.get("snapshot_slug")
            for entry in components
            if isinstance(entry, dict) and _is_non_empty_str(entry.get("snapshot_slug"))
        }
        missing_slugs = sorted(snapshot_slugs - covered_slugs)
        if missing_slugs:
            errors.append(
                "snapshot slugs not covered by any catalog component: " + ", ".join(missing_slugs)
            )
        unknown_slugs = sorted(covered_slugs - snapshot_slugs)
        if unknown_slugs:
            errors.append(
                "catalog components reference unknown snapshot slug(s): " + ", ".join(unknown_slugs)
            )

    # Internal markdown links.
    if references_dir is None:
        references_dir = catalog_path.parent.parent if catalog_path.parent.name == "components" else catalog_path.parent
    references_dir = Path(references_dir)
    md_files: list[Path] = []
    links_checked = 0
    if references_dir.exists() and references_dir.is_dir():
        md_files = sorted(references_dir.rglob("*.md"))
        # Also validate root package docs such as SKILL.md.
        package_root = references_dir.parent
        md_files.extend(
            sorted(
                path
                for path in package_root.glob("*.md")
                if path not in md_files
            )
        )
        for md_file in md_files:
            text = md_file.read_text(encoding="utf-8", errors="replace")
            for match in MD_LINK_RE.finditer(text):
                raw_target = match.group(1).strip()
                if not raw_target:
                    continue
                if raw_target.startswith("<") and ">" in raw_target:
                    raw_target = raw_target[1 : raw_target.index(">")].strip()
                # Drop optional markdown title after whitespace.
                target = raw_target.split()[0] if raw_target.split() else ""
                if not target or target.startswith("#"):
                    continue
                lower = target.lower()
                if lower.startswith(("http://", "https://", "mailto:", "tel:", "data:")):
                    continue
                target_no_fragment = target.split("#", 1)[0].split("?", 1)[0]
                if not target_no_fragment:
                    continue
                links_checked += 1
                decoded = unquote(target_no_fragment)
                resolved = (md_file.parent / decoded)
                if not resolved.exists():
                    line = text.count("\n", 0, match.start()) + 1
                    try:
                        rel_md = str(md_file.relative_to(references_dir))
                    except ValueError:
                        rel_md = str(md_file)
                    errors.append(
                        f"broken internal markdown link '{target}' in {rel_md}:{line}"
                    )
    else:
        warnings.append(f"References directory not found ({references_dir}); skipped markdown link check.")

    summary = {
        "components": len(components),
        "categories": len(categories) if isinstance(categories, dict) else 0,
        "task_rules": len(task_rules),
        "snapshot_slugs": len(snapshot_slugs),
        "snapshot_source": snapshot_source,
        "markdown_files": len(md_files),
        "links_checked": links_checked,
        "duplicate_ids": duplicate_ids,
    }
    return {
        "ok": len(errors) == 0,
        "errors": errors,
        "warnings": warnings,
        "summary": summary,
    }


def format_report(result: dict) -> str:
    lines = []
    for error in result["errors"]:
        lines.append(f"ERROR: {error}")
    for warning in result["warnings"]:
        lines.append(f"WARNING: {warning}")
    summary = result.get("summary", {})
    if summary:
        lines.append(
            "Checked "
            f"{summary.get('components', 0)} components, "
            f"{summary.get('task_rules', 0)} task rules, "
            f"{summary.get('snapshot_slugs', 0)} snapshot slugs "
            f"(source: {summary.get('snapshot_source')}), "
            f"{summary.get('markdown_files', 0)} markdown files / "
            f"{summary.get('links_checked', 0)} internal links."
        )
    if result["ok"]:
        lines.append("Catalog validation: PASS")
    else:
        lines.append(f"Catalog validation: FAIL ({len(result['errors'])} errors)")
    return "\n".join(lines)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Validate md3-design catalog.json and references.")
    parser.add_argument("--catalog", help="Path to catalog.json")
    parser.add_argument("--references-dir", help="Directory containing markdown references for link checks")
    parser.add_argument("--snapshot", help="Path to Phase 1 snapshot JSON or inventory markdown")
    parser.add_argument("--json", action="store_true", help="Print JSON report")
    args = parser.parse_args(argv)

    catalog_path = Path(args.catalog) if args.catalog else DEFAULT_CATALOG
    references_dir = Path(args.references_dir) if args.references_dir else None
    snapshot_path = Path(args.snapshot) if args.snapshot else None
    result = validate_catalog(catalog_path, references_dir=references_dir, snapshot_path=snapshot_path)
    if args.json:
        print(json.dumps(result, indent=2, ensure_ascii=False))
    else:
        print(format_report(result))
    return 0 if result["ok"] else 1


if __name__ == "__main__":
    sys.exit(main())
