#!/usr/bin/env python3
"""Compare two M3 component snapshots and print an add/change/remove diff
report for manual review.

This script never mutates the old/new snapshot files and refuses to write its
report inside the package references directory, so references cannot be
overwritten silently.

Usage:
    python scripts/update_references.py --old old-pages.json --new new-pages.json
    python scripts/update_references.py --old old.json --new new.json --out review.md
"""

from __future__ import annotations

import argparse
import json
import os
import sys
import tempfile
from pathlib import Path

DEFAULT_REFERENCES_DIR = Path(__file__).resolve().parent.parent / "references"
COMPARE_FIELDS = ("title", "url", "finalUrl", "availability_loaded", "status")


def load_snapshot(path: Path) -> dict:
    data = json.loads(path.read_text(encoding="utf-8"))
    if isinstance(data, dict) and isinstance(data.get("pages"), dict):
        return data
    if isinstance(data, dict) and all(isinstance(value, dict) for value in data.values()):
        return {"pages": data}
    raise ValueError(f"Unsupported snapshot shape in {path}; expected a 'pages' object")


def _short(value, limit: int = 120) -> str:
    if isinstance(value, str):
        text = value.replace("\n", " \\n ")
    else:
        text = json.dumps(value, ensure_ascii=False)
    if len(text) > limit:
        text = text[: limit - 3] + "..."
    return text


def _first_text_diff(old_text: str, new_text: str) -> dict:
    old_lines = old_text.splitlines()
    new_lines = new_text.splitlines()
    max_lines = max(len(old_lines), len(new_lines))
    for index in range(max_lines):
        old_line = old_lines[index] if index < len(old_lines) else ""
        new_line = new_lines[index] if index < len(new_lines) else ""
        if old_line != new_line:
            return {
                "line": index + 1,
                "old": _short(old_line, 140),
                "new": _short(new_line, 140),
            }
    return {"line": None, "old": "", "new": ""}


def diff_snapshots(old_data: dict, new_data: dict) -> dict:
    old_pages = old_data.get("pages", {}) if isinstance(old_data.get("pages"), dict) else {}
    new_pages = new_data.get("pages", {}) if isinstance(new_data.get("pages"), dict) else {}
    old_slugs = set(old_pages)
    new_slugs = set(new_pages)

    added = []
    for slug in sorted(new_slugs - old_slugs):
        page = new_pages.get(slug, {})
        added.append(
            {
                "slug": slug,
                "title": page.get("title"),
                "url": page.get("url"),
            }
        )

    removed = []
    for slug in sorted(old_slugs - new_slugs):
        page = old_pages.get(slug, {})
        removed.append(
            {
                "slug": slug,
                "title": page.get("title"),
                "url": page.get("url"),
            }
        )

    changed = []
    for slug in sorted(old_slugs & new_slugs):
        old_page = old_pages.get(slug) or {}
        new_page = new_pages.get(slug) or {}
        changes = []
        details = {}
        for field in COMPARE_FIELDS:
            if old_page.get(field) != new_page.get(field):
                changes.append(
                    f"{field}: {_short(old_page.get(field), 80)} -> {_short(new_page.get(field), 80)}"
                )
        if old_page.get("text") != new_page.get("text"):
            old_text = old_page.get("text") or ""
            new_text = new_page.get("text") or ""
            changes.append(f"text: changed ({len(old_text)} -> {len(new_text)} chars)")
            details["text_first_diff"] = _first_text_diff(old_text, new_text)
        # Report any additional unexpected keys.
        extra_keys = (set(old_page) | set(new_page)) - set(COMPARE_FIELDS) - {"text"}
        for key in sorted(extra_keys):
            if old_page.get(key) != new_page.get(key):
                changes.append(
                    f"{key}: {_short(old_page.get(key), 60)} -> {_short(new_page.get(key), 60)}"
                )
        if changes:
            changed.append(
                {
                    "slug": slug,
                    "title": new_page.get("title") or old_page.get("title"),
                    "changes": changes,
                    "details": details,
                }
            )

    return {
        "old_read_date": old_data.get("read_date"),
        "new_read_date": new_data.get("read_date"),
        "added": added,
        "changed": changed,
        "removed": removed,
        "summary": {
            "added": len(added),
            "changed": len(changed),
            "removed": len(removed),
        },
        "manual_review_required": True,
        "references_modified": False,
    }


