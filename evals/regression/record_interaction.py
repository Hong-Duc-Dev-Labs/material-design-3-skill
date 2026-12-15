#!/usr/bin/env python3
"""Record a device interaction (screenrecord) for a clean-session APK.

Usage:
  python evals/regression/record_interaction.py \
      --serial emulator-5554 \
      --apk <apk> --package com.md3eval.pulse --activity com.md3eval.pulse.MainActivity \
      --slug music-player --source-dir evals/clean-session/music-player \
      --actions actions/music-player.json --out-dir evidence/results

actions JSON: {"duration": 10, "steps": [
  {"sleep": 1.5}, {"tap": [700, 2450]}, {"swipe": [200, 1800, 1200, 1800, 300]}, ...
]}
Coordinates are physical pixels from `adb exec-out screencap -p` at the current display size.
For each recording, the script writes <out>/recordings/<slug>-interaction.mp4 and a
matching .json with APK/source hashes, device settings, and the executed steps.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import subprocess
import sys
import time
from datetime import datetime, timezone
from pathlib import Path


def find_adb() -> str:
    env = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    candidates = []
    if env:
        exe = "adb.exe" if os.name == "nt" else "adb"
        candidates.append(str(Path(env) / "platform-tools" / exe))
    candidates.append("adb")
    for candidate in candidates:
        try:
            subprocess.run([candidate, "version"], capture_output=True, check=True)
            return candidate
        except (OSError, subprocess.CalledProcessError):
            continue
    raise SystemExit("adb not found")


def run(adb: str, serial: str, *args: str, check: bool = True, timeout: int = 120) -> subprocess.CompletedProcess:
    proc = subprocess.run([adb, "-s", serial, *args], capture_output=True, timeout=timeout)
    if check and proc.returncode != 0:
        raise SystemExit(f"adb {' '.join(args)} failed: {proc.stderr.decode('utf-8','replace')[:300]}")
    return proc


def shell(adb: str, serial: str, cmd: str) -> str:
    return run(adb, serial, "shell", cmd).stdout.decode("utf-8", "replace").strip()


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
        digest.update(rel.encode("utf-8") + b"\0")
        digest.update(hashlib.sha256(path.read_bytes()).hexdigest().encode("ascii") + b"\n")
    return digest.hexdigest()


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--serial", default="emulator-5554")
    parser.add_argument("--apk", required=True)
    parser.add_argument("--package", required=True)
    parser.add_argument("--activity", required=True)
    parser.add_argument("--slug", required=True)
    parser.add_argument("--source-dir", required=True)
    parser.add_argument("--actions", required=True)
    parser.add_argument("--out-dir", default="evidence/results")
    args = parser.parse_args(argv)

    adb = find_adb()
    apk = Path(args.apk).resolve()
    source_dir = Path(args.source_dir).resolve()
    plan = json.loads(Path(args.actions).read_text(encoding="utf-8"))
    out_dir = Path(args.out_dir).resolve() / "recordings"
    out_dir.mkdir(parents=True, exist_ok=True)
    mp4 = out_dir / f"{args.slug}-interaction.mp4"
    meta_path = out_dir / f"{args.slug}-interaction.json"

    duration = int(plan.get("duration", 10))
    shell(adb, args.serial, "settings put system font_scale 1.0")
    shell(adb, args.serial, "cmd uimode night no")
    run(adb, args.serial, "install", "-r", str(apk), check=False, timeout=180)
    shell(adb, args.serial, f"am force-stop {args.package}")
    shell(adb, args.serial, "input keyevent KEYCODE_WAKEUP")
    shell(adb, args.serial, "wm dismiss-keyguard")
    run(adb, args.serial, "shell", "am", "start", "-S", "-W", "-n", f"{args.package}/{args.activity}", check=False)
    time.sleep(6.0)

    shell(adb, args.serial, f"rm -f /sdcard/md3_rec.mp4")
    recorder = subprocess.Popen(
        [adb, "-s", args.serial, "shell", "screenrecord", "--time-limit", str(duration), "--bit-rate", "2000000", "/sdcard/md3_rec.mp4"],
        stdout=subprocess.DEVNULL,
        stderr=subprocess.DEVNULL,
    )
    time.sleep(1.2)
    executed = []
    for step in plan.get("steps", []):
        if "sleep" in step:
            time.sleep(float(step["sleep"]))
            executed.append({"sleep": step["sleep"]})
        elif "tap" in step:
            x, y = step["tap"]
            shell(adb, args.serial, f"input tap {int(x)} {int(y)}")
            executed.append({"tap": [int(x), int(y)]})
        elif "swipe" in step:
            x1, y1, x2, y2, ms = step["swipe"]
            shell(adb, args.serial, f"input swipe {int(x1)} {int(y1)} {int(x2)} {int(y2)} {int(ms)}")
            executed.append({"swipe": [int(x1), int(y1), int(x2), int(y2), int(ms)]})
        elif "key" in step:
            shell(adb, args.serial, f"input keyevent {step['key']}")
            executed.append({"key": step["key"]})
    try:
        recorder.wait(timeout=duration + 25)
    except subprocess.TimeoutExpired:
        recorder.kill()
    time.sleep(1.0)
    proc = run(adb, args.serial, "exec-out", "cat", "/sdcard/md3_rec.mp4", check=False)
    mp4.write_bytes(proc.stdout)
    if mp4.stat().st_size == 0:
        raise SystemExit("recording file is empty")

    meta = {
        "recorded_at": datetime.now(timezone.utc).isoformat(),
        "slug": args.slug,
        "apk": str(apk).replace("\\", "/"),
        "apk_sha256": sha256_file(apk),
        "source_dir": str(source_dir).replace("\\", "/"),
        "source_tree_sha256": source_tree_hash(source_dir),
        "package": args.package,
        "recording": mp4.name,
        "recording_sha256": sha256_file(mp4),
        "duration_seconds": duration,
        "steps": executed,
        "device": {
            "serial": args.serial,
            "model": shell(adb, args.serial, "getprop ro.product.model"),
            "sdk": shell(adb, args.serial, "getprop ro.build.version.sdk"),
            "wm_size": shell(adb, args.serial, "wm size"),
            "font_scale": shell(adb, args.serial, "settings get system font_scale"),
            "night_mode": "no",
            "animator_duration_scale": shell(adb, args.serial, "settings get global animator_duration_scale"),
        },
    }
    meta_path.write_text(json.dumps(meta, indent=2), encoding="utf-8")
    print(f"recorded {mp4} ({mp4.stat().st_size} bytes)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
