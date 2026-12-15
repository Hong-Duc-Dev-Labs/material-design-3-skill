#!/usr/bin/env python3
"""Audit Kotlin/Compose source files for deprecated or no-longer-recommended
Material3 component usage.

Reports file/line locations and reasons for review. Handles:
- `import ... as Alias` import aliases
- simple local `@Composable` wrapper functions and their call sites
- tier-aware classification: expressive-discouraged components (BottomAppBar,
  SegmentedButton, navigation drawer APIs) are only flagged when Expressive is
  available (default tier `expressive_supported`); use `--tier baseline_only`
  to keep baseline components unflagged.

Still-valid traditional components such as Switch (notification toggles),
Checkbox, RadioButton, Button, IconButton, and FloatingActionButton are never
flagged.

Usage:
    python scripts/audit_components.py [PATHS...] [--tier expressive_supported|baseline_only|unknown] [--json] [--strict]
"""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
from pathlib import Path

TIERS = ("expressive_supported", "baseline_only", "unknown")
EXCLUDE_DIRS = {".git", ".gradle", "build", "out", "node_modules", ".idea", ".kotlin"}

STILL_VALID_TRADITIONAL = (
    "Switch",
    "Checkbox",
    "RadioButton",
    "Button",
    "IconButton",
    "FloatingActionButton",
)

RULES = (
    {
        "symbol": "LocalMotionScheme",
        "scope": "all",
        "kind": "deprecated",
        "reason": "LocalMotionScheme is deprecated in Material3 1.5.0; use MaterialTheme.motionScheme.",
        "suggestion": "MaterialTheme.motionScheme",
    },
    {
        "symbol": "SplitButton",
        "scope": "expressive",
        "kind": "alpha_only_removed",
        "reason": "Top-level SplitButton existed only in 1.5.0-alpha26 and was removed before Material3 1.5.0 stable; stable uses SplitButtonLayout + SplitButtonDefaults.",
        "suggestion": "SplitButtonLayout",
    },
    {
        "symbol": "BottomAppBar",
        "scope": "expressive",
        "kind": "no_longer_recommended",
        "reason": "Bottom app bar is no longer recommended in M3 Expressive; migrate to docked or floating toolbar when available.",
        "suggestion": "toolbar-docked / toolbar-floating",
    },
    {
        "symbol": "SingleChoiceSegmentedButtonRow",
        "scope": "expressive",
        "kind": "no_longer_recommended",
        "reason": "Segmented buttons are no longer recommended in M3 Expressive; migrate to a connected ButtonGroup.",
        "suggestion": "ButtonGroup",
    },
    {
        "symbol": "MultiChoiceSegmentedButtonRow",
        "scope": "expressive",
        "kind": "no_longer_recommended",
        "reason": "Segmented buttons are no longer recommended in M3 Expressive; migrate to a connected ButtonGroup.",
        "suggestion": "ButtonGroup",
    },
    {
        "symbol": "SegmentedButton",
        "scope": "expressive",
        "kind": "no_longer_recommended",
        "reason": "Segmented buttons are no longer recommended in M3 Expressive; migrate to a connected ButtonGroup.",
        "suggestion": "ButtonGroup",
    },
    {
        "symbol": "ModalNavigationDrawer",
        "scope": "expressive",
        "kind": "no_longer_recommended",
        "reason": "Navigation drawers are no longer recommended in M3 Expressive; migrate to an expanded navigation rail.",
        "suggestion": "NavigationRail (expanded)",
    },
    {
        "symbol": "NavigationDrawer",
        "scope": "expressive",
        "kind": "no_longer_recommended",
        "reason": "Navigation drawers are no longer recommended in M3 Expressive; migrate to an expanded navigation rail.",
        "suggestion": "NavigationRail (expanded)",
    },
    {
        "symbol": "ModalDrawerSheet",
        "scope": "expressive",
        "kind": "no_longer_recommended",
        "reason": "Navigation drawer sheets are no longer recommended in M3 Expressive; migrate to an expanded navigation rail.",
        "suggestion": "NavigationRail (expanded)",
    },
    {
        "symbol": "PermanentNavigationDrawer",
        "scope": "expressive",
        "kind": "no_longer_recommended",
        "reason": "Navigation drawers are no longer recommended in M3 Expressive; migrate to an expanded navigation rail.",
        "suggestion": "NavigationRail (expanded)",
    },
    {
        "symbol": "PermanentDrawerSheet",
        "scope": "expressive",
        "kind": "no_longer_recommended",
        "reason": "Navigation drawer sheets are no longer recommended in M3 Expressive; migrate to an expanded navigation rail.",
        "suggestion": "NavigationRail (expanded)",
    },
)


