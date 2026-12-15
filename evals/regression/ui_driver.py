#!/usr/bin/env python3
"""Drive and record a primary-action flow on a clean-session APK using the
accessibility tree (uiautomator) for element lookup and state assertions.

Scenario JSON:
{
  "duration": 14,
  "steps": [
    {"assert": {"text": "Midnight Drive"}},
    {"tap": {"desc": "Play"}},
    {"assert": {"textContains": "Playing"}},
    {"sleep": 1.0},
    {"swipe": [600, 1900, 1200, 1900, 400]},
    {"tap": {"text": "Queue"}},
    {"assert": {"text": "Paper Moon"}},
    {"tap": {"textContains": "Paper Moon"}},
    {"assert": {"text": "Paper Moon"}}
  ]
}

Each step runs while screenrecord captures the device. Assertions are evaluated
against the live UI hierarchy and saved to the metadata JSON as text evidence.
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
import xml.etree.ElementTree as ET
from datetime import datetime, timezone
from pathlib import Path

ATTRS = ("text", "content-desc", "resource-id", "class", "bounds", "checked", "selected", "enabled")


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
        raise RuntimeError(f"adb {' '.join(args)} failed: {proc.stderr.decode('utf-8','replace')[:300]}")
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


def dump_xml(adb: str, serial: str, retries: int = 4) -> str:
    for attempt in range(retries):
        proc = run(adb, serial, "shell", "uiautomator", "dump", "/sdcard/md3_ui.xml", check=False, timeout=25)
        if proc.returncode == 0:
            xml = shell(adb, serial, "cat /sdcard/md3_ui.xml")
            if xml.strip().startswith("<?xml"):
                return xml
        time.sleep(1.0)
    raise RuntimeError("uiautomator dump failed")


def parse_bounds(bounds: str) -> tuple[int, int, int, int]:
    match = re.match(r"\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]", bounds or "")
    if not match:
        return (0, 0, 0, 0)
    return tuple(int(x) for x in match.groups())  # type: ignore[return-value]


def nodes(xml: str) -> list[dict]:
    root = ET.fromstring(xml)
    result = []
    for elem in root.iter("node"):
        result.append({attr: elem.attrib.get(attr, "") for attr in ATTRS})
    return result


def find_node(xml: str, selector: dict) -> dict | None:
    all_nodes = nodes(xml)
    for node in all_nodes:
        if "text" in selector and node["text"] != selector["text"]:
            continue
        if "textContains" in selector and selector["textContains"] not in node["text"]:
            continue
        if "desc" in selector and node["content-desc"] != selector["desc"]:
            continue
        if "descContains" in selector and selector["descContains"] not in node["content-desc"]:
            continue
        if "resourceId" in selector and selector["resourceId"] not in node["resource-id"]:
            continue
        return node
    return None


def has_text(xml: str, selector: dict) -> bool:
    return find_node(xml, selector) is not None


def wait_for(adb: str, serial: str, selector: dict, timeout: float = 12.0) -> tuple[bool, str]:
    deadline = time.time() + timeout
    last = ""
    while time.time() < deadline:
        try:
            last = dump_xml(adb, serial)
            if has_text(last, selector):
                return True, last
        except RuntimeError:
            pass
        time.sleep(1.0)
    return False, last


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--serial", default="emulator-5554")
    parser.add_argument("--apk", required=True)
    parser.add_argument("--package", required=True)
    parser.add_argument("--activity", required=True)
    parser.add_argument("--slug", required=True)
    parser.add_argument("--source-dir", required=True)
    parser.add_argument("--scenario", required=True)
    parser.add_argument("--out-dir", default="evidence/results")
    parser.add_argument("--settle", type=float, default=6.0)
    parser.add_argument("--animator-scale", default="1", help="1 normal, 0 reduced motion")
    parser.add_argument("--skip-recording", action="store_true", help="run assertions without screenrecord (e.g. reduced-motion pass)")
    parser.add_argument("--result-subdir", default="recordings")
    args = parser.parse_args(argv)

    adb = find_adb()
    apk = Path(args.apk).resolve()
    source_dir = Path(args.source_dir).resolve()
    scenario = json.loads(Path(args.scenario).read_text(encoding="utf-8"))
    out_dir = Path(args.out_dir).resolve() / args.result_subdir
    out_dir.mkdir(parents=True, exist_ok=True)
    suffix = "reduced-motion" if args.skip_recording else "interaction"
    mp4 = out_dir / f"{args.slug}-{suffix}.mp4"
    meta_path = out_dir / f"{args.slug}-{suffix}.json"
    xml_path = out_dir / f"{args.slug}-{suffix}-final.xml"

    shell(adb, args.serial, "cmd uimode night no")
    shell(adb, args.serial, "settings put system font_scale 1.0")
    shell(adb, args.serial, f"settings put global animator_duration_scale {args.animator_scale}")
    install = run(adb, args.serial, "install", "-r", str(apk), check=False, timeout=180)
    if install.returncode != 0:
        raise SystemExit("install failed")
    shell(adb, args.serial, f"am force-stop {args.package}")
    shell(adb, args.serial, "input keyevent KEYCODE_WAKEUP")
    shell(adb, args.serial, "wm dismiss-keyguard")
    run(adb, args.serial, "shell", "am", "start", "-S", "-W", "-n", f"{args.package}/{args.activity}", check=False)
    time.sleep(args.settle)

    # Wait until the app shows real content (not the splash window).
    deadline = time.time() + 75
    ready = False
    last_xml = ""
    while time.time() < deadline:
        focus = run(adb, args.serial, "shell", "dumpsys", "window", check=False).stdout.decode("utf-8", "replace")
        focus_line = next((ln for ln in focus.splitlines() if "mCurrentFocus=" in ln), "")
        if args.package in focus_line and "Splash" not in focus_line:
            try:
                last_xml = dump_xml(adb, args.serial)
                texts = [m for m in re.findall(r'(?:text|content-desc)="([^"]+)"', last_xml) if m.strip()]
                if len(last_xml) > 800 and texts:
                    ready = True
                    break
            except RuntimeError:
                pass
        time.sleep(1.5)
    if not ready:
        raise SystemExit("app UI did not become ready")

    duration = int(scenario.get("duration", 14))
    recorder = None
    if not args.skip_recording:
        shell(adb, args.serial, "rm -f /sdcard/md3_rec.mp4")
        recorder = subprocess.Popen(
            [adb, "-s", args.serial, "shell", "screenrecord", "--time-limit", str(duration), "--bit-rate", "2000000", "/sdcard/md3_rec.mp4"],
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
        )
        time.sleep(1.2)
    results = []
    failed = []
    for step in scenario.get("steps", []):
        if "sleep" in step:
            time.sleep(float(step["sleep"]))
            results.append({"step": step, "ok": True})
            continue
        if "tap" in step:
            selector = step["tap"]
            ok, xml = wait_for(adb, args.serial, selector)
            if not ok:
                failed.append(f"tap target not found: {selector}")
                results.append({"step": step, "ok": False})
                continue
            node = find_node(xml, selector)
            left, top, right, bottom = parse_bounds(node["bounds"])
            x, y = (left + right) // 2, (top + bottom) // 2
            shell(adb, args.serial, f"input tap {x} {y}")
            results.append({"step": step, "ok": True, "tapped": [x, y]})
            time.sleep(0.8)
            continue
        if "assert" in step:
            selector = step["assert"]
            ok, xml = wait_for(adb, args.serial, selector, timeout=10.0)
            node = find_node(xml, selector) if ok else None
            results.append({"step": step, "ok": ok, "node": node})
            if not ok:
                failed.append(f"assertion failed: {selector}")
            continue
        if "assertGone" in step:
            selector = step["assertGone"]
            time.sleep(0.6)
            xml = dump_xml(adb, args.serial)
            ok = not has_text(xml, selector)
            results.append({"step": step, "ok": ok})
            if not ok:
                failed.append(f"expected absent: {selector}")
            continue
        if "swipe" in step:
            x1, y1, x2, y2, ms = step["swipe"]
            shell(adb, args.serial, f"input swipe {int(x1)} {int(y1)} {int(x2)} {int(y2)} {int(ms)}")
            results.append({"step": step, "ok": True})
            continue
        if "key" in step:
            shell(adb, args.serial, f"input keyevent {step['key']}")
            results.append({"step": step, "ok": True})
            continue
        if "tapXY" in step:
            x, y = step["tapXY"]
            shell(adb, args.serial, f"input tap {int(x)} {int(y)}")
            time.sleep(0.8)
            results.append({"step": step, "ok": True, "tapped": [int(x), int(y)]})
            continue
        results.append({"step": step, "ok": False})
        failed.append(f"unknown step: {step}")

    if recorder is not None:
        try:
            recorder.wait(timeout=duration + 30)
        except subprocess.TimeoutExpired:
            recorder.kill()
        time.sleep(1.2)
        proc = run(adb, args.serial, "exec-out", "cat", "/sdcard/md3_rec.mp4", check=False)
        mp4.write_bytes(proc.stdout)
    try:
        final_xml = dump_xml(adb, args.serial)
        xml_path.write_text(final_xml, encoding="utf-8")
    except RuntimeError:
        final_xml = ""

    meta = {
        "recorded_at": datetime.now(timezone.utc).isoformat(),
        "slug": args.slug,
        "scenario": str(Path(args.scenario).resolve()).replace("\\", "/"),
        "apk": str(apk).replace("\\", "/"),
        "apk_sha256": sha256_file(apk),
        "source_dir": str(source_dir).replace("\\", "/"),
        "source_tree_sha256": source_tree_hash(source_dir),
        "package": args.package,
        "recording": mp4.name if recorder is not None else "",
        "recording_sha256": sha256_file(mp4) if recorder is not None and mp4.is_file() else "",
        "duration_seconds": duration,
        "animator_duration_scale": args.animator_scale,
        "results": results,
        "failed": failed,
        "ok": not failed and (recorder is None or (mp4.is_file() and mp4.stat().st_size > 0)),
        "device": {
            "serial": args.serial,
            "model": shell(adb, args.serial, "getprop ro.product.model"),
            "sdk": shell(adb, args.serial, "getprop ro.build.version.sdk"),
            "wm_size": shell(adb, args.serial, "wm size"),
            "font_scale": shell(adb, args.serial, "settings get system font_scale"),
            "animator_duration_scale": shell(adb, args.serial, "settings get global animator_duration_scale"),
        },
    }
    meta_path.write_text(json.dumps(meta, indent=2), encoding="utf-8")
    print(f"recording={'ok' if meta['ok'] else 'FAILED'} steps={len(results)} failed={failed}")
    return 0 if meta["ok"] else 1


if __name__ == "__main__":
    sys.exit(main())
