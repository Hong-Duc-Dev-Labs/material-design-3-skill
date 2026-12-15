#!/usr/bin/env python3
"""Build the installed-catalog snapshot and a blinded routing prompt.

The prompt's request section contains only opaque case ids and prompts (the prompt
also carries the catalog metadata and routing instructions); expected labels and
class names stay in cases.json and never enter the model request.
"""

from __future__ import annotations

import argparse
import json
import re
from pathlib import Path



def parse_frontmatter(text: str) -> dict[str, str]:
    if not text.startswith("---"):
        return {}
    end = text.find("\n---", 3)
    if end < 0:
        return {}
    data: dict[str, str] = {}
    for line in text[3:end].splitlines():
        match = re.match(r"^([A-Za-z0-9_-]+):\s*(.*)$", line)
        if not match:
            continue
        key, value = match.group(1), match.group(2).strip()
        if value.startswith('"') and value.endswith('"'):
            value = value[1:-1]
        data[key] = value
    return data


def build_snapshot(skills_dir: Path) -> dict:
    entries = []
    for folder in sorted(skills_dir.iterdir()):
        if not folder.is_dir() or folder.name.startswith("."):
            continue
        skill_md = folder / "SKILL.md"
        if not skill_md.exists():
            continue
        frontmatter = parse_frontmatter(skill_md.read_text(encoding="utf-8"))
        entries.append(
            {
                "name": frontmatter.get("name", folder.name),
                "path": folder.name,
                "description": frontmatter.get("description", ""),
                "when_to_use": frontmatter.get("when_to_use", ""),
                "keywords": frontmatter.get("keywords", ""),
            }
        )
    return {
        "source": str(skills_dir),
        "kind": "source-derived-composition",
        "complete": True,
        "note": (
            "Snapshot of SKILL.md frontmatter in the local runtime skill folder. "
            "Native `ak skills route` in AgentKit CLI 3.2.0-beta.7 routed only kit-managed "
            "skills during this run; this snapshot includes native skills including md3-design."
        ),
        "skill_count": len(entries),
        "skills": entries,
    }


def build_prompt(catalog: dict, cases: list[dict]) -> str:
    lines = []
    for skill in catalog["skills"]:
        extra = []
        if skill.get("when_to_use"):
            extra.append("when: " + skill["when_to_use"])
        if skill.get("keywords"):
            extra.append("keywords: " + skill["keywords"])
        lines.append(
            f"- {skill['name']}: {skill['description']}" + (" | " + " | ".join(extra) if extra else "")
        )
    requests = [{"id": case["id"], "prompt": case["prompt"]} for case in cases]
    return (
        "You are simulating a skill router over the installed skill catalog below.\n"
        "For each request, pick exactly one catalog skill name that should own the request, "
        "or NONE if no skill applies.\n"
        "Use ONLY the catalog metadata; do not use outside assumptions about the skill names. "
        'Return ONLY a JSON object mapping case id to {"selected": "<skill name or NONE>", '
        '"confidence": "low|medium|high", "reason": "<max 15 words>"}.\n\n'
        "CATALOG:\n"
        + "\n".join(lines)
        + "\n\nREQUESTS:\n"
        + json.dumps(requests, ensure_ascii=False, indent=1)
    )


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--catalog", required=True, help="Recorded catalog snapshot JSON used to build the prompt")
    parser.add_argument(
        "--refresh-snapshot",
        metavar="SKILLS_DIR",
        help="Explicitly rebuild the catalog snapshot from a local skills directory (non-deterministic across machines)",
    )
    parser.add_argument("--cases", required=True)
    parser.add_argument("--out-prompt", required=True)
    args = parser.parse_args()

    catalog_path = Path(args.catalog)
    if args.refresh_snapshot:
        snapshot = build_snapshot(Path(args.refresh_snapshot))
        catalog_path.write_text(json.dumps(snapshot, indent=1, ensure_ascii=False), encoding="utf-8")
        print(f"snapshot refreshed from {args.refresh_snapshot} (skills={snapshot['skill_count']})")
    else:
        snapshot = json.loads(catalog_path.read_text(encoding="utf-8"))
    cases = json.loads(Path(args.cases).read_text(encoding="utf-8"))["cases"]
    prompt = build_prompt(snapshot, cases)
    prompt_path = Path(args.out_prompt)
    prompt_path.parent.mkdir(parents=True, exist_ok=True)
    prompt_path.write_text(prompt, encoding="utf-8", newline="\n")
    print(f"snapshot skills={snapshot['skill_count']} cases={len(cases)} prompt={prompt_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