def strip_kotlin_comments_and_strings(text: str) -> str:
    """Replace comments and string/char literals with spaces, preserving newlines."""
    out = list(text)
    i = 0
    n = len(text)
    block_depth = 0
    mode = "code"
    while i < n:
        ch = text[i]
        nxt = text[i + 1] if i + 1 < n else ""
        if mode == "code":
            if ch == "/" and nxt == "/":
                out[i] = " "
                out[i + 1] = " "
                i += 2
                mode = "line_comment"
                continue
            if ch == "/" and nxt == "*":
                out[i] = " "
                out[i + 1] = " "
                i += 2
                block_depth = 1
                mode = "block_comment"
                continue
            if ch == '"':
                if text.startswith('"""', i):
                    out[i] = " "
                    out[i + 1] = " "
                    out[i + 2] = " "
                    i += 3
                    mode = "raw_string"
                    continue
                out[i] = " "
                i += 1
                mode = "string"
                continue
            if ch == "'":
                out[i] = " "
                i += 1
                mode = "char"
                continue
            i += 1
            continue
        if mode == "line_comment":
            if ch == "\n":
                mode = "code"
            else:
                out[i] = " "
            i += 1
            continue
        if mode == "block_comment":
            if ch == "/" and nxt == "*":
                out[i] = " "
                out[i + 1] = " "
                i += 2
                block_depth += 1
                continue
            if ch == "*" and nxt == "/":
                out[i] = " "
                out[i + 1] = " "
                i += 2
                block_depth -= 1
                if block_depth <= 0:
                    mode = "code"
                continue
            if ch != "\n":
                out[i] = " "
            i += 1
            continue
        if mode in ("string", "char"):
            quote = '"' if mode == "string" else "'"
            if ch == "\\" and i + 1 < n:
                out[i] = " "
                if text[i + 1] != "\n":
                    out[i + 1] = " "
                i += 2
                continue
            if ch == quote:
                out[i] = " "
                i += 1
                mode = "code"
                continue
            if ch != "\n":
                out[i] = " "
            i += 1
            continue
        if mode == "raw_string":
            if text.startswith('"""', i):
                out[i] = " "
                out[i + 1] = " "
                out[i + 2] = " "
                i += 3
                mode = "code"
                continue
            if ch != "\n":
                out[i] = " "
            i += 1
            continue
    return "".join(out)


def parse_import_aliases(text: str) -> dict[str, str]:
    aliases: dict[str, str] = {}
    pattern = re.compile(
        r"^\s*import\s+([A-Za-z0-9_.]+)\.([A-Za-z_][A-Za-z0-9_]*)\s+as\s+([A-Za-z_][A-Za-z0-9_]*)\s*$"
    )
    for line in text.splitlines():
        match = pattern.match(line)
        if match:
            canonical = match.group(2)
            alias = match.group(3)
            if alias != canonical:
                aliases[alias] = canonical
    return aliases


def match_delimiter(code: str, start: int, open_ch: str, close_ch: str) -> int | None:
    depth = 0
    for index in range(start, len(code)):
        ch = code[index]
        if ch == open_ch:
            depth += 1
        elif ch == close_ch:
            depth -= 1
            if depth == 0:
                return index
    return None


def find_composable_wrappers(code: str) -> list[dict]:
    wrappers = []
    for match in re.finditer(r"@Composable\b", code):
        window_start = match.end()
        window_end = min(len(code), window_start + 600)
        window = code[window_start:window_end]
        fun_match = re.search(r"\bfun\s+([A-Za-z_][A-Za-z0-9_]*)\s*\(", window)
        if not fun_match:
            continue
        name = fun_match.group(1)
        fun_offset = window_start + fun_match.start()
        # Stop if another @Composable appeared before this fun (annotation belongs elsewhere).
        between = code[window_start : window_start + fun_match.start()]
        if "@Composable" in between:
            continue
        paren_open = window_start + fun_match.end() - 1
        paren_close = match_delimiter(code, paren_open, "(", ")")
        if paren_close is None:
            continue
        brace_open = code.find("{", paren_close + 1, min(len(code), paren_close + 400))
        if brace_open == -1:
            continue
        # Reject '=' expression bodies before a later function brace.
        equals = code.find("=", paren_close + 1, brace_open)
        if equals != -1 and "{" not in code[equals:brace_open]:
            # Expression-body wrapper; units until newline.
            newline = code.find("\n", paren_close + 1)
            body_end = newline if newline != -1 else len(code)
            wrappers.append(
                {
                    "name": name,
                    "def_line": code.count("\n", 0, fun_offset) + 1,
                    "body_start": paren_close + 1,
                    "body_end": body_end,
                }
            )
            continue
        brace_close = match_delimiter(code, brace_open, "{", "}")
        if brace_close is None:
            continue
        wrappers.append(
            {
                "name": name,
                "def_line": code.count("\n", 0, fun_offset) + 1,
                "body_start": brace_open + 1,
                "body_end": brace_close,
            }
        )
    # Deduplicate wrappers that may be found twice via repeated annotations.
    unique = {}
    for wrapper in wrappers:
        unique[(wrapper["name"], wrapper["def_line"])] = wrapper
    return list(unique.values())


