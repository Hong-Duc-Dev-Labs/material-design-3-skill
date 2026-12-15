# Baseline Inventory — Existing `md3-design` Skill Installations

Date: 2026-12-15
Workspace: `D:\Material Design 3 Skill`
Full manifest: `evidence/baseline/skill-manifest.json`
Baseline test output: `evidence/baseline/baseline-unittest.txt`

## 1. Locations and identity

| Install | Path | Real path | Symlink/junction | Files | Bytes | Tree SHA256 |
|---|---|---|---|---|---|---|
| Gemini | `C:\Users\hongducdev\.gemini\skills\md3-design` | same | No | 30 | 4,128,125 | `74788de980f7a1892ae3ea94c6b9e541d1d3d753d240f38e400852e50074fba5` |
| Agents | `C:\Users\hongducdev\.agents\skills\md3-design` | same | No | 30 | 4,128,125 | `74788de980f7a1892ae3ea94c6b9e541d1d3d753d240f38e400852e50074fba5` |

- Both locations are real directories (not symlinks/junctions), with distinct file IDs (`nlink=1`), but byte-identical contents.
- Tree hash is computed over sorted `path:sha256` lines; `trees_identical = true`.
- File count: 30 total, including **23 Kotlin files** (matches the phase-1 expectation).
- Neither installation was modified.

## 2. Contents

```text
SKILL.md
assets/kotlin/ui/app/AppShell.kt
assets/kotlin/ui/components/DeviceHeroCard.kt
assets/kotlin/ui/components/EssentialsFloatingToolbar.kt
assets/kotlin/ui/components/FavoriteCarousel.kt
assets/kotlin/ui/components/PullTitleHeader.kt
assets/kotlin/ui/components/menus/SegmentedMenu.kt
assets/kotlin/ui/core/cards/{FeatureCard,FeatureTagIcon,HeroBannerCard,IconToggleItem,SettingsItem}.kt
assets/kotlin/ui/core/containers/RoundedCardContainer.kt
assets/kotlin/ui/core/pickers/{ColorPickerRow,SegmentedPicker}.kt
assets/kotlin/ui/core/sliders/ExpressiveSlider.kt
assets/kotlin/ui/screens/SampleScreen.kt
assets/kotlin/ui/state/MenuStateManager.kt
assets/kotlin/ui/theme/{Color,Shape,Theme,Type}.kt
assets/kotlin/utils/{ColorUtil,HapticUtil}.kt
assets/res/font/google_sans_flex.ttf
references/{design-contract,integration-checklist,kit-contents}.md
scripts/install_essentials_ui.py
scripts/tests/test_install_essentials_ui.py
```

Key findings:
- `SKILL.md` is an essentials-parity skill: it tells the agent to install a fixed kit, start every screen from `ui/screens/SampleScreen.kt` inside `EssentialsAppShell`, and copy numbers from `sameerasw/essentials`.
- `SampleScreen.kt` hardcodes `PullTitleHeader` + `RoundedCardContainer` + `FeatureCard` + `SettingsItem` + 150dp bottom padding. `AppShell.kt` hardcodes `HorizontalPager` + `EssentialsFloatingToolbar`. This is the structural cause of template repetition noted in the plan.
- Dependency guidance (`references/integration-checklist.md`) says `material3 1.4.0-alpha08 or newer`; as of 2026-12-15, `1.5.0` is stable and Expressive APIs graduated (see `m3-components-inventory.md`).
- Kotlin strings include hardcoded Vietnamese content descriptions (e.g. `"Trợ giúp"`, `"Quay lại"`, `"Giảm"`, `"Tăng"`), while the skill is otherwise English; this is an accessibility/localization risk.
- `ExpressiveSlider.kt` uses 36dp `IconButton`s with 18dp icons, below the 48dp minimum touch target unless touch bounds are expanded.
- No reduced-motion handling or `MotionScheme` usage was found in the 23 Kotlin files; animations use ad-hoc springs/tweens.
- `HapticUtil.kt` gates haptics through `LocalHapticFeedback` and uses `Vibrator` in "stronger" mode (API 30+, requires `VIBRATE` permission).

