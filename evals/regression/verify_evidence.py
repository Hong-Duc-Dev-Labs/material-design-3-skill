#!/usr/bin/env python3
"""Verify the Phase 5 evidence chain for clean-session outputs.

Checks for each slug in evals/briefs/manifest.json:
  1. clean-session project exists and its source tree hash matches the capture metadata,
  2. every target variant screenshot + metadata JSON exists and records the same APK hash,
  3. the APK exists and its current SHA-256 matches the metadata,
  4. an interaction recording exists for the slug,
  5. a score sheet exists under evidence/results/score-sheets/.

Exit code 0 only when all checks pass. Missing emulator artifacts are reported,
never silently skipped.
"""

from __future__ import annotations

import hashlib
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
BRIEFS = ROOT / "evals" / "briefs" / "manifest.json"
RESULTS = ROOT / "evidence" / "results"
SESSIONS = ROOT / "evals" / "clean-session"
CAPTURE = ROOT / "evals" / "regression" / "capture_screen.py"


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(65536), b""):
            digest.update(chunk)
    return digest.hexdigest()


def source_tree_hash(root: Path) -> str:
    digest = hashlib.sha256()
    excluded = {"build", ".gradle", ".kotlin", "local.properties", "build-log.txt", "__pycache__"}
    files = []
    for path in root.rglob("*"):
        if not path.is_file():
            continue
        rel = path.relative_to(root)
        if any(part in excluded for part in rel.parts):
            continue
        if path.suffix in {".png", ".mp4", ".apk", ".pyc"}:
            continue
        files.append((rel.as_posix(), path))
    for rel, path in sorted(files):
        digest.update(rel.encode("utf-8"))
        digest.update(b"\0")
        digest.update(hashlib.sha256(path.read_bytes()).hexdigest().encode("ascii"))
        digest.update(b"\n")
    return digest.hexdigest()


def main() -> int:
    manifest = json.loads(BRIEFS.read_text(encoding="utf-8"))
    variants = [t["id"] for t in manifest["targets"]]
    errors: list[str] = []
    checked = 0
    for brief in manifest["briefs"]:
        slug = brief["slug"]
        session = SESSIONS / slug
        if not session.is_dir():
            errors.append(f"{slug}: clean-session dir missing")
            continue
        build_log = session / "build-log.txt"
        if not build_log.is_file():
            errors.append(f"{slug}: build-log.txt missing")
        expected_source = source_tree_hash(session)
        apk_records: dict[str, dict] = {}
        for variant in variants:
            meta_path = RESULTS / "screens" / f"{slug}-{variant}.json"
            png_path = RESULTS / "screens" / f"{slug}-{variant}.png"
            if not meta_path.is_file() or not png_path.is_file():
                errors.append(f"{slug}: missing screenshot/meta for {variant}")
                continue
            meta = json.loads(meta_path.read_text(encoding="utf-8"))
            checked += 1
            if meta.get("source_tree_sha256") != expected_source:
                errors.append(f"{slug}/{variant}: source hash mismatch")
            if sha256_file(png_path) != meta.get("screenshot_sha256"):
                errors.append(f"{slug}/{variant}: screenshot hash mismatch")
            apk_rel = meta.get("apk")
            apk = Path(apk_rel)
            if not apk.is_absolute():
                apk = ROOT / apk
            if not apk.is_file():
                errors.append(f"{slug}/{variant}: APK missing at {apk_rel}")
            elif sha256_file(apk) != meta.get("apk_sha256"):
                errors.append(f"{slug}/{variant}: APK hash mismatch")
            apk_records[variant] = meta
        hashes = {m.get("apk_sha256") for m in apk_records.values()}
        if len(hashes) > 1:
            errors.append(f"{slug}: screenshots reference different APKs: {sorted(hashes)}")
        expected_apk_hash = next(iter(apk_records.values()), {}).get("apk_sha256")
        rec_meta_path = RESULTS / "recordings" / f"{slug}-interaction.json"
        rec_mp4 = RESULTS / "recordings" / f"{slug}-interaction.mp4"
        if not rec_meta_path.is_file() or not rec_mp4.is_file():
            errors.append(f"{slug}: interaction recording missing")
        else:
            rec = json.loads(rec_meta_path.read_text(encoding="utf-8"))
            if not rec.get("ok") or rec.get("failed"):
                errors.append(f"{slug}: interaction recording failed: {rec.get('failed')}")
            if rec.get("apk_sha256") != expected_apk_hash:
                errors.append(f"{slug}: recording APK hash mismatch")
            if rec.get("source_tree_sha256") != expected_source:
                errors.append(f"{slug}: recording source hash mismatch")
            if sha256_file(rec_mp4) != rec.get("recording_sha256"):
                errors.append(f"{slug}: recording file hash mismatch")
        rm_meta = RESULTS / "reduced-motion" / f"{slug}-reduced-motion.json"
        if not rm_meta.is_file():
            errors.append(f"{slug}: reduced-motion record missing")
        else:
            rm = json.loads(rm_meta.read_text(encoding="utf-8"))
            if not rm.get("ok") or rm.get("failed") or rm.get("animator_duration_scale") != "0":
                errors.append(f"{slug}: reduced-motion pass failed or wrong scale")
        score = RESULTS / "score-sheets" / f"{slug}.md"
        if not score.is_file():
            errors.append(f"{slug}: score sheet missing")
        elif "Pass" not in score.read_text(encoding="utf-8"):
            errors.append(f"{slug}: score sheet does not record a pass")
    comparisons = RESULTS / "comparisons" / "10-pair-comparisons.md"
    if not comparisons.is_file():
        errors.append("pair comparisons file missing")
    else:
        pair_count = comparisons.read_text(encoding="utf-8").count("## Pair ")
        if pair_count < 10:
            errors.append(f"pair comparisons has only {pair_count} pairs")
    print(f"Checked {checked} screenshot records across {len(manifest['briefs'])} briefs")
    if errors:
        for err in errors:
            print(f"FAIL {err}")
        return 1
    print("Evidence chain: PASS")
    return 0


if __name__ == "__main__":
    sys.exit(main())