def active_rules_for_tier(tier: str) -> list[dict]:
    active = []
    for rule in RULES:
        if rule["scope"] == "all" or tier != "baseline_only":
            active.append(rule)
    return active


def find_rule_matches(
    code: str,
    aliases: dict[str, str],
    active_rules: list[dict],
    base_offset: int = 0,
) -> list[dict]:
    """Find rules in a code segment, returning matches with absolute offsets."""
    matches = []
    seen = set()
    for rule in active_rules:
        tokens = [rule["symbol"]]
        for alias, canonical in aliases.items():
            if canonical == rule["symbol"] and alias not in tokens:
                tokens.append(alias)
        for token in tokens:
            pattern = re.compile(rf"\b{re.escape(token)}\b")
            for match in pattern.finditer(code):
                absolute = base_offset + match.start()
                key = (rule["symbol"], token, absolute)
                if key in seen:
                    continue
                seen.add(key)
                matches.append(
                    {
                        "rule": rule,
                        "matched_token": token,
                        "via_alias": token != rule["symbol"],
                        "offset": absolute,
                    }
                )
    matches.sort(key=lambda item: item["offset"])
    return matches


def _line_of(text: str, offset: int) -> int:
    return text.count("\n", 0, offset) + 1


def _column_of(text: str, offset: int) -> int:
    last_newline = text.rfind("\n", 0, offset)
    return offset - last_newline if last_newline != -1 else offset + 1


def _display_path(path: Path) -> str:
    try:
        return str(path.resolve().relative_to(Path.cwd().resolve()))
    except ValueError:
        return str(path)


def collect_kotlin_files(paths: list[str]) -> list[Path]:
    files: list[Path] = []
    for raw in paths:
        path = Path(raw)
        if path.is_file():
            if path.suffix == ".kt":
                files.append(path)
            continue
        if path.is_dir():
            for candidate in sorted(path.rglob("*.kt")):
                if not candidate.is_file():
                    continue
                if any(part in EXCLUDE_DIRS for part in candidate.parts):
                    continue
                files.append(candidate)
    # Deduplicate preserving order.
    return list(dict.fromkeys(files))


