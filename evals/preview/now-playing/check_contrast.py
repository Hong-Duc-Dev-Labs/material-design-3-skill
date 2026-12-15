#!/usr/bin/env python3
"""Check foreground/background pairs in the Glow preview's eight M3 schemes."""

from __future__ import annotations

import re
import sys
from pathlib import Path

THEME = Path(__file__).parent / "app/src/main/kotlin/com/md3eval/glow/GlowTheme.kt"
TEXT_PAIRS = (
    ("onSurface", "surface"),
    ("onSurfaceVariant", "surface"),
    ("primary", "surface"),
    ("onPrimary", "primary"),
    ("onSurface", "surfaceContainerLow"),
    ("onSurfaceVariant", "surfaceContainerLow"),
    ("onSurface", "surfaceContainer"),
    ("onSurfaceVariant", "surfaceContainer"),
    ("onSurface", "surfaceContainerHigh"),
    ("onSurfaceVariant", "surfaceContainerHigh"),
    ("onPrimaryContainer", "primaryContainer"),
    ("onSecondaryContainer", "secondaryContainer"),
)
ICON_PAIRS = (
    ("onTertiaryContainer", "tertiaryContainer"),
    ("primary", "secondaryContainer"),
    ("primary", "surfaceContainerLow"),
)


def luminance(hex_color: str) -> float:
    value = hex_color.lstrip("#").removeprefix("0x")
    channels = [int(value[i:i + 2], 16) / 255 for i in (0, 2, 4)]
    linear = [c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4 for c in channels]
    return 0.2126 * linear[0] + 0.7152 * linear[1] + 0.0722 * linear[2]


def ratio(foreground: str, background: str) -> float:
    a, b = luminance(foreground), luminance(background)
    hi, lo = max(a, b), min(a, b)
    return (hi + 0.05) / (lo + 0.05)


def main() -> int:
    source = THEME.read_text(encoding="utf-8")
    schemes = re.findall(r"(dark|light)ColorScheme\((.*?)\n    \)", source, re.S)
    if [mode for mode, _ in schemes] != ["dark", "light"] * 4:
        sys.exit("Expected a dark and light color scheme for each of the four tracks.")

    failed = False
    for index, (mode, body) in enumerate(schemes):
        colors = dict(re.findall(r"(\w+)\s*=\s*Color\(0xFF([A-Fa-f0-9]{6})\)", body))
        for kind, pairs, minimum in (("text", TEXT_PAIRS, 4.5), ("icons", ICON_PAIRS, 3.0)):
            values = [(ratio(colors[fg], colors[bg]), fg, bg) for fg, bg in pairs]
            value, fg, bg = min(values)
            status = "OK" if value >= minimum else "FAIL"
            failed |= value < minimum
            print(f"{status} track {index // 2 + 1} {mode} {kind} minimum {value:.2f}:1 ({fg}/{bg})")
    return int(failed)


if __name__ == "__main__":
    sys.exit(main())
