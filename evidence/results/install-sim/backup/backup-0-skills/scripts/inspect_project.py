#!/usr/bin/env python3
"""Inspect an Android/Gradle project for its Compose Material3 version and
Expressive capability tier.

Read-only by design: this script never edits Gradle files, never upgrades
dependencies, and never runs Gradle. When declarations conflict or a Compose
BOM hides the resolved version, it instructs the user/agent to run
dependencyInsight on a trusted project.

Usage:
    python inspect_project.py [PROJECT_DIR] [--resolved RESOLVED.txt] [--json]

Resolved output can be saved from:
    ./gradlew :app:dependencyInsight --dependency androidx.compose.material3:material3 --configuration debugRuntimeClasspath
"""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

MATERIAL3_ARTIFACT = "androidx.compose.material3:material3"
BOM_ARTIFACT = "androidx.compose:compose-bom"
EXCLUDE_DIRS = {".git", ".gradle", "build", "out", "node_modules", ".idea", ".kotlin"}
GRADLE_FILE_NAMES = {"build.gradle", "build.gradle.kts"}
EXPRESSIVE_STABLE = (1, 5, 0)

DEPENDENCY_INSIGHT_CMD = (
    ".\\.gradlew.bat :app:dependencyInsight --dependency "
    "androidx.compose.material3:material3 --configuration debugRuntimeClasspath"
)
DEPENDENCIES_CMD = ".\\.gradlew.bat :app:dependencies --configuration debugRuntimeClasspath"


def read_text(path: Path) -> str:
    return path.read_text(encoding="utf-8", errors="replace")


def line_number(text: str, offset: int) -> int:
    return text.count("\n", 0, offset) + 1


def strip_gradle_comments(text: str) -> str:
    """Remove // and /* */ comments while preserving line breaks."""
    out = []
    i = 0
    n = len(text)
    in_string = None
    while i < n:
        ch = text[i]
        if in_string:
            out.append(ch)
            if ch == "\\" and i + 1 < n:
                out.append(text[i + 1])
                i += 2
                continue
            if ch == in_string:
                in_string = None
            i += 1
            continue
        if ch in ("'", '"'):
            in_string = ch
            out.append(ch)
            i += 1
            continue
        if ch == "/" and i + 1 < n and text[i + 1] == "/":
            i += 2
            while i < n and text[i] != "\n":
                i += 1
            continue
        if ch == "/" and i + 1 < n and text[i + 1] == "*":
            i += 2
            while i + 1 < n and not (text[i] == "*" and text[i + 1] == "/"):
                if text[i] == "\n":
                    out.append("\n")
                i += 1
            i += 2
            continue
        out.append(ch)
        i += 1
    return "".join(out)


def clean_version(raw: str) -> str:
    return raw.strip().strip("'\"").rstrip(",;)\n\r")


def resolve_template(value: str, variables: dict[str, str]) -> str | None:
    value = clean_version(value)
    if not value:
        return None

    def repl_dollar_brace(match: re.Match[str]) -> str:
        name = match.group(1)
        return variables.get(name, match.group(0))

    resolved = re.sub(r"\$\{([A-Za-z_][A-Za-z0-9_]*)\}", repl_dollar_brace, value)
    resolved = re.sub(
        r"\$([A-Za-z_][A-Za-z0-9_]*)",
        lambda m: variables.get(m.group(1), m.group(0)),
        resolved,
    )
    if "$" in resolved:
        return None
    return resolved


def parse_version_string(raw: str) -> dict | None:
    cleaned = clean_version(raw)
    match = re.match(r"^(\d+)\.(\d+)(?:\.(\d+))?(?:-([A-Za-z0-9._-]+))?$", cleaned)
    if not match:
        return None
    base = (
        int(match.group(1)),
        int(match.group(2)),
        int(match.group(3)) if match.group(3) is not None else 0,
    )
    return {"raw": cleaned, "base": base, "prerelease": match.group(4)}


