#!/usr/bin/env python3
"""Capture an evidence screenshot + metadata for a clean-session APK.

Usage (from the workspace root):
  python evals/regression/capture_screen.py \
      --serial emulator-5554 \
      --apk evals/clean-session/music-player/app/build/outputs/apk/debug/app-debug.apk \
      --package com.md3eval.pulse --activity com.md3eval.pulse.MainActivity \
      --slug music-player --variant compact-light \
      --source-dir evals/clean-session/music-player \
      --out-dir evidence/results

Variants:
  compact-light             light theme, font_scale 1.0
  compact-dark-large-font   dark theme, font_scale 2.0
  wide-light                light theme, font_scale 1.0 (run on wp_pixel_tablet)

The script writes <out-dir>/screens/<slug>-<variant>.png and
<out-dir>/screens/<slug>-<variant>.json with device, display, theme, font scale,
APK SHA-256, and source-tree SHA-256 so the evidence chain can be verified.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
import time
from datetime import datetime, timezone
from pathlib import Path

VARIANTS = {
    "compact-light": {"night": "no", "font_scale": "1.0"},
    "compact-dark-large-font": {"night": "yes", "font_scale": "2.0"},
    "wide-light": {"night": "no", "font_scale": "1.0"},
}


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
    raise SystemExit("adb not found; set ANDROID_HOME or put adb on PATH")


def run(adb: str, serial: str, *args: str, check: bool = True, timeout: int = 60) -> subprocess.CompletedProcess:
    proc = subprocess.run(
        [adb, "-s", serial, *args],
        capture_output=True,
        timeout=timeout,
    )
    if check and proc.returncode != 0:
        raise SystemExit(
            f"adb {' '.join(args)} failed ({proc.returncode}): "
            f"{proc.stderr.decode('utf-8', 'replace')[:500]}"
        )
    return proc


def shell(adb: str, serial: str, cmd: str, check: bool = True) -> str:
    return run(adb, serial, "shell", cmd, check=check).stdout.decode("utf-8", "replace").strip()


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


def wait_for_ui(adb: str, serial: str, package: str, timeout: int = 75) -> bool:
    """Poll until the app activity (not the splash window) shows real content text."""
    deadline = time.time() + timeout
    while time.time() < deadline:
        focus = run(adb, serial, "shell", "dumpsys", "window", check=False, timeout=20).stdout.decode("utf-8", "replace")
        focus_line = next((ln for ln in focus.splitlines() if "mCurrentFocus=" in ln), "")
        activity_focused = package in focus_line and "Splash" not in focus_line and "/" in focus_line
        if activity_focused:
            proc = run(adb, serial, "shell", "uiautomator", "dump", "/sdcard/md3_ui.xml", check=False, timeout=20)
            if proc.returncode == 0:
                xml = shell(adb, serial, "cat /sdcard/md3_ui.xml", check=False)
                has_text = ('text="' in xml and 'text=""' != xml.strip()) or 'content-desc="' in xml
                # Exclude the splash/loading frame: require visible text or descriptions.
                texts = [m for m in re.findall(r'(?:text|content-desc)="([^"]+)"', xml) if m.strip()]
                if len(xml) > 800 and has_text and texts:
                    return True
        time.sleep(2.0)
    return False


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--serial", default="emulator-5554")
    parser.add_argument("--apk", required=True)
    parser.add_argument("--package", required=True)
    parser.add_argument("--activity", required=True)
    parser.add_argument("--slug", required=True)
    parser.add_argument("--variant", required=True, choices=sorted(VARIANTS))
    parser.add_argument("--source-dir", required=True)
    parser.add_argument("--out-dir", default="evidence/results")
    parser.add_argument("--settle", type=float, default=7.0)
    args = parser.parse_args(argv)

    adb = find_adb()
    apk = Path(args.apk).resolve()
    source_dir = Path(args.source_dir).resolve()
    if not apk.is_file():
        raise SystemExit(f"APK not found: {apk}")
    out_dir = Path(args.out_dir).resolve() / "screens"
    out_dir.mkdir(parents=True, exist_ok=True)

    cfg = VARIANTS[args.variant]
    shell(adb, args.serial, f"cmd uimode night {cfg['night']}")
    shell(adb, args.serial, f"settings put system font_scale {cfg['font_scale']}")
    install = run(adb, args.serial, "install", "-r", str(apk), check=False, timeout=180)
    if install.returncode != 0:
        raise SystemExit(f"install failed: {install.stdout.decode('utf-8','replace')} {install.stderr.decode('utf-8','replace')}")
    shell(adb, args.serial, f"am force-stop {args.package}")
    shell(adb, args.serial, f"input keyevent KEYCODE_WAKEUP", check=False)
    shell(adb, args.serial, "wm dismiss-keyguard", check=False)
    start = run(
        adb, args.serial, "shell", "am", "start", "-S", "-W", "-n", f"{args.package}/{args.activity}",
        check=False, timeout=90,
    )
    time.sleep(args.settle)
    ui_ok = wait_for_ui(adb, args.serial, args.package)
    if not ui_ok:
        time.sleep(4.0)

    png = out_dir / f"{args.slug}-{args.variant}.png"
    screenshot = run(adb, args.serial, "exec-out", "screencap", "-p", timeout=60)
    png.write_bytes(screenshot.stdout)

    meta = {
        "captured_at": datetime.now(timezone.utc).isoformat(),
        "slug": args.slug,
        "variant": args.variant,
        "apk": str(apk).replace("\\", "/"),
        "apk_sha256": sha256_file(apk),
        "source_dir": str(source_dir).replace("\\", "/"),
        "source_tree_sha256": source_tree_hash(source_dir),
        "package": args.package,
        "activity": args.activity,
        "screenshot": png.name,
        "screenshot_sha256": sha256_file(png),
        "ui_hierarchy_dumped": ui_ok,
        "start_output": (start.stdout or b"").decode("utf-8", "replace")[-400:],
        "device": {
            "serial": args.serial,
            "model": shell(adb, args.serial, "getprop ro.product.model"),
            "sdk": shell(adb, args.serial, "getprop ro.build.version.sdk"),
            "wm_size": shell(adb, args.serial, "wm size"),
            "wm_density": shell(adb, args.serial, "wm density"),
            "night_mode": cfg["night"],
            "font_scale": shell(adb, args.serial, "settings get system font_scale"),
            "animator_duration_scale": shell(adb, args.serial, "settings get global animator_duration_scale"),
        },
    }
    meta_path = out_dir / f"{args.slug}-{args.variant}.json"
    meta_path.write_text(json.dumps(meta, indent=2), encoding="utf-8")
    print(f"captured {png} ({meta['device']['wm_size']}, night={cfg['night']}, font={cfg['font_scale']}) ui_ok={ui_ok}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
