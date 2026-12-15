#!/usr/bin/env python3
"""Install the optional Essentials-style Compose patterns into an Android module.

These are opt-in, state-hoisted helpers for an explicitly requested
Essentials-style task (grouped settings, adaptive list-detail, floating pill
toolbar). They are not the default Material 3 kit and never replace the app's
theme or shell.

Every manifest entry is verified (existing file + SHA-256) before the first
write. Existing user files are skipped unless --force is passed; --force writes
a same-directory temp file and swaps it in with os.replace(). Symlink/junction
escapes and non-regular destinations are rejected; a multiply-linked
destination is replaced at the path only (the other hard link is untouched).

Usage:
  python scripts/install_essentials.py --module app --package com.acme.demo \
      [--only grouped-settings,adaptive-list-detail,floating-toolbar] \
      [--source-set kotlin|java] [--dry-run] [--force]
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import sys
import tempfile
from pathlib import Path

SCRIPT_DIR = Path(__file__).resolve().parent
SKILL_DIR = SCRIPT_DIR.parent
ESSENTIALS_DIR = SKILL_DIR / "assets" / "essentials"
MANIFEST_PATH = ESSENTIALS_DIR / "manifest.json"
PACKAGE_RE = re.compile(r"[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+")


class InstallError(RuntimeError):
    """Fatal pre-flight or filesystem error; nothing is written after this."""


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(65536), b""):
            digest.update(chunk)
    return digest.hexdigest()


def is_link_like(path: Path) -> bool:
    """True for symlinks and (on Windows) NTFS junctions."""
    if os.path.islink(path):
        return True
    is_junction = getattr(os.path, "isjunction", None)
    if is_junction is not None:
        try:
            return bool(is_junction(path))
        except OSError:
            return False
    try:
        # Windows < 3.12 fallback: a junction is a reparse point with a link flag.
        return path.is_symlink()
    except OSError:
        return False


def real(path: Path) -> Path:
    # Resolves symlinks and junctions; strict=False allows non-existent tails.
    return Path(os.path.realpath(path))


def is_within(child: Path, root: Path) -> bool:
    try:
        child.relative_to(root)
        return True
    except ValueError:
        return False


def load_manifest(manifest_path: Path = MANIFEST_PATH, assets_dir: Path = ESSENTIALS_DIR) -> dict:
    if not manifest_path.is_file():
        raise InstallError(f"manifest not found: {manifest_path}")
    try:
        data = json.loads(manifest_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise InstallError(f"cannot read manifest {manifest_path}: {exc}") from exc
    groups = data.get("groups")
    if not isinstance(groups, dict) or not groups:
        raise InstallError(f"manifest has no groups: {manifest_path}")
    assets_real = real(assets_dir)
    for group, spec in groups.items():
        files = spec.get("files") if isinstance(spec, dict) else None
        if not isinstance(files, list) or not files:
            raise InstallError(f"group '{group}' has no source files in the manifest")
        for entry in files:
            source_rel = entry.get("source")
            target_rel = entry.get("target")
            expected = entry.get("sha256")
            if not source_rel or not target_rel or not expected:
                raise InstallError(f"group '{group}' has an incomplete manifest entry: {entry}")
            source = real(assets_dir / source_rel)
            if not is_within(source, assets_real):
                raise InstallError(f"group '{group}' source escapes assets dir: {source_rel}")
            if not source.is_file():
                raise InstallError(f"group '{group}' is missing required source file: {source}")
            actual = sha256_file(source)
            if actual != expected:
                raise InstallError(
                    f"group '{group}' source hash mismatch for {source_rel}: "
                    f"expected {expected}, got {actual}"
                )
            target_path = Path(target_rel)
            if target_path.is_absolute() or ".." in target_path.parts:
                raise InstallError(f"group '{group}' has an unsafe target: {target_rel}")
    return data


def check_destination_safety(root: Path, root_real: Path, dst: Path) -> None:
    """Reject any existing symlink/junction component and any non-file target."""
    current = root
    for part in dst.relative_to(root).parts:
        current = current / part
        if is_link_like(current):
            raise InstallError(
                f"refusing to write through symlink/junction: {current} -> {real(current)}"
            )
        if not is_within(real(current), root_real):
            raise InstallError(f"destination escapes module root: {current}")
    if dst.exists():
        if not dst.is_file():
            raise InstallError(f"destination is not a regular file: {dst}")
        # realpath again on the final file to catch a link created since traversal.
        if not is_within(real(dst), root_real):
            raise InstallError(f"destination resolves outside module root: {dst}")


def atomic_write(dst: Path, data: bytes) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    fd, tmp_name = tempfile.mkstemp(prefix=".md3-essentials-", suffix=".tmp", dir=str(dst.parent))
    tmp = Path(tmp_name)
    try:
        with os.fdopen(fd, "wb") as handle:
            handle.write(data)
            handle.flush()
            os.fsync(handle.fileno())
        os.replace(tmp, dst)
    except BaseException:
        try:
            tmp.unlink()
        except OSError:
            pass
        raise


def render(text: str, package: str) -> str:
    return text.replace("__PACKAGE__", package)


def install(
    module: Path,
    package: str,
    groups: list[str],
    source_set: str = "kotlin",
    force: bool = False,
    dry_run: bool = False,
    manifest_path: Path = MANIFEST_PATH,
    assets_dir: Path = ESSENTIALS_DIR,
) -> dict:
    if not PACKAGE_RE.fullmatch(package):
        raise InstallError("--package must look like com.example.app")
    module = module.resolve()
    if not (module / "src" / "main").is_dir():
        raise InstallError(f"{module} has no src/main; pass the Android app module directory")
    root_real = real(module)

    manifest = load_manifest(manifest_path, assets_dir)
    manifest_groups = manifest["groups"]
    unknown = [g for g in groups if g not in manifest_groups]
    if unknown:
        raise InstallError(f"unknown group(s): {', '.join(unknown)}")
    if not groups:
        raise InstallError("no groups selected")

    package_dir = module / "src" / "main" / source_set / Path(*package.split("."))
    planned: list[dict] = []
    for group in groups:
        for entry in manifest_groups[group]["files"]:
            source = assets_dir / entry["source"]
            dst = package_dir / entry["target"]
            check_destination_safety(module, root_real, dst)
            planned.append(
                {
                    "group": group,
                    "source": source,
                    "dst": dst,
                    "exists": dst.exists(),
                    "action": None,
                }
            )

    written = skipped = 0
    for item in planned:
        dst: Path = item["dst"]
        if item["exists"] and not force:
            print(f"skip   {dst} (exists; use --force to replace)")
            item["action"] = "skip"
            skipped += 1
            continue
        print(f"{'would replace' if dry_run and item['exists'] else 'would write' if dry_run else 'replace' if item['exists'] else 'write'} {dst}")
        item["action"] = "write"
        written += 1
        if dry_run:
            continue
        text = render(item["source"].read_text(encoding="utf-8"), package)
        atomic_write(dst, text.encode("utf-8"))
    print(f"\n{written} {'would be ' if dry_run else ''}written, {skipped} skipped.")
    print(
        "Opt-in patterns only. Re-read references/platforms/android-compose.md for theme, "
        "state hoisting, and verification expectations."
    )
    return {"written": written, "skipped": skipped, "items": planned}


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter
    )
    parser.add_argument("--module", required=True, help="Android app module directory (contains src/main)")
    parser.add_argument("--package", required=True, help="Application package, e.g. com.acme.demo")
    parser.add_argument("--source-set", default="kotlin", choices=["kotlin", "java"])
    parser.add_argument(
        "--only",
        default="all",
        help="comma list of groups (default: all from manifest): grouped-settings,adaptive-list-detail,floating-toolbar",
    )
    parser.add_argument("--force", action="store_true", help="replace existing files atomically")
    parser.add_argument("--dry-run", action="store_true", help="validate and report without writing")
    parser.add_argument("--manifest", default=str(MANIFEST_PATH), help=argparse.SUPPRESS)
    parser.add_argument("--assets", default=str(ESSENTIALS_DIR), help=argparse.SUPPRESS)
    args = parser.parse_args(argv)

    manifest_path = Path(args.manifest).resolve()
    assets_dir = Path(args.assets).resolve()
    raw_groups = args.only.strip()
    if raw_groups == "all":
        try:
            groups = list(load_manifest(manifest_path, assets_dir)["groups"].keys())
        except InstallError as exc:
            print(f"error: {exc}", file=sys.stderr)
            return 2
    else:
        groups = [g.strip() for g in raw_groups.split(",") if g.strip()]

    try:
        install(
            module=Path(args.module),
            package=args.package,
            groups=groups,
            source_set=args.source_set,
            force=args.force,
            dry_run=args.dry_run,
            manifest_path=manifest_path,
            assets_dir=assets_dir,
        )
    except InstallError as exc:
        print(f"error: {exc}", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    sys.exit(main())
