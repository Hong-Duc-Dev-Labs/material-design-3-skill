# Essentials (sameerasw)

- Repo: https://github.com/sameerasw/essentials
- Audited commit: `ddc8040ca8de8179821b9b3eeb3bedf393efabc2` (2026-12-14)
- License: **MIT** (`LICENSE`, Copyright (c) 2025 Sameera Sandakelum); source files carry MIT headers. Attribution required.

## Relationship to the old skill

The existing `md3-design` installations were extracted from this app. Auditing upstream shows the old kit was both **partial** and an **older snapshot**:

- Upstream has 418 files under `ui/` vs 23 Kotlin files in the old kit.
- Upstream `EssentialsFloatingToolbar.kt` is ~739 lines; old kit's copy is 393 lines.
- Upstream theme now includes `materialkolor` seed schemes, monochrome surface transform, pitch-black toggle, and blur gating tied to device/power-save prefs; old kit's `Theme.kt` is simplified.
- Upstream `Shapes.kt` overrides small 12 / medium 16 / large 20; old kit added extraSmall 4 / extraLarge 28.
- Old skill stripped upstream MIT copyright headers and shipped no LICENSE/NOTICE — a compliance gap not to repeat.

## Useful patterns (as ideas, with attribution)

- Grouped settings-style containers with rounded outer cards and tight inner gaps; distinct section titles in primary color.
- `PullTitleHeader` with expanding header, haptics at detent, variable font axes responding to scroll.
- Floating pill toolbar with shared-bounds transition between destinations and a back-mode title state.
- Haptic gating through `LocalHapticFeedback` + user preference, with optional stronger vibration mode.
- Adaptive list-detail navigation: `ui/navigation/TwoPaneScene.kt` uses `currentWindowAdaptiveInfoV2`, hinge posture, 600dp minimum two-pane width, 360dp minimum list width, 280dp minimum detail width.

## Where it misleads

- It encodes **one product's visual identity** (pitch-black surfaces, Google Sans Flex, 24dp grouped cards everywhere, pill pager shell, haptics on every control). Using it as the default for every task produces the exact repetition the skill is meant to fix.
- The visual system is not M3 default: M3 recommends surface roles/tonal elevation and component-default shapes; pitch-black and global font swaps are product choices.
- Some old-kit strings are hardcoded Vietnamese while the skill is English; accessibility labels must be localized and meaningful.
- Some controls (e.g. 36dp slider steppers) fall below 48dp minimum touch targets without expanded bounds.

## Takeaway for the skill

Mine it for **optional** components and interaction patterns (grouped settings, adaptive list-detail, haptic preference), but choose components from the task and official M3. Always include MIT attribution if reusing code.

## Optional installer and old-kit migration

Three rewritten, state-hoisted helpers (`GroupedSettings.kt`, `AdaptiveListDetail.kt`, `FloatingPillToolbar.kt`) live under `assets/essentials/` with MIT attribution in `NOTICE.md` and a manifest of verified hashes. Install them only on an explicit Essentials-style request:

```bash
python scripts/install_essentials.py --module app --package com.acme.demo --dry-run
```

The old `assets/kotlin/` kit and `install_essentials_ui.py` are retired. Keep the host app's theme/navigation, delete old-kit files only when unreferenced, and install at most the matching group. See [assets/essentials/README.md](../../assets/essentials/README.md) for safety rules and migration steps.
