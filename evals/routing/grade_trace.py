#!/usr/bin/env python3
"""Grade a blinded routing response against cases.json (labels stay local)."""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
from pathlib import Path


def sha256(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--catalog", required=True)
    parser.add_argument("--cases", required=True)
    parser.add_argument("--prompt", required=True)
    parser.add_argument("--response", required=True)
    parser.add_argument("--decisions", required=True)
    parser.add_argument("--out", required=True)
    parser.add_argument("--runner", required=True)
    parser.add_argument("--model", required=True)
    args = parser.parse_args()

    raw = Path(args.response).read_text(encoding="utf-8")
    decisions = json.loads(raw[raw.find("{"): raw.rfind("}") + 1])
    cases = json.loads(Path(args.cases).read_text(encoding="utf-8"))["cases"]
    catalog = json.loads(Path(args.catalog).read_text(encoding="utf-8"))
    if not isinstance(decisions, dict):
        print("ERROR: response must be a JSON object keyed by case id.", file=sys.stderr)
        return 2
    allowed = {skill["name"] for skill in catalog.get("skills", [])} | {"NONE"}
    missing = []
    for case in cases:
        decision = decisions.get(case["id"])
        selected = decision.get("selected") if isinstance(decision, dict) else None
        if not isinstance(selected, str) or selected.strip() not in allowed:
            missing.append(case["id"])
    if missing:
        print(
            "ERROR: incomplete/invalid response; missing, null, empty, or unknown "
            "decisions for: " + ", ".join(missing),
            file=sys.stderr,
        )
        return 2
    rows = []
    tp = fp = fn = tn = 0
    for case in cases:
        decision = decisions.get(case["id"], {})
        selected = str(decision.get("selected", "NONE")).strip()
        activated = selected == "md3-design"
        expected = case["expect"] == "md3-design"
        correct = activated == expected
        if expected and activated:
            tp += 1
        elif not expected and activated:
            fp += 1
        elif expected and not activated:
            fn += 1
        else:
            tn += 1
        rows.append(
            {
                "id": case["id"],
                "lang": case["lang"],
                "class": case["class"],
                "expect": case["expect"],
                "selected": selected,
                "confidence": decision.get("confidence"),
                "reason": decision.get("reason"),
                "correct": correct,
            }
        )
    total = len(rows)
    summary = {
        "schema": "md3-design.routing-trace-summary/v2",
        "date": "2026-12-15",
        "target_skill": "md3-design",
        "mode": "blinded diagnostic model choice (not runtime activation)",
        "blinding": (
            "Opaque case ids (r01-r18); prompt contains only ids and prompts; "
            "expected labels live in cases.json and were added at grading."
        ),
        "runtime": {
            "runner": args.runner,
            "model": args.model,
            "prompt_file": Path(args.prompt).as_posix(),
            "prompt_sha256": sha256(Path(args.prompt)),
            "response_sha256": sha256(Path(args.response)),
            "catalog": Path(args.catalog).as_posix(),
            "catalog_skills": catalog["skill_count"],
        },
        "counts": {
            "cases": total,
            "correct": sum(row["correct"] for row in rows),
            "accuracy": round(sum(row["correct"] for row in rows) / total, 3),
            "tp": tp,
            "fp": fp,
            "fn": fn,
            "tn": tn,
        },
        "cases": rows,
    }
    Path(args.decisions).write_text(json.dumps(decisions, indent=1, ensure_ascii=False), encoding="utf-8")
    Path(args.out).write_text(json.dumps(summary, indent=1, ensure_ascii=False), encoding="utf-8")
    print(f"cases={total} correct={summary['counts']['correct']} accuracy={summary['counts']['accuracy']} tp={tp} fp={fp} fn={fn} tn={tn}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