def classify_version(raw: str) -> tuple[str, list[str]]:
    parsed = parse_version_string(raw)
    if parsed is None:
        return "unknown", [f"Unrecognized Material3 version '{raw}'; inspect manually."]
    warnings: list[str] = []
    if parsed["prerelease"] and parsed["base"] >= EXPRESSIVE_STABLE:
        warnings.append(
            f"Material3 {parsed['raw']} is a pre-release version; its symbols can differ from "
            "1.5.0 stable (for example the alpha-only SplitButton). Treat the tier as unknown "
            "until a stable 1.5.0+ version is resolved."
        )
        return "unknown", warnings
    if parsed["base"] >= EXPRESSIVE_STABLE:
        return "expressive_supported", warnings
    return "baseline_only", warnings


def collect_scoped_files(root: Path, filename: str) -> list[Path]:
    files: list[Path] = []
    for path in sorted(root.rglob(filename)):
        if not path.is_file():
            continue
        if any(part in EXCLUDE_DIRS for part in path.parts):
            continue
        files.append(path)
    return files


def collect_gradle_files(root: Path) -> list[Path]:
    files = set()
    for name in GRADLE_FILE_NAMES:
        files.update(collect_scoped_files(root, name))
    return sorted(files)


def parse_properties(root: Path) -> dict[str, str]:
    variables: dict[str, str] = {}
    for props in collect_scoped_files(root, "gradle.properties"):
        for line in read_text(props).splitlines():
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            key, value = line.split("=", 1)
            key = key.strip()
            value = clean_version(value.split("#", 1)[0])
            if key and value:
                variables[key] = value
    return variables


def parse_toml(text: str) -> dict:
    """Small stdlib-only TOML subset parser for libs.versions.toml."""
    sections: dict[str, dict[str, str]] = {"versions": {}, "libraries": {}, "bundles": {}}
    current = None
    for raw_line in text.splitlines():
        line = raw_line.strip()
        if not line or line.startswith("#"):
            continue
        section_match = re.match(r"^\[([^\]]+)\]$", line)
        if section_match:
            current = section_match.group(1).strip()
            sections.setdefault(current, {})
            continue
        if current not in sections:
            continue
        if "=" not in line:
            continue
        key, value = line.split("=", 1)
        key = key.strip()
        value = value.strip()
        sections[current][key] = value
    return sections


def parse_version_catalogs(root: Path) -> tuple[dict[str, str], dict[str, dict]]:
    """Return (versions_by_name, libraries_by_accessor)."""
    versions: dict[str, str] = {}
    libraries: dict[str, dict] = {}
    for toml_path in collect_scoped_files(root, "libs.versions.toml"):
        sections = parse_toml(read_text(toml_path))
        local_versions: dict[str, str] = {}
        for key, raw in sections.get("versions", {}).items():
            match = re.search(r"['\"]([^'\"]+)['\"]", raw)
            if match:
                local_versions[key] = clean_version(match.group(1))
                versions[f"{toml_path}:{key}"] = local_versions[key]
        for alias, raw in sections.get("libraries", {}).items():
            accessor = re.sub(r"[-_.]", ".", alias)
            module = None
            artifact_group = None
            artifact_name = None
            version_ref = None
            version_inline = None
            string_match = re.match(r"^['\"]([^:'\"]+):([^:'\"]+)(?::([^'\"]+))?['\"]$", raw)
            if string_match:
                artifact_group = string_match.group(1)
                artifact_name = string_match.group(2)
                module = f"{artifact_group}:{artifact_name}"
                if string_match.group(3):
                    version_inline = clean_version(string_match.group(3))
            else:
                module_match = re.search(r"(?:module|name)\s*=\s*['\"]([^'\"]+)['\"]", raw)
                group_match = re.search(r"group\s*=\s*['\"]([^'\"]+)['\"]", raw)
                name_match = re.search(r"name\s*=\s*['\"]([^'\"]+)['\"]", raw)
                if module_match and ":" in module_match.group(1):
                    module = module_match.group(1)
                    artifact_group, artifact_name = module.split(":", 1)
                else:
                    if group_match:
                        artifact_group = group_match.group(1)
                    if name_match:
                        artifact_name = name_match.group(1)
                    if artifact_group and artifact_name:
                        module = f"{artifact_group}:{artifact_name}"
                ref_match = re.search(r"version\.ref\s*=\s*['\"]([^'\"]+)['\"]", raw)
                if ref_match:
                    version_ref = ref_match.group(1)
                inline_match = re.search(r"version\s*=\s*['\"]([^'\"]+)['\"]", raw)
                if inline_match:
                    version_inline = clean_version(inline_match.group(1))
            resolved = None
            if version_ref:
                resolved = local_versions.get(version_ref)
                if resolved is None:
                    resolved = versions.get(f"{toml_path}:{version_ref}")
            elif version_inline:
                resolved = version_inline
            libraries[accessor] = {
                "alias": alias,
                "module": module,
                "group": artifact_group,
                "artifact": artifact_name,
                "version": resolved,
                "version_ref": version_ref,
                "version_inline": version_inline,
                "file": str(toml_path),
            }
    return versions, libraries


