# Baseline Analysis — Existing `md3-design` Skill on the 5 Fixed Briefs

Date: 2026-12-15
Method: static skill-follow analysis of both identical installations (same tree hash) against the five frozen briefs in `evals/briefs/`. No model run or app build produced screenshots in Phase 1; this is the documented **evidence gap**. Findings are derived from reading `SKILL.md`, `references/*`, `assets/kotlin/**`, and `scripts/*`.

## How the old skill instructs the agent

1. `SKILL.md` says: install the ready kit, then **“Build screens from `ui/screens/SampleScreen.kt` inside `EssentialsAppShell`”** and **“apply `references/design-contract.md` for every number and behaviour.”**
2. `SampleScreen.kt` hardcodes: `PullTitleHeader` → `RoundedCardContainer` (24dp radius, 2dp internal gaps) → `FeatureCard` / `SettingsItem`; `LazyColumn` with 16dp horizontal padding, 16dp between items, **150dp bottom padding** for the floating toolbar.
3. `AppShell.kt` hardcodes `HorizontalPager` + `EssentialsFloatingToolbar` (pager swipe haptics, selected pill), so every app gets a pager over tabs and a floating pill toolbar.
4. `design-contract.md` fixes: Google Sans Flex with `ROND=100`, shape scale `4/12/16/20/28`, pitch-black dark surface overrides, haptics on taps/slider ticks/header detent/page swipe.
5. For anything missing, the skill says to browse `sameerasw/essentials` and port upstream composables; it does not route by task or offer per-domain component choices.
6. Scope/refusal text: “Not for: porting non-UI logic, web or iOS UI, generic theming.” It does accept any Android Compose app that should “look and feel like essentials,” so it does **not** refuse the five Android briefs; it applies the same essentials clone to all.

## Per-brief baseline behavior

| Brief | Likely component choices under old skill | Layout tendency | Missing / mismatch vs brief |
|---|---|---|---|
| **B1 Music Player** | Kit has no playback components (no player bar, progress slider with proper semantics beyond `ExpressiveSlider`), no queue list item. Would wrap title + `RoundedCardContainer` + `FeatureCard`/`ExpressiveSlider` rows in `EssentialsAppShell`; maybe reuse `FavoriteCarousel` for album art. | Single pager page with pull-title header, 24dp card groups, 150dp bottom padding; Now Playing not distinct from Queue except card blocks. | No transport controls (Play/Pause/Next/Prev), no persistent mini-player, no like/queue state, no large artwork composition; domain identity absent. |
| **B2 Clock & Timer** | No clock face, timer ring, stopwatch, or time picker in kit; would use `FeatureCard`/`SettingsItem` rows with switches and `ExpressiveSlider` for timer adjustment, `PullTitleHeader` for time. | Same header + grouped cards + pager shell; large time not used as a display anchor unless custom-added; controls as generic rows. | Missing Start/Pause prominence, timer/stopwatch log, alarm switch semantics details, dial/sheet picker; 150dp bottom padding relies on floating toolbar even when no toolbar is needed. |
| **B3 File Manager** | No file rows with metadata beyond `SettingsItem`; no breadcrumb/up navigation, multi-select contextual bar, delete dialog/snackbar pattern, or sort control. Would render a `RoundedCardContainer` of `SettingsItem`/`FeatureCard` rows. | Grouped cards with 2dp gaps and 24dp outer radius; no information density tuning; no two-pane or wide-window behavior in kit (upstream `TwoPaneScene` not ported). | Poor density, no selection/undo flow, no path affordance, long names at 200% font scale risk clipping in fixed-height rows; wide window would stretch phone list. |
| **B4 Weather** | No current-condition hero, hourly strip, daily list, or city selector in kit (only `HeroBannerCard`, `FavoriteCarousel`, `RoundedCardContainer`). Would likely put numbers in cards and use `FavoriteCarousel` for hourly items. | Stacked 24dp cards, centered pull-title header; temperature/condition likely just another card row; no contrast strategy for colored surfaces beyond theme roles. | Missing data hierarchy (display numerals, hero surface), icon+label pairing, city switching/management, constrained wide layout. |
| **B5 Settings** | **Best fit**: `RoundedCardContainer` + `FeatureCard` (ListItem + Switch) + `SettingsItem` directly maps to grouped preferences; `SegmentedPicker`/`SegmentedMenu` for options; `ExpressiveSlider` for sliders. | Grouped 24dp cards with 2dp gaps, section titles in primary, pitch-black dark, Google Sans Flex, pill pager toolbar, haptics everywhere. | No primary Save action (no split button/fallback), no text-field dialog pattern in kit, no multi-profile/export flow, no adaptive two-pane on wide, fixed essentials identity; `SegmentedPicker` uses segmented buttons which M3 Expressive no longer recommends (connected button group instead). |

## Cross-brief tendencies

1. **Same layout fingerprint across all five briefs** — pager shell + `PullTitleHeader` + sequence of 24dp `RoundedCardContainer`s + `FeatureCard`/`SettingsItem`, 150dp bottom padding, Google Sans Flex, pitch-black dark, haptics. This is exactly the plan's “five screens share one skeleton” blocker.
2. **No task-driven component selection** — the skill never asks what the screen is for; it starts from one sample screen. Music/clock/weather/file-manager components are absent from the kit and not mapped.
3. **No adaptive/wide-window guidance** — `SampleScreen`/`AppShell` are phone-portrait pager layouts; old kit has no `TwoPaneScene` port, no breakpoint tokens, no navigation rail choice. Wide windows would likely be stretched phone layouts.
4. **Old API baseline** — `integration-checklist.md` asks for `material3 1.4.0-alpha08+` with `@OptIn(ExperimentalMaterial3ExpressiveApi)`; current stable is `1.5.0` with Expressive APIs graduated and new `ButtonGroup`/`SplitButton` APIs. No fallback branch for older Material3.
5. **Accessibility risks** — hardcoded Vietnamese content descriptions in English skill; 36dp stepper buttons in `ExpressiveSlider`; no reduced-motion handling; no text-resize (200%) checks in “Done when” beyond device screenshot comparison.
6. **License gap** — upstream MIT code copied without MIT notice; Google Sans Flex bundled without OFL text; old skill instructs keeping OFL notice only as a checklist line.

## Baseline evidence that exists vs missing

| Item | Status |
|---|---|
| Installer unit tests on untouched copy | **Present** — 4/4 pass (`baseline-unittest.txt`) |
| Static inspection of skill files and 23 Kotlin files | **Present** — `skill-manifest.json`, `skill-inventory.md` |
| Model execution of old skill on the 5 briefs | **Missing** — no model harness run in Phase 1 |
| Built APKs / rendered screenshots for the 5 briefs | **Missing** — no sample app built in Phase 1 |
| Device/emulator verification of any brief | **Missing** — emulator boot tested only (`environment-check.md`) |
| Refusal cases | **Not observed** — skill scope does not reject the 5 briefs; it would clone essentials for all |

These gaps must be closed in Phase 5 when the new skill is evaluated on the frozen briefs; the old baseline cannot be used for pass/fail comparison until rendered evidence is captured.
