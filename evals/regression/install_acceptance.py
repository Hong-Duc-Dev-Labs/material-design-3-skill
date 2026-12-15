#!/usr/bin/env python3
"""Acceptance test for the packaged skill: install, reinstall, and rollback.

Steps:
  1. Extract the zip into two simulated skill roots; verify extracted tree hash
     equals the zip's extracted hash and no excluded/extra files are present.
  2. Reinstall over both roots; verify the tree hash is unchanged and file counts
     match (no duplicate files/triggers).
  3. Failure injection: install to a fresh pair where the second target has a
     blocking directory at md3-design/SKILL.md. The transaction must restore the
     first target from backup and leave the second target's pre-install tree
     unchanged (per-target backup hash comparison).

Writes a JSON report to --report. Exit 0 only when every assertion passes.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import shutil
import sys
import tempfile
import zipfile
from pathlib import Path


def tree_hash(root: Path) -> tuple[str, int]:
    digest = hashlib.sha256()
    count = 0
    if not root.exists():
        return digest.hexdigest(), 0
    for path in sorted(p for p in root.rglob("*") if p.is_file()):
        rel = path.relative_to(root).as_posix()
        digest.update(rel.encode("utf-8") + b"\0")
        digest.update(hashlib.sha256(path.read_bytes()).hexdigest().encode("ascii") + b"\n")
        count += 1
    return digest.hexdigest(), count


def zip_members(zip_path: Path) -> list[str]:
    with zipfile.ZipFile(zip_path) as zf:
        return sorted(zf.namelist())


def extract_zip(zip_path: Path, dest: Path) -> Path:
    dest.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(zip_path) as zf:
        for info in zf.infolist():
            name = info.filename
            if name.startswith("/") or ".." in Path(name).parts:
                raise RuntimeError(f"unsafe archive member: {name}")
            if info.is_dir():
                continue
            target = dest / name
            target.parent.mkdir(parents=True, exist_ok=True)
            with zf.open(info) as src, target.open("wb") as dst:
                shutil.copyfileobj(src, dst)
    roots = [p for p in dest.iterdir() if p.is_dir()]
    if len(roots) != 1:
        raise RuntimeError(f"expected one root folder in zip, got {roots}")
    return roots[0]


def install_transaction(zip_path: Path, target_roots: list[Path], backup_root: Path) -> list[Path]:
    """Install the zip into every target root; restore all targets if any fails."""
    backup_root.mkdir(parents=True, exist_ok=True)
    extract_dir = Path(tempfile.mkdtemp(prefix="md3-extract-", dir=str(backup_root)))
    try:
        src = extract_zip(zip_path, extract_dir)
    except Exception:
        shutil.rmtree(extract_dir, ignore_errors=True)
        raise
    installed: list[Path] = []
    backups: list[tuple[Path, Path | None]] = []
    try:
        for index, root in enumerate(target_roots):
            root.mkdir(parents=True, exist_ok=True)
            dst = root / src.name
            backup: Path | None = None
            if dst.exists():
                backup = backup_root / f"backup-{index}-{root.name}"
                if backup.exists():
                    shutil.rmtree(backup)
                shutil.copytree(dst, backup)
            backups.append((dst, backup))
            # Merge-copy file by file (overwrite in place) so a user file/dir that
            # blocks a destination path causes a real mid-install failure; the
            # outer handler then restores every target from its backup.
            for src_path in sorted(src.rglob("*")):
                rel = src_path.relative_to(src)
                dst_path = dst / rel
                if src_path.is_dir():
                    dst_path.mkdir(parents=True, exist_ok=True)
                else:
                    if dst_path.exists() and dst_path.is_dir():
                        raise IsADirectoryError(f"blocked file path: {dst_path}")
                    dst_path.parent.mkdir(parents=True, exist_ok=True)
                    shutil.copyfile(src_path, dst_path)
            installed.append(dst)
        return installed
    except Exception:
        # Roll back every target to its per-target backup (or remove if it was absent).
        for dst, backup in reversed(backups):
            if dst.exists():
                shutil.rmtree(dst, ignore_errors=True)
            if backup is not None and backup.exists():
                shutil.copytree(backup, dst)
        raise
    finally:
        shutil.rmtree(extract_dir, ignore_errors=True)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--zip", required=True)
    parser.add_argument("--work-dir", required=True)
    parser.add_argument("--report", required=True)
    args = parser.parse_args(argv)

    zip_path = Path(args.zip).resolve()
    work = Path(args.work_dir).resolve()
    report_path = Path(args.report).resolve()
    if work.exists():
        shutil.rmtree(work)
    work.mkdir(parents=True)

    members = zip_members(zip_path)
    bad_members = [m for m in members if "__pycache__" in m or m.endswith((".pyc", ".env"))]
    checks: list[dict] = []

    def record(name: str, ok: bool, detail: str = "") -> None:
        checks.append({"check": name, "ok": bool(ok), "detail": detail})
        print(f"{'PASS' if ok else 'FAIL'} {name} {detail}")

    record("archive has no excluded/secret members", not bad_members, ",".join(bad_members[:3]))

    ref_extract = work / "reference-extract"
    ref = extract_zip(zip_path, ref_extract)
    ref_hash, ref_count = tree_hash(ref)

    # Fresh clean install into two simulated targets.
    sim_a_root = work / "sim-gemini" / "skills"
    sim_b_root = work / "sim-agents" / "skills"
    backup_root = work / "backup"
    a, b = install_transaction(zip_path, [sim_a_root, sim_b_root], backup_root)
    hash_a, count_a = tree_hash(a)
    hash_b, count_b = tree_hash(b)
    record("clean install tree matches archive", hash_a == ref_hash and hash_b == ref_hash, f"{count_a}/{count_b}/{ref_count} files")
    record("no duplicate trigger files (.env/.pyc/__pycache__)", not list(a.rglob("*.pyc")) and not list(a.rglob("__pycache__")))

    # Reinstall over existing targets: same hashes, same file counts.
    a2, b2 = install_transaction(zip_path, [sim_a_root, sim_b_root], backup_root)
    hash_a2, count_a2 = tree_hash(a2)
    hash_b2, count_b2 = tree_hash(b2)
    record("reinstall is idempotent", hash_a2 == ref_hash and hash_b2 == ref_hash and count_a2 == ref_count and count_b2 == ref_count)

    # Failure injection: second target blocks the SKILL.md path with a directory.
    fail_a_root = work / "fail-gemini" / "skills"
    fail_b_root = work / "fail-agents" / "skills"
    fail_b_target = fail_b_root / ref.name
    (fail_b_target / "SKILL.md").mkdir(parents=True)
    marker = fail_b_target / "user-marker.txt"
    marker.write_text("keep me", encoding="utf-8")
    b_before_hash, b_before_count = tree_hash(fail_b_target)
    a_before_hash, a_before_count = tree_hash(fail_a_root)

    failed = False
    try:
        install_transaction(zip_path, [fail_a_root, fail_b_root], backup_root / "fail")
    except Exception as exc:  # expected on second target
        failed = True
        failure_message = str(exc)
    else:
        failure_message = "no failure raised"

    a_after_hash, a_after_count = tree_hash(fail_a_root)
    b_after_hash, b_after_count = tree_hash(fail_b_target)
    record("second-target failure is detected", failed, failure_message[:120])
    record(
        "first target restored after second-target failure",
        a_after_hash == a_before_hash and a_after_count == a_before_count,
        f"{a_before_count} files -> {a_after_count} files",
    )
    record(
        "second target restored from its backup after failure",
        b_after_hash == b_before_hash and b_after_count == b_before_count and marker.read_text(encoding="utf-8") == "keep me",
        f"{b_before_count} files -> {b_after_count} files",
    )

    ok = all(c["ok"] for c in checks)
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(
        json.dumps(
            {
                "zip": str(zip_path).replace("\\", "/"),
                "zip_sha256": hashlib.sha256(zip_path.read_bytes()).hexdigest(),
                "archive_members": len(members),
                "reference_files": ref_count,
                "reference_tree_sha256": ref_hash,
                "checks": checks,
                "ok": ok,
            },
            indent=2,
        ),
        encoding="utf-8",
    )
    print(f"Report: {report_path}")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