def collect_script_variables(gradle_files: list[Path], base_vars: dict[str, str]) -> dict[str, str]:
    variables = dict(base_vars)
    patterns = [
        re.compile(r"\b(?:val|var|def|let)\s+([A-Za-z_][A-Za-z0-9_]*)\s*=\s*[\"']([^\"']+)[\"']"),
        re.compile(r"\bext\.([A-Za-z_][A-Za-z0-9_]*)\s*=\s*[\"']([^\"']+)[\"']"),
        re.compile(r"\bext\[\s*[\"']([A-Za-z_][A-Za-z0-9_]*)[\"']\s*\]\s*=\s*[\"']([^\"']+)[\"']"),
        re.compile(r"^\s*([A-Za-z_][A-Za-z0-9_]*)\s*=\s*[\"']([^\"']+)[\"']", re.MULTILINE),
    ]
    for path in gradle_files:
        text = strip_gradle_comments(read_text(path))
        for pattern in patterns:
            for match in pattern.finditer(text):
                key, value = match.group(1), clean_version(match.group(2))
                if key and value:
                    variables[key] = value
    return variables


def parse_gradle_files(
    root: Path,
    gradle_files: list[Path],
    variables: dict[str, str],
    libraries: dict[str, dict],
) -> tuple[list[dict], list[dict], list[str]]:
    material3_entries: list[dict] = []
    bom_entries: list[dict] = []
    warnings: list[str] = []

    coord_pattern = re.compile(
        r"[\"'](androidx\.compose\.material3:material3)(?::([^\"']*))?[\"']"
    )
    bom_pattern = re.compile(r"[\"'](androidx\.compose:compose-bom)(?::([^\"']*))?[\"']")
    catalog_ref_pattern = re.compile(r"\blibs\.([A-Za-z0-9_]+(?:\.[A-Za-z0-9_]+)*)")

    for path in gradle_files:
        rel = str(path.relative_to(root))
        raw = read_text(path)
        text = strip_gradle_comments(raw)

        for match in coord_pattern.finditer(text):
            module = match.group(1)
            raw_version = (match.group(2) or "").strip()
            if raw_version.startswith(":"):
                raw_version = raw_version[1:]
            if not raw_version or raw_version.startswith("$") or raw_version.startswith("+"):
                resolved = resolve_template(raw_version, variables) if raw_version else None
                if not raw_version:
                    warnings.append(
                        f"{rel}:{line_number(text, match.start())}: {module} has no explicit version "
                        "(likely BOM-managed); resolved version not available from declarations."
                    )
                    material3_entries.append(
                        {
                            "module": module,
                            "version": None,
                            "file": rel,
                            "line": line_number(text, match.start()),
                            "origin": "gradle_dependency_versionless",
                        }
                    )
                    continue
            else:
                resolved = resolve_template(raw_version, variables)
            if resolved:
                material3_entries.append(
                    {
                        "module": module,
                        "version": resolved,
                        "file": rel,
                        "line": line_number(text, match.start()),
                        "origin": "gradle_dependency",
                    }
                )
            else:
                warnings.append(
                    f"{rel}:{line_number(text, match.start())}: could not resolve material3 version "
                    f"template '{raw_version}'. Inspect manually."
                )

        for match in bom_pattern.finditer(text):
            raw_version = (match.group(2) or "").strip()
            if raw_version.startswith(":"):
                raw_version = raw_version[1:]
            resolved = resolve_template(raw_version, variables) if raw_version else None
            if resolved:
                bom_entries.append(
                    {
                        "module": match.group(1),
                        "version": resolved,
                        "file": rel,
                        "line": line_number(text, match.start()),
                        "origin": "bom",
                    }
                )

        for match in catalog_ref_pattern.finditer(text):
            accessor = match.group(1)
            lib = libraries.get(accessor)
            if not lib:
                continue
            module = lib.get("module") or ""
            if module == MATERIAL3_ARTIFACT:
                version = lib.get("version")
                if version:
                    material3_entries.append(
                        {
                            "module": module,
                            "version": version,
                            "file": rel,
                            "line": line_number(text, match.start()),
                            "origin": "version_catalog_alias",
                            "catalog": lib.get("file"),
                            "alias": lib.get("alias"),
                        }
                    )
                else:
                    warnings.append(
                        f"{rel}:{line_number(text, match.start())}: catalog alias '{lib.get('alias')}' "
                        "for material3 has no resolvable version (BOM-managed?)."
                    )
            elif module == BOM_ARTIFACT:
                version = lib.get("version")
                if version:
                    bom_entries.append(
                        {
                            "module": module,
                            "version": version,
                            "file": rel,
                            "line": line_number(text, match.start()),
                            "origin": "bom_catalog_alias",
                            "catalog": lib.get("file"),
                            "alias": lib.get("alias"),
                        }
                    )

        # Catalog declarations that are not referenced by a build file still
        # describe a declared version; include them with their catalog location.
        for accessor, lib in libraries.items():
            if not any(
                e.get("alias") == lib.get("alias") and e.get("origin") == "version_catalog_alias"
                for e in material3_entries
            ) and lib.get("module") == MATERIAL3_ARTIFACT and lib.get("version"):
                if not any(e.get("catalog") == lib.get("file") and e.get("alias") == lib.get("alias") for e in material3_entries):
                    material3_entries.append(
                        {
                            "module": lib.get("module"),
                            "version": lib.get("version"),
                            "file": f"{lib.get('file')}::{lib.get('alias')}",
                            "line": 0,
                            "origin": "version_catalog_declaration",
                            "catalog": lib.get("file"),
                            "alias": lib.get("alias"),
                        }
                    )
            if lib.get("module") == BOM_ARTIFACT and lib.get("version"):
                if not any(e.get("catalog") == lib.get("file") and e.get("alias") == lib.get("alias") for e in bom_entries):
                    bom_entries.append(
                        {
                            "module": lib.get("module"),
                            "version": lib.get("version"),
                            "file": f"{lib.get('file')}::{lib.get('alias')}",
                            "line": 0,
                            "origin": "bom_catalog_declaration",
                            "catalog": lib.get("file"),
                            "alias": lib.get("alias"),
                        }
                    )

    return material3_entries, bom_entries, warnings


