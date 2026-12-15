#!/usr/bin/env python3
"""Verify WCAG 2.1 contrast ratios recorded in DESIGN.md for the Glow preview."""

from __future__ import annotations

import sys

PAIRS = {
    "light title onSurface/surface": ("1B1B21", "FBF8FF"),
    "light artist onSurfaceVariant/surface": ("46464F", "FBF8FF"),
    "light primary/onPrimary": ("4B3BD6", "FFFFFF"),
    "light secondaryContainer/onSecondaryContainer": ("FFDBD1", "3D0700"),
    "light tertiaryContainer/onTertiaryContainer": ("9EF2E3", "00201C"),
    "light dock onSurfaceVariant/surfaceContainerHigh": ("46464F", "E9E7F1"),
    "dark title onSurface/surface": ("E4E1E9", "131318"),
    "dark artist onSurfaceVariant/surface": ("C7C5D0", "131318"),
    "dark primary/onPrimary": ("C2BFFF", "211B7A"),
    "dark secondaryContainer/onSecondaryContainer": ("8E2A0E", "FFDBD1"),
    "dark tertiaryContainer/onTertiaryContainer": ("005047", "9EF2E3"),
    "dark dock onSurfaceVariant/surfaceContainerHigh": ("C7C5D0", "2A2930"),
}
ARTWORK_BOTTOMS = {"MD": "FF6B4A", "PM": "E9A178", "GC": "38C6C9", "SS": "E56B9F"}
SCRIM_ALPHA = 0.34
BADGE_ALPHA = 0.60
MIN_TEXT = 4.5


def luminance(hex_color: str) -> float:
    value = hex_color.lstrip("#").removeprefix("0x")
    channels = [int(value[i:i + 2], 16) / 255 for i in (0, 2, 4)]
    linear = [c / 12.92 if c <= 0.03928 else ((c + 0.055) / 1.055) ** 2.4 for c in channels]
    return 0.2126 * linear[0] + 0.7152 * linear[1] + 0.0722 * linear[2]


def ratio(foreground: str, background: str) -> float:
    a, b = luminance(foreground), luminance(background)
    hi, lo = max(a, b), min(a, b)
    return (hi + 0.05) / (lo + 0.05)


def overlay(fg: str, bg: str, alpha: float) -> str:
    """Composite fg over bg with fg opacity alpha."""
    fg_value, bg_value = fg.lstrip("#"), bg.lstrip("#")
    return "".join(
        f"{round(int(fg_value[i:i + 2], 16) * alpha + int(bg_value[i:i + 2], 16) * (1 - alpha)):02X}"
        for i in (0, 2, 4)
    )


def main() -> int:
    failed = False
    for label, (fg, bg) in PAIRS.items():
        value = ratio(fg, bg)
        status = "OK" if value >= MIN_TEXT else "FAIL"
        failed |= value < MIN_TEXT
        print(f"{status} {label}: {value:.2f}:1")
    for initials, bottom in ARTWORK_BOTTOMS.items():
        value = ratio("FFFFFF", overlay("000000", bottom, SCRIM_ALPHA))
        status = "OK" if value >= MIN_TEXT else "FAIL"
        failed |= value < MIN_TEXT
        print(f"{status} artwork {initials} scrim-only white vs bottom+{int(SCRIM_ALPHA * 100)}% black: {value:.2f}:1")
        badged = ratio("FFFFFF", overlay("000000", overlay("000000", bottom, SCRIM_ALPHA), BADGE_ALPHA))
        status = "OK" if badged >= MIN_TEXT else "FAIL"
        failed |= badged < MIN_TEXT
        print(f"{status} artwork {initials} monogram badge white: {badged:.2f}:1")
    worst = ratio("FFFFFF", overlay("000000", "FFFFFF", BADGE_ALPHA))
    status = "OK" if worst >= MIN_TEXT else "FAIL"
    failed |= worst < MIN_TEXT
    print(f"{status} artwork monogram badge worst-case (over white): {worst:.2f}:1")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