def audit_files(files: list[Path], tier: str = "expressive_supported") -> dict:
    active_rules = active_rules_for_tier(tier)
    findings: list[dict] = []
    all_wrappers: list[dict] = []
    file_data: list[dict] = []

    for path in files:
        raw = path.read_text(encoding="utf-8", errors="replace")
        code = strip_kotlin_comments_and_strings(raw)
        aliases = parse_import_aliases(raw)
        display = _display_path(path)
        file_data.append({"path": path, "display": display, "code": code, "aliases": aliases})

        # Direct deprecated/discouraged API usage.
        for match in find_rule_matches(code, aliases, active_rules):
            line = _line_of(code, match["offset"])
            line_text = code.splitlines()[line - 1] if code.splitlines() and line <= len(code.splitlines()) else ""
            stripped_line = line_text.lstrip()
            if stripped_line.startswith("import ") or stripped_line.startswith("package "):
                continue
            rule = match["rule"]
            reason = rule["reason"]
            if tier == "unknown" and rule["scope"] == "expressive":
                reason += " Verify the project capability tier with inspect_project.py."
            findings.append(
                {
                    "file": display,
                    "line": line,
                    "column": _column_of(code, match["offset"]),
                    "kind": rule["kind"],
                    "symbol": rule["symbol"],
                    "matched_token": match["matched_token"],
                    "via_alias": match["via_alias"],
                    "reason": reason,
                    "suggestion": rule["suggestion"],
                    "tier": tier,
                }
            )

        # Local composable wrappers.
        for wrapper in find_composable_wrappers(code):
            body = code[wrapper["body_start"] : wrapper["body_end"]]
            body_matches = find_rule_matches(body, aliases, active_rules, base_offset=wrapper["body_start"])
            if not body_matches:
                continue
            wrapped_symbols = sorted({item["rule"]["symbol"] for item in body_matches})
            wrapper_entry = {
                "name": wrapper["name"],
                "file": display,
                "path": path,
                "def_line": wrapper["def_line"],
                "wrapped_symbols": wrapped_symbols,
                "reasons": sorted(
                    {item["rule"]["reason"] for item in body_matches}
                ),
                "suggestion": sorted({item["rule"]["suggestion"] for item in body_matches}),
            }
            all_wrappers.append(wrapper_entry)
            findings.append(
                {
                    "file": display,
                    "line": wrapper["def_line"],
                    "column": 1,
                    "kind": "wrapper_definition",
                    "symbol": wrapper["name"],
                    "matched_token": wrapper["name"],
                    "via_alias": False,
                    "wrapped_symbols": wrapped_symbols,
                    "reason": (
                        f"Composable wrapper '{wrapper['name']}' uses restricted API(s): "
                        + ", ".join(wrapped_symbols)
                        + ". Review the wrapper implementation."
                    ),
                    "suggestion": "; ".join(wrapper_entry["suggestion"]),
                    "tier": tier,
                }
            )

    # Flag call sites of wrapper composables (cross-file).
    if all_wrappers:
        wrapper_by_name: dict[str, list[dict]] = {}
        for wrapper in all_wrappers:
            wrapper_by_name.setdefault(wrapper["name"], []).append(wrapper)
        for data in file_data:
            code = data["code"]
            lines = code.splitlines()
            for name, wrapper_entries in sorted(wrapper_by_name.items()):
                call_pattern = re.compile(rf"\b{re.escape(name)}\s*\(")
                for line_index, line in enumerate(lines, start=1):
                    stripped = line.lstrip()
                    if stripped.startswith("import ") or stripped.startswith("package "):
                        continue
                    if re.search(rf"\bfun\s+{re.escape(name)}\b", line):
                        continue
                    for match in call_pattern.finditer(line):
                        wrapped_symbols = sorted(
                            {symbol for entry in wrapper_entries for symbol in entry["wrapped_symbols"]}
                        )
                        findings.append(
                            {
                                "file": data["display"],
                                "line": line_index,
                                "column": match.start() + 1,
                                "kind": "wrapper_call",
                                "symbol": name,
                                "matched_token": name,
                                "via_alias": False,
                                "wrapped_symbols": wrapped_symbols,
                                "reason": (
                                    f"Calls wrapper composable '{name}' which uses restricted API(s): "
                                    + ", ".join(wrapped_symbols)
                                    + "."
                                ),
                                "suggestion": "; ".join(
                                    sorted({s for e in wrapper_entries for s in e["suggestion"]})
                                ),
                                "tier": tier,
                            }
                        )

    # Deduplicate identical findings.
    unique = []
    seen = set()
    for finding in findings:
        key = (
            finding["file"],
            finding["line"],
            finding["kind"],
            finding["symbol"],
            finding.get("matched_token"),
        )
        if key in seen:
            continue
        seen.add(key)
        unique.append(finding)
    unique.sort(key=lambda f: (f["file"], f["line"], f["column"], f["kind"], f["symbol"]))

    return {
        "tier": tier,
        "files_scanned": len(files),
        "findings": unique,
        "still_valid_traditional": list(STILL_VALID_TRADITIONAL),
        "summary": {
            "findings": len(unique),
            "files_scanned": len(files),
        },
        "mutates_project": False,
    }


def format_text(result: dict) -> str:
    lines = []
    for finding in result["findings"]:
        alias_note = ""
        if finding.get("via_alias"):
            alias_note = f" (import alias '{finding.get('matched_token')}' -> {finding.get('symbol')})"
        lines.append(
            f"{finding['file']}:{finding['line']}:{finding['column']}: "
            f"[{finding['kind']}] {finding['symbol']}{alias_note} — {finding['reason']} "
            f"Suggestion: {finding.get('suggestion')}"
        )
    if not result["findings"]:
        lines.append("No restricted component usage found.")
    lines.append(
        f"Summary: {len(result['findings'])} finding(s) in {result['files_scanned']} Kotlin file(s) "
        f"(tier={result['tier']}). Still-valid traditional components are not flagged: "
        + ", ".join(result["still_valid_traditional"])
        + "."
    )
    return "\n".join(lines)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Audit Kotlin/Compose files for deprecated or no-longer-recommended Material3 components."
    )
    parser.add_argument("paths", nargs="*", default=["."], help="Kotlin files or directories to scan")
    parser.add_argument(
        "--tier",
        choices=TIERS,
        default="expressive_supported",
        help="Project capability tier (default: expressive_supported; baseline_only suppresses Expressive-only recommendations)",
    )
    parser.add_argument("--json", action="store_true", help="Print JSON report")
    parser.add_argument("--strict", action="store_true", help="Exit 1 when findings are present")
    args = parser.parse_args(argv)

    files = collect_kotlin_files(args.paths or ["."])
    result = audit_files(files, tier=args.tier)
    if args.json:
        print(json.dumps(result, indent=2, ensure_ascii=False))
    else:
        print(format_text(result))
    if args.strict and result["findings"]:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