## 3. License and asset redistribution audit

| Item | License evidence | Redistribution status |
|---|---|---|
| `google_sans_flex.ttf` (3,997,148 bytes, v3.007) | Embedded name table: `SIL Open Font License, Version 1.1`, Copyright 2015 Google LLC | OFL 1.1 permits redistribution only when the copyright notice and license text accompany the font. The old skill has **no `OFL.txt` / license file** (only a one-line note in `integration-checklist.md`). Therefore the old package is incomplete for redistribution. Classification: **drop/link-only**; if bundled later, add `OFL.txt` alongside the font. |
| Kotlin assets and `SKILL.md` | No license header or NOTICE in the old skill | Files are derived from `sameerasw/essentials`, which is **MIT** (`Copyright (c) 2025 Sameera Sandakelum`, verified in upstream `LICENSE` at commit `ddc8040c...`). MIT requires retaining copyright + permission notice; the old package omits it. Classification: **extract / drop**, with attribution required if any values or code are carried forward. |
| Installer and tests | No license header | Same derivative concern; classification **drop**. |

## 4. Installer and test audit

- `scripts/install_essentials_ui.py`: copies `assets/kotlin/**` into `<module>/src/main/{java|kotlin}/<package>/`, substitutes `__PACKAGE__` and `__APP__`, copies the font, skips existing files unless `--force`.
- Risk noted for Phase 4: `--force` uses `Path.write_text` / `Path.write_bytes`, which follows existing symlinks and writes through hard links. Plan's red-team guard requires temp file + `os.replace()` after resolving symlinks/junctions/hard links.
- It only prints Gradle dependency hints; it does not edit Gradle files.
- `scripts/tests/test_install_essentials_ui.py` has 4 tests: install/substitute, no overwrite without force, force overwrite, dry-run, bad module rejection.

### Baseline test run (before any modification)

Copied the skill to `evidence/baseline/_tmp_skill_copy`, ran `python -m unittest discover -s scripts/tests -v`, then deleted the copy.

```text
test_dry_run_writes_nothing ... ok
test_installs_and_substitutes ... ok
test_no_overwrite_without_force ... ok
test_rejects_bad_module ... ok
----------------------------------------------------------------------
Ran 4 tests in 1.245s
OK
EXIT=0
```

Full output: `evidence/baseline/baseline-unittest.txt`.

## 5. Classification summary (keep / extract / drop)

Legend: `keep` = ship as-is in new package; `extract` = rewrite values/patterns into attributed English reference notes, do not ship source; `drop` = do not carry forward.

Counts: **0 keep, 23 extract, 7 drop**. Per-file SHA256, size, classification, and rationale are in `skill-manifest.json`.

Dropped files:
- `SKILL.md` — essentials-clone scope conflicts with the plan's purpose-driven M3 workflow.
- `ui/screens/SampleScreen.kt` — single-template screen; root cause of layout repetition.
- `ui/app/AppShell.kt` — forces pager + floating toolbar shell on every task.
- `ui/state/MenuStateManager.kt` — essentials-only trivial state holder.
- `scripts/install_essentials_ui.py`, `scripts/tests/test_install_essentials_ui.py` — old installer and its tests.
- `assets/res/font/google_sans_flex.ttf` — missing OFL license file; keep link-only unless properly packaged.

Extracted (rewritten, attributed):
- Theme/color/type/shape values and dynamic-color fallback behavior.
- Haptic gating pattern.
- Pull-title header, floating toolbar, grouped container, cards, pickers, slider, carousel, menu patterns — as optional examples, not defaults.
- References' dependency/verification hints, updated to current AndroidX versions.