def parse_resolved_output(path: Path) -> tuple[list[dict], list[str]]:
    entries: list[dict] = []
    warnings: list[str] = []
    if not path.exists():
        return entries, [f"Resolved dependency file not found: {path}"]
    text = read_text(path)
    pattern = re.compile(r"androidx\.compose\.material3:material3:([0-9][^\s,;)]*)")
    for idx, line in enumerate(text.splitlines(), start=1):
        match = pattern.search(line)
        if not match:
            continue
        requested = clean_version(match.group(1))
        arrow = re.search(r"->\s*([0-9][^\s,;)]*)", line[match.end():])
        resolved_version = clean_version(arrow.group(1)) if arrow else requested
        entries.append(
            {
                "module": MATERIAL3_ARTIFACT,
                "version": resolved_version,
                "requested_version": requested if arrow else None,
                "file": str(path),
                "line": idx,
                "origin": "resolved_dependency",
            }
        )
    if not entries:
        warnings.append(
            f"Resolved dependency output '{path}' did not contain {MATERIAL3_ARTIFACT}."
        )
    return entries, warnings


def inspect_project(project_dir: Path, resolved_file: Path | None = None) -> dict:
    project_dir = project_dir.resolve()
    result: dict = {
        "project": str(project_dir),
        "material3_version": None,
        "capability_tier": "unknown",
        "expressive_supported": False,
        "bom_version": None,
        "declared_versions": [],
        "resolved_versions": [],
        "sources": [],
        "conflicts": [],
        "warnings": [],
        "next_commands": [],
        "read_only": True,
        "mutates_project": False,
    }
    if not project_dir.exists() or not project_dir.is_dir():
        result["warnings"].append(f"Project directory not found: {project_dir}")
        result["next_commands"].append(DEPENDENCY_INSIGHT_CMD)
        return result

    gradle_files = collect_gradle_files(project_dir)
    base_vars = parse_properties(project_dir)
    variables = collect_script_variables(gradle_files, base_vars)
    _, libraries = parse_version_catalogs(project_dir)
    material3_entries, bom_entries, warnings = parse_gradle_files(
        project_dir, gradle_files, variables, libraries
    )
    resolved_entries: list[dict] = []
    if resolved_file is not None:
        resolved_path = resolved_file if resolved_file.is_absolute() else (project_dir / resolved_file)
        resolved_entries, resolved_warnings = parse_resolved_output(resolved_path)
        warnings.extend(resolved_warnings)

    all_entries = material3_entries + bom_entries + resolved_entries
    # Deduplicate repeated parse hits.
    seen = set()
    deduped = []
    for entry in all_entries:
        key = (
            entry.get("origin"),
            entry.get("file"),
            entry.get("line"),
            entry.get("version"),
            entry.get("alias"),
        )
        if key in seen:
            continue
        seen.add(key)
        deduped.append(entry)

    result["sources"] = deduped
    result["warnings"].extend(warnings)

    declared = [
        e
        for e in deduped
        if e.get("module") == MATERIAL3_ARTIFACT
        and e.get("origin") != "resolved_dependency"
        and e.get("version")
    ]
    declared_versions = sorted({e["version"] for e in declared})
    resolved_versions = sorted({e["version"] for e in resolved_entries if e.get("version")})
    bom_versions = sorted({e["version"] for e in bom_entries if e.get("version")})

    result["declared_versions"] = declared_versions
    result["resolved_versions"] = resolved_versions
    if bom_versions:
        result["bom_version"] = bom_versions[-1]

    effective_version: str | None = None
    conflicts = result["conflicts"]

    if resolved_versions:
        if len(resolved_versions) > 1:
            conflicts.append(
                "Resolved dependency output contains multiple Material3 versions: "
                + ", ".join(resolved_versions)
            )
        else:
            effective_version = resolved_versions[0]
            if declared_versions and declared_versions != [effective_version]:
                conflicts.append(
                    f"Declared Material3 version(s) ({', '.join(declared_versions)}) differ from "
                    f"resolved version ({effective_version})."
                )
    elif len(declared_versions) > 1:
        conflicts.append(
            "Conflicting declared Material3 versions found: " + ", ".join(declared_versions)
        )
    elif len(declared_versions) == 1:
        effective_version = declared_versions[0]
    else:
        if bom_versions:
            result["warnings"].append(
                f"Compose BOM {bom_versions[-1]} found, but no explicit Material3 version could be resolved. "
                "The BOM manages the material3 version; supply --resolved or run dependencyInsight."
            )
        elif not deduped:
            result["warnings"].append(
                "No androidx.compose.material3:material3 dependency was found in Gradle files or version catalogs."
            )

    # BOM plus explicit dependency is useful context even without conflict.
    if bom_versions and declared_versions and not resolved_versions:
        result["warnings"].append(
            f"Both a Compose BOM ({bom_versions[-1]}) and explicit Material3 version(s) "
            f"({', '.join(declared_versions)}) are declared. Confirm the effective version with dependencyInsight."
        )

    if conflicts:
        result["capability_tier"] = "unknown"
        result["material3_version"] = None
        result["warnings"].append(
            "Material3 versions conflict. Run dependencyInsight on a trusted project; "
            "inspect_project.py never upgrades or modifies dependencies."
        )
        result["next_commands"].append(DEPENDENCY_INSIGHT_CMD)
    elif effective_version is not None:
        tier, tier_warnings = classify_version(effective_version)
        result["material3_version"] = effective_version
        result["capability_tier"] = tier
        result["expressive_supported"] = tier == "expressive_supported"
        result["warnings"].extend(tier_warnings)
    else:
        result["capability_tier"] = "unknown"
        result["expressive_supported"] = False
        if bom_versions or not deduped:
            result["next_commands"].append(DEPENDENCIES_CMD)
            result["next_commands"].append(DEPENDENCY_INSIGHT_CMD)

    # Keep next_commands unique and ordered.
    result["next_commands"] = list(dict.fromkeys(result["next_commands"]))
    return result


