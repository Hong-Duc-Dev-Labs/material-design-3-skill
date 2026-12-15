#!/usr/bin/env python3
"""Compact component lookup for the md3-design skill.

Loads only the requested 3-5 components from catalog.json, using task rules,
IDs, category, or intent keywords. Prints exact import, opt-in, minimal
snippet, motion guidance, and fallback for older Material3 versions.

Examples:
    python scripts/lookup_component.py --task "Save with options" --tier expressive_supported
    python scripts/lookup_component.py --id split-button,buttons,menus
    python scripts/lookup_component.py --intent "confirm destructive action" --limit 4
    python scripts/lookup_component.py --category navigation --limit 5
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

DEFAULT_CATALOG = Path(__file__).resolve().parent.parent / "references" / "components" / "catalog.json"
TIERS = ("expressive_supported", "baseline_only", "unknown")


def load_catalog(path: str | Path | None = None) -> dict:
    catalog_path = Path(path) if path else DEFAULT_CATALOG
    with catalog_path.open("r", encoding="utf-8") as handle:
        return json.load(handle)


def _tier_note(entry: dict, tier: str | None) -> str:
    status = entry.get("expressive_status")
    if tier == "baseline_only" and status in ("expressive_only", "expressive_variant"):
        return "Project tier is baseline_only: do not use the expressive primary mapping; use compose.fallback."
    if tier == "baseline_only" and status == "no_longer_recommended":
        return "Project tier is baseline_only: this component remains a valid baseline choice; do not migrate until 1.5.0 is confirmed."
    if tier == "expressive_supported" and status == "expressive_only":
        return "Project tier is expressive_supported: use the primary expressive mapping; keep fallback for baseline compatibility only."
    if tier == "expressive_supported" and status == "no_longer_recommended":
        return "Project tier is expressive_supported: this component is no longer recommended; prefer the listed alternatives."
    if tier == "unknown":
        return "Project tier is unknown: run inspect_project.py before choosing between primary and fallback."
    return ""


def component_brief(entry: dict, tier: str | None = None) -> dict:
    brief = {
        "id": entry.get("id"),
        "name": entry.get("name"),
        "category": entry.get("category"),
        "expressive_status": entry.get("expressive_status"),
        "intent": entry.get("intent"),
        "when_to_use": entry.get("when_to_use"),
        "contraindications": entry.get("contraindications"),
        "alternatives": entry.get("alternatives"),
        "states": entry.get("states"),
        "semantics": entry.get("semantics"),
        "tokens": entry.get("tokens"),
        "motion": entry.get("motion"),
        "compose": entry.get("compose"),
        "sources": entry.get("sources"),
    }
    if entry.get("expressive_variants"):
        brief["expressive_variants"] = entry["expressive_variants"]
    note = _tier_note(entry, tier)
    if note:
        brief["tier_guidance"] = note
    return brief


def components_by_id(catalog: dict) -> dict[str, dict]:
    return {entry.get("id"): entry for entry in catalog.get("components", [])}


def normalize_tier(tier: str | None) -> str:
    return tier if tier in TIERS else "unknown"


def select_task(catalog: dict, task_query: str, tier: str | None = None) -> dict | None:
    """Resolve a task rule to distinct version branches."""
    tier = normalize_tier(tier)
    query = re.sub(r"[-_\s]+", " ", (task_query or "").strip().lower())
    if not query:
        return None
    rules = catalog.get("task_rules", [])
    matched = None
    for rule in rules:
        candidates = [rule.get("id", ""), rule.get("task", "")] + list(rule.get("keywords", []))
        for candidate in candidates:
            candidate_l = re.sub(r"[-_\s]+", " ", candidate.strip().lower())
            if candidate_l and (candidate_l == query or candidate_l in query or query in candidate_l):
                matched = rule
                break
        if matched:
            break
    if matched is None:
        return None
    branches = matched.get("branches", {})
    branch = branches.get(tier) or branches.get("unknown") or {}
    by_id = components_by_id(catalog)
    components = [component_brief(by_id[cid], tier) for cid in branch.get("components", []) if cid in by_id]
    return {
        "task": matched.get("task"),
        "rule_id": matched.get("id"),
        "tier": tier,
        "branch": branch,
        "components": components,
        "invariant": matched.get("invariant"),
    }


def lookup_by_ids(catalog: dict, ids: list[str], tier: str | None = None) -> list[dict]:
    by_id = components_by_id(catalog)
    briefs = []
    for cid in ids:
        entry = by_id.get(cid.strip())
        if entry:
            briefs.append(component_brief(entry, tier))
    return briefs


def lookup_category(
    catalog: dict, category: str, tier: str | None = None, limit: int = 5
) -> list[dict]:
    entries = [
        entry for entry in catalog.get("components", []) if entry.get("category") == category
    ]
    entries.sort(key=lambda item: item.get("id", ""))
    if limit and limit > 0:
        entries = entries[:limit]
    return [component_brief(entry, tier) for entry in entries]


def lookup_intent(
    catalog: dict, query: str, tier: str | None = None, limit: int = 5
) -> list[tuple[dict, str]]:
    tokens = [token for token in re.split(r"[^a-z0-9]+", (query or "").lower()) if token]
    if not tokens:
        return []
    scored: list[tuple[int, str, dict]] = []
    for entry in catalog.get("components", []):
        searchable = " ".join(
            [
                entry.get("id", ""),
                entry.get("name", ""),
                entry.get("intent", ""),
                " ".join(entry.get("when_to_use", []) or []),
                " ".join(entry.get("contraindications", []) or []),
                " ".join(entry.get("states", []) or []),
                " ".join(entry.get("alternatives", []) or []),
            ]
        ).lower()
        score = 0
        matched_terms = []
        for token in tokens:
            if len(token) < 2:
                continue
            if token in searchable:
                score += 1
                matched_terms.append(token)
        if score > 0:
            # Prefer matches in id/name/intent over incidental matches.
            head = f"{entry.get('id', '')} {entry.get('name', '')} {entry.get('intent', '')}".lower()
            score += sum(2 for token in matched_terms if token in head)
            scored.append((score, ",".join(matched_terms), entry))
    scored.sort(key=lambda item: (-item[0], item[2].get("id", "")))
    if limit and limit > 0:
        scored = scored[:limit]
    return [(component_brief(entry, tier), matched) for _, matched, entry in scored]


def format_component(brief: dict) -> str:
    compose = brief.get("compose", {})
    fallback = compose.get("fallback", {}) or {}
    motion = brief.get("motion", {})
    lines = [
        f"ID: {brief.get('id')} [{brief.get('category')} | {brief.get('expressive_status')}]",
        f"Name: {brief.get('name')}",
        f"Intent: {brief.get('intent')}",
    ]
    if brief.get("tier_guidance"):
        lines.append(f"TIER NOTE: {brief['tier_guidance']}")
    lines.append(
        f"Primary ({compose.get('tested_version')}, {compose.get('verification_level')}, status={compose.get('status')}):"
    )
    lines.append(f"  symbol: {compose.get('symbol')}")
    lines.append(f"  import: {compose.get('import')}")
    lines.append(f"  opt_in: {compose.get('opt_in') or 'none'}")
    lines.append(f"  snippet: {compose.get('minimal_snippet', '').replace(chr(10), ' / ')}")
    lines.append(
        f"  evidence: {compose.get('evidence_ref')} (verified_date={compose.get('verified_date')})"
    )
    lines.append(
        "Motion: "
        f"{motion.get('type')} speeds={','.join(motion.get('speeds', []))} "
        f"shape_morphing={motion.get('shape_morphing')}"
    )
    lines.append(f"  compose_api: {motion.get('compose_api')}")
    lines.append(f"  fallback_spec: {motion.get('fallback')}")
    lines.append(
        f"Fallback ({fallback.get('tested_version')}, {fallback.get('verification_level')}):"
    )
    lines.append(f"  symbol: {fallback.get('symbol')}")
    lines.append(f"  import: {fallback.get('import')}")
    lines.append(f"  opt_in: {fallback.get('opt_in') or 'none'}")
    lines.append(f"  snippet: {fallback.get('minimal_snippet', '').replace(chr(10), ' / ')}")
    lines.append(f"Contraindications: {'; '.join(brief.get('contraindications', []))}")
    lines.append(f"Alternatives: {', '.join(brief.get('alternatives', []))}")
    return "\n".join(lines)


def format_task(result: dict) -> str:
    branch = result.get("branch", {})
    lines = [
        f"Task: {result.get('task')} (rule: {result.get('rule_id')})",
        f"Tier: {result.get('tier')}",
        f"Selected components: {', '.join(branch.get('components', []))}",
        f"Selected symbols: {', '.join(branch.get('symbols', []))}",
    ]
    if branch.get("rationale"):
        lines.append(f"Why: {branch['rationale']}")
    if branch.get("note"):
        lines.append(f"Note: {branch['note']}")
    if result.get("invariant"):
        lines.append(f"Invariant: {result['invariant']}")
    lines.append("")
    for brief in result.get("components", []):
        lines.append(format_component(brief))
        lines.append("")
    return "\n".join(lines).rstrip() + "\n"


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Look up a few md3-design components compactly.")
    parser.add_argument("--task", help="Task rule query, e.g. 'Save with options' or 'Toggle notifications'")
    parser.add_argument("--id", action="append", help="Component ID(s), comma-separated or repeated")
    parser.add_argument("--category", help="One of: actions, communication, containment, navigation, selection, text_input")
    parser.add_argument("--intent", help="Keyword/intent query")
    parser.add_argument("--tier", choices=TIERS, default="unknown", help="Detected project capability tier")
    parser.add_argument("--limit", type=int, default=5, help="Max components for category/intent queries (0 = all)")
    parser.add_argument("--catalog", help="Path to catalog.json")
    parser.add_argument("--json", action="store_true", help="Print JSON output")
    args = parser.parse_args(argv)

    catalog = load_catalog(args.catalog)

    if args.task:
        result = select_task(catalog, args.task, args.tier)
        if result is None:
            if not (args.id or args.category or args.intent):
                print(f"No task rule matched '{args.task}'. Try --intent or --id.", file=sys.stderr)
                return 1
        else:
            if args.json:
                print(json.dumps(result, indent=2, ensure_ascii=False))
            else:
                print(format_task(result), end="")
            return 0

    ids: list[str] = []
    for value in args.id or []:
        ids.extend(part.strip() for part in value.split(",") if part.strip())

    if args.id:
        briefs = lookup_by_ids(catalog, ids, args.tier)
        missing = [cid for cid in ids if cid not in components_by_id(catalog)]
        if args.json:
            print(json.dumps({"tier": args.tier, "components": briefs, "missing": missing}, indent=2, ensure_ascii=False))
        else:
            for index, brief in enumerate(briefs):
                if index:
                    print()
                print(format_component(brief))
            if missing:
                print(f"Missing IDs: {', '.join(missing)}", file=sys.stderr)
        return 0 if briefs and not missing else 1

    if args.category:
        if args.category not in catalog.get("categories", {}):
            print(f"Unknown category '{args.category}'. Valid categories: {', '.join(catalog.get('categories', {}))}", file=sys.stderr)
            return 1
        briefs = lookup_category(catalog, args.category, args.tier, args.limit)
        if args.json:
            print(json.dumps({"tier": args.tier, "category": args.category, "components": briefs}, indent=2, ensure_ascii=False))
        else:
            for index, brief in enumerate(briefs):
                if index:
                    print()
                print(format_component(brief))
        return 0 if briefs else 1

    if args.intent:
        matches = lookup_intent(catalog, args.intent, args.tier, args.limit)
        if args.json:
            payload = {
                "tier": args.tier,
                "intent": args.intent,
                "components": [
                    dict(brief, matched_terms=matched) for brief, matched in matches
                ],
            }
            print(json.dumps(payload, indent=2, ensure_ascii=False))
        else:
            if not matches:
                print(f"No components matched intent '{args.intent}'.", file=sys.stderr)
                return 1
            for index, (brief, matched) in enumerate(matches):
                if index:
                    print()
                print(format_component(brief))
                print(f"Matched: {matched}")
        return 0 if matches else 1

    print("Provide one of --task, --id, --category, or --intent.", file=sys.stderr)
    return 2


if __name__ == "__main__":
    sys.exit(main())
