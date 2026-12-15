#!/usr/bin/env python3
"""Verify WCAG 2.1 contrast ratios recorded in DESIGN.md for the Glow preview."""

from __future__ import annotations

import sys

PAIRS = {
    "light title onSurface/surface": ("1A1430", "FBF4E8"),
    "light artist onSurfaceVariant/surface": ("54495E", "FBF4E8"),
    "light onPrimary/primary": ("FFFFFF", "3A22B8"),
    "light onSecondaryContainer/secondaryContainer": ("3C0A00", "FFD8C9"),
    "light onTertiaryContainer/tertiaryContainer": ("1A2100", "DDF36A"),
    "light dock labels inverseOnSurface/inverseSurface": ("F7EFE6", "241B3D"),
    "light play onAccent/accent": ("1A2100", "DDF36A"),
    "dark title onSurface/surface": ("ECE1EA", "151120"),
    "dark artist onSurfaceVariant/surface": ("D0C4D4", "151120"),
    "dark onPrimary/primary": ("2D1481", "C8BCFF"),
    "dark onSecondaryContainer/secondaryContainer": ("FFDBCF", "8C351B"),
    "dark onTertiaryContainer/tertiaryContainer": ("E3FBB0", "4C5C00"),
    "dark dock labels inverseOnSurface/inverseSurface": ("2B2237", "F2E9F4"),
    "dark play onAccent/accent": ("2B3400", "C6E66F"),
}
ARTWORK_TOPS = {"MD": "0B1026", "PM": "3B1F2B", "GC": "04222B", "SS": "2A0B2E"}
ARTWORK_BOTTOMS = {"MD": "FF6B4A", "PM": "E9A178", "GC": "38C6C9", "SS": "E56B9F"}
TOP_SCRIM_ALPHA = 0.18
BOTTOM_SCRIM_ALPHA = 0.66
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
    for initials, top in ARTWORK_TOPS.items():
        value = ratio("FFFFFF", overlay("000000", top, TOP_SCRIM_ALPHA))
        status = "OK" if value >= MIN_TEXT else "FAIL"
        failed |= value < MIN_TEXT
        print(f"{status} artwork {initials} artist label white vs top+{int(TOP_SCRIM_ALPHA * 100)}% black: {value:.2f}:1")
    for initials, bottom in ARTWORK_BOTTOMS.items():
        value = ratio("FFFFFF", overlay("000000", bottom, BOTTOM_SCRIM_ALPHA))
        status = "OK" if value >= MIN_TEXT else "FAIL"
        failed |= value < MIN_TEXT
        print(f"{status} artwork {initials} album title white vs bottom+{int(BOTTOM_SCRIM_ALPHA * 100)}% black: {value:.2f}:1")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