def format_text(result: dict) -> str:
    lines = []
    lines.append(f"Project: {result['project']}")
    lines.append(f"Material3 version: {result['material3_version'] or 'unknown'}")
    lines.append(
        f"Capability tier: {result['capability_tier']} "
        f"(expressive_supported={str(result['expressive_supported']).lower()})"
    )
    if result.get("bom_version"):
        lines.append(f"Compose BOM: {result['bom_version']}")
    if result.get("declared_versions"):
        lines.append("Declared versions: " + ", ".join(result["declared_versions"]))
    if result.get("resolved_versions"):
        lines.append("Resolved versions: " + ", ".join(result["resolved_versions"]))
    if result.get("sources"):
        lines.append("Sources:")
        for source in result["sources"]:
            loc = f"{source.get('file')}:{source.get('line', 0)}"
            lines.append(
                f"  - {loc} [{source.get('origin')}] {source.get('module')}: {source.get('version') or 'unresolved'}"
            )
    if result.get("conflicts"):
        lines.append("Conflicts:")
        for conflict in result["conflicts"]:
            lines.append(f"  - {conflict}")
    if result.get("warnings"):
        lines.append("Warnings:")
        for warning in result["warnings"]:
            lines.append(f"  - {warning}")
    if result.get("next_commands"):
        lines.append("Next commands (run on a trusted project):")
        for command in result["next_commands"]:
            lines.append(f"  - {command}")
    lines.append("Read-only: no project files were modified.")
    return "\n".join(lines)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Inspect Gradle files for Compose Material3 version and Expressive capability tier (read-only)."
    )
    parser.add_argument("project", nargs="?", default=".", help="Android/Gradle project directory")
    parser.add_argument(
        "--resolved",
        help="Optional resolved dependency output file (dependencies or dependencyInsight dump)",
    )
    parser.add_argument("--json", action="store_true", help="Print JSON output")
    args = parser.parse_args(argv)
    result = inspect_project(Path(args.project), Path(args.resolved) if args.resolved else None)
    if args.json:
        print(json.dumps(result, indent=2, ensure_ascii=False))
    else:
        print(format_text(result))
    return 0


if __name__ == "__main__":
    sys.exit(main())