def format_markdown(diff: dict, old_path: Path, new_path: Path) -> str:
    lines = [
        "# Reference snapshot diff report",
        "",
        f"- Old snapshot: `{old_path}` (read_date: {diff.get('old_read_date')})",
        f"- New snapshot: `{new_path}` (read_date: {diff.get('new_read_date')})",
        "- Manual review required. No reference files were modified.",
        "",
        "## Summary",
        "",
        f"- Added: {diff['summary']['added']}",
        f"- Changed: {diff['summary']['changed']}",
        f"- Removed: {diff['summary']['removed']}",
        "",
        "## Added",
        "",
    ]
    if diff["added"]:
        for item in diff["added"]:
            lines.append(f"- `{item['slug']}` — {item.get('title') or '(no title)'} — {item.get('url') or ''}".rstrip(" —"))
    else:
        lines.append("- (none)")
    lines.extend(["", "## Changed", ""])
    if diff["changed"]:
        for item in diff["changed"]:
            lines.append(f"- `{item['slug']}` — {item.get('title') or '(no title)'}")
            for change in item["changes"]:
                lines.append(f"  - {change}")
            first_diff = item.get("details", {}).get("text_first_diff")
            if first_diff:
                lines.append(
                    f"  - first text diff at line {first_diff.get('line')}: "
                    f"old `{first_diff.get('old')}` -> new `{first_diff.get('new')}`"
                )
    else:
        lines.append("- (none)")
    lines.extend(["", "## Removed", ""])
    if diff["removed"]:
        for item in diff["removed"]:
            lines.append(f"- `{item['slug']}` — {item.get('title') or '(no title)'} — {item.get('url') or ''}".rstrip(" —"))
    else:
        lines.append("- (none)")
    lines.append("")
    return "\n".join(lines)


def _is_relative_to(path: Path, parent: Path) -> bool:
    try:
        path.resolve().relative_to(parent.resolve())
        return True
    except ValueError:
        return False


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Diff two M3 component snapshots without mutating references.")
    parser.add_argument("--old", required=True, help="Previous/baseline snapshot JSON")
    parser.add_argument("--new", required=True, help="New snapshot JSON")
    parser.add_argument("--out", help="Optional report output path (outside references/)")
    parser.add_argument("--references-dir", help="References directory that must never be written to")
    parser.add_argument("--json", action="store_true", help="Emit JSON diff instead of markdown")
    args = parser.parse_args(argv)

    old_path = Path(args.old)
    new_path = Path(args.new)
    if not old_path.exists() or not new_path.exists():
        print("ERROR: both --old and --new snapshot files must exist.", file=sys.stderr)
        return 2
    try:
        old_data = load_snapshot(old_path)
        new_data = load_snapshot(new_path)
    except Exception as exc:  # noqa: BLE001
        print(f"ERROR: {exc}", file=sys.stderr)
        return 2

    diff = diff_snapshots(old_data, new_data)
    references_dir = Path(args.references_dir) if args.references_dir else DEFAULT_REFERENCES_DIR

    if args.out:
        out_path = Path(args.out)
        resolved_out = out_path.resolve()
        resolved_refs = references_dir.resolve()
        if _is_relative_to(resolved_out, resolved_refs):
            print(
                f"ERROR: refusing to write report inside references directory ({resolved_refs}). "
                "Write the report to a separate review path.",
                file=sys.stderr,
            )
            return 2
        protected_inputs = (old_path, new_path)
        if resolved_out in (p.resolve() for p in protected_inputs):
            print("ERROR: refusing to overwrite an input snapshot.", file=sys.stderr)
            return 2
        if out_path.is_symlink():
            print("ERROR: refusing to write through a symlink report path.", file=sys.stderr)
            return 2
        if out_path.exists():
            try:
                if os.path.samefile(out_path, old_path) or os.path.samefile(out_path, new_path):
                    print("ERROR: refusing to overwrite an input snapshot hard link.", file=sys.stderr)
                    return 2
            except OSError:
                pass
            if out_path.stat().st_nlink > 1:
                print(
                    "ERROR: refusing to overwrite a multiply-linked file (hard link); "
                    "use a new report path.",
                    file=sys.stderr,
                )
                return 2

    if args.json:
        rendered = json.dumps(diff, indent=2, ensure_ascii=False)
    else:
        rendered = format_markdown(diff, old_path, new_path)

    if args.out:
        out_path = Path(args.out)
        out_path.parent.mkdir(parents=True, exist_ok=True)
        tmp_path = None
        try:
            with tempfile.NamedTemporaryFile(
                mode="w",
                encoding="utf-8",
                dir=out_path.parent,
                prefix=f".{out_path.name}.",
                suffix=".tmp",
                delete=False,
                newline="\n",
            ) as handle:
                tmp_path = Path(handle.name)
                handle.write(rendered)
                handle.flush()
                os.fsync(handle.fileno())
            os.replace(tmp_path, out_path)
            tmp_path = None
        finally:
            if tmp_path is not None:
                tmp_path.unlink(missing_ok=True)
        print(
            f"Report written to {out_path}. "
            f"Summary: added={diff['summary']['added']}, changed={diff['summary']['changed']}, "
            f"removed={diff['summary']['removed']}. No reference files were modified."
        )
    else:
        print(rendered, end="" if rendered.endswith("\n") else "\n")
    return 0


if __name__ == "__main__":
    sys.exit(main())
