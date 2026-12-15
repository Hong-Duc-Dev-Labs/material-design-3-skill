# GitHub Reference Repositories Audit

Audit date: **2026-12-15**
All external contents were treated strictly as data. No repository scripts were executed. Raw evidence (READMEs, license texts, Gradle manifests, git tree JSON) is stored under `evidence/baseline/raw/`; temporary fetched source excerpts used for reading were deleted after the audit.

## Summary

| Repo | Commit SHA | Default branch | License | Redistribution stance |
|---|---|---|---|---|
| `nyas1/Material-You-app-list` | `7da530c1992fe5295645dd35b2e1316dcc4bf0b5` | main | **None found** (no LICENSE file; GitHub API license null) | Links only; do not copy README text/assets |
| `mohdamaan1/JustForPixel-ExpressiveLab` | `59d4edd59889ce290ad8008126b705e3b3ab5734` | master | **Unverified**: no LICENSE file; GitHub API null; README badge claims MIT | Links only; do not copy code/assets/fonts until license file exists |
| `lnkiai/m3e-canvas` | `05619efc47e53e11476cd6b8869db42e50ae8f43` | main | **MIT** + `NOTICE` (Apache-2.0 shape/loading code, Google shape path data) | Ideas/values may be cited with attribution; keep NOTICE if code reused |
| `dev778g-me/expressive-clock` | `b37741010c132428602c18cc91d26f9683251e73` | main | **MIT** (Copyright 2026 Rayane Bouafia) + bundled fonts **OFL 1.1** in `THIRD-PARTY-NOTICES.md` / `licenses/OFL-1.1.txt` | Ideas may be cited with attribution; font reuse requires OFL notice |
| `sameerasw/essentials` | `ddc8040ca8de8179821b9b3eeb3bedf393efabc2` | main | **MIT** (Copyright (c) 2025 Sameera Sandakelum); source files carry MIT headers | Ideas may be cited with attribution; old skill copied code without notice |

Raw tree listings: `evidence/baseline/raw/tree-*.json`.
License/README snapshots: `evidence/baseline/raw/repos/<owner_repo>/`.

---

## 1. nyas1/Material-You-app-list

- **Commit:** `7da530c1992fe5295645dd35b2e1316dcc4bf0b5` (2026-11-07, “README: add Material Quran, Material Prayer Times”).
- **Repository contents:** 7 blobs total: README, 4 issue templates, 1 screenshot (`images/material_you.png`). **No app/UI source code.**
- **UI code locations:** none.
- **Observed behavior / usefulness:** curated catalog of Android apps tagged `MD`, `MDY`, `MD3E` (Material 3 Expressive), `FOSS`, `FORK`, `🪦` (discontinued), etc. Useful to discover domain-specific reference apps for Phase 3 inspiration:
  - Music players: `PixelPlayer` (MD3E/FOSS), `Rhythm`, `Chocola`, `Lune`, `Symfonium`, `Booming Music`.
  - Clocks/timers: `Tomato`, `Cofi`, `Reef`, `Clock Master` (MD3E), `Chrono`, `Clock You`.
  - Weather: `Gradient Weather`, `Weather` (Google), `Weather You` (MD3E), `WeatherMaster`, `WeatherWise`.
  - File explorers: `Fossify File Manager`, `Prism File Explorer`, `FileManagerSphere`, `ZipXtract`, `Voyager`.
- **Limitations:** list only; no code, screenshots per app, design tokens, or license grant. App entries link to third-party projects with their own licenses.
- **License risk:** no repository license; README text and image are not redistributable without permission. Keep links only.

## 2. mohdamaan1/JustForPixel-ExpressiveLab

- **Commit:** `59d4edd59889ce290ad8008126b705e3b3ab5734` (2026-09-09, “Update README.md”).
- **License:** **no LICENSE file** in tree (82 blobs checked); GitHub API reports `license: null`. README shows an MIT badge but provides no license text and no per-file headers. Treat as **unlicensed / link-only** until clarified.
- **Build versions (manifest evidence):** Kotlin 2.2.10, AGP 9.4.0, Compose BOM `2026.02.01`, `material3 = 1.5.0-alpha22`, compileSdk 37, minSdk 24, targetSdk 35.
- **Structure / UI code locations:**
  - Library module `expressivelab/src/main/java/com/ermohdamaan/justforpixel/justforpixelexpressivelab/core/`:
    - `theme/TactileMotionTokens.kt`, `theme/ExpressiveColorScheme.kt`, `theme/ShapeCache.kt`
    - `components/buttons/ExpressivePushButton.kt`, `MorphingIconButton.kt`
    - `components/cards/ExpressiveCard.kt`, `components/shapes/ExpressiveShapes.kt`
    - `components/progress/ExpressiveShapeMorphLoadingIndicator.kt`, `rings/AnimatedWavyProgressRing.kt`
    - `components/sliders/ExpressiveWavySlider.kt`, `ExpressiveArcSlider.kt`
    - `components/segmented/ToggleSegmentControl.kt`, `components/scrollbar/ExpressiveScrollBar.kt`, `components/shimmer/ShimmerBox.kt`
  - Showcase app module `app/src/main/java/com/ermohdamaan/justforpixel/justforpixelexpressivelab/app/ui/`:
    - `screens/ExpressiveShowcaseScreen.kt`, `MorphingButtonDetailScreen.kt`, `ElasticPushControlsDetailScreen.kt`, `FloatingBarDetailScreen.kt`, `WavySlidersDetailScreen.kt`, `ShapeMorphLoadingDetailScreen.kt`, `OrganicShapesDetailScreen.kt`, `SquircleCardsDetailScreen.kt`, `SegmentedTogglesDetailScreen.kt`, `EqualizerDetailScreen.kt`, `AppSettingsScreen.kt`
    - `components/ExpressiveFloatingBottomBar.kt`, `theme/Theme.kt`, `theme/Type.kt`
- **Observed patterns:**
  - `TactileMotionTokens`: press scale constants `PRESS_SCALE_STANDARD=0.92f`, `PRESS_SCALE_FAB=0.88f`, `PRESS_SCALE_CARD=0.96f`; `bouncySpring()` = `Spring.DampingRatioMediumBouncy` + `Spring.StiffnessLow`; `gentleSpring()` = `DampingRatioNoBouncy` + `StiffnessMedium`; haptic tap uses `HapticFeedbackType.TextHandleMove`.
  - Uses `MotionScheme.expressive()` and `motionScheme.defaultSpatialSpec()` / `fastEffectsSpec()` in components, **mixed with hardcoded springs** (`spring(dampingRatio = MediumBouncy, stiffness = Low)`) in detail screens.
  - Custom organic/squircle shapes and wavy sliders/progress; custom `ExpressiveFloatingBottomBar`; demo screens showcase motion, shape morph, elastic push controls.
  - Theme: `dynamicColor` on API 31+, otherwise static purple schemes; optional OLED black overrides (`background/surface #000000`, raised surface containers); user settings for theme mode, OLED, haptics.
  - Reads like a component playground: dense cards/containers and showcase grids.
- **Limitations / gaps:**
  - No real product task flows (single showcase app); no adaptive breakpoint/wide-window logic found; no accessibility semantics pass or reduced-motion handling found; tests are only default `ExampleUnitTest`/`ExampleInstrumentedTest`.
  - Compose BOM/material3 versions are alpha-era (`1.5.0-alpha22`); several APIs changed/graduated in stable 1.5.0.
  - Unicode/typography: theme Type.kt custom; check variable-font axes if reused.
- **License/asset note:** no license file despite MIT badge; fonts (`gflex_variable.ttf`, `outfit_*.ttf`, etc.) have no visible license notices in tree; do not copy.

## 3. lnkiai/m3e-canvas

- **Commit:** `05619efc47e53e11476cd6b8869db42e50ae8f43` (2026-11-25).
- **License:** MIT (`LICENSE`), plus `NOTICE`: `lib/shapes.ts` ports material-components-android loading animator (Apache-2.0, AOSP) and Material shape SVG path data (Google LLC, M3 loading indicator). `packages/mcp/LICENSE` also MIT.
- **Stack:** Next.js 16 / React 19 / TypeScript / Motion 14; static export; local browser project storage; optional MCP server in `packages/mcp`.
- **UI / logic code locations:**
  - `lib/tokens.ts` (2798 lines): M3 geometry/component metrics and theme model.
  - `lib/shapes.ts`: 7-shape loading indicator morph sequence (`SOFT_BURST → COOKIE_9 → PENTAGON → PILL → SUNNY → COOKIE_4 → OVAL`).
  - `lib/color.ts`, `lib/theme.ts`: seed-to-scheme, palettes/contrast, fonts loaded from Google Fonts at runtime.
  - `lib/prompt.ts` (1955 lines): turns canvas design into a concise implementation brief, including layout rows/grids, sizes, colors, interactions, navigation, target platform.
  - `lib/check.ts`, `lib/tidy.ts`, `lib/widths.ts`: document validation, auto-layout on 4dp grid/16dp margins, text width estimation.
  - `components/*`: editor, inspector, preview, parts palette; `packages/mcp/src/*`: MCP tools; `public/agent.md`: JSON design-document contract for agents.
- **Observed patterns / token values:**
  - Phone frame `412×892 dp`; desktop `1280×800 dp`; expanded threshold `840dp` switches navigation bar to rail; collapsed rail `96dp`, expanded rail `220dp`; canvas snapped to 4dp grid.
  - Button size scale: XS 32/12/8/20/14; S 40/16/8/20/14; M 56/24/8/24/16; L 96/48/12/32/24; XL 136/64/16/40/32 (h/padX/gap/icon/font), with proportional interpolation between stops.
  - Chips: 32/40/56dp heights; FAB sizes 40/56/96dp; split-button hairline gap 2dp; connected runs outer radius `28dp`, inner `8dp`, gap `3dp`.
  - Theme model: 7 palettes or seed color, light/dark, contrast standard/medium/high, shape square/rounded/full, fonts Roboto/Flex/Serif/system, motion standard/expressive, emphasized type toggle.
  - Magnetic connection/snap behavior (`SNAP_MAIN=44`, `SNAP_CROSS=24`, settle 340ms `cubic-bezier(0.2,0,0,1)`).
  - Prompt output spells out alignment/grids so generated layouts preserve structure — directly relevant to Phase 3 task-driven layout guidance.
- **Limitations:**
  - Web/CSS simulator, not Compose; visual approximations; only one prompt/settle curve rather than full motion physics tokens; no `prefers-reduced-motion` handling found in inspected files; browser-only (full editor desktop, limited mobile editor).
  - Large dependency surface (Next 16/React 19); MCP server is Node-based; not directly embedded in Android skill.
- **License note:** MIT + NOTICE attribution required if reusing shape paths or loading morph logic. Fonts loaded from Google Fonts (no font binaries bundled in repo tree).

## 4. dev778g-me/expressive-clock

- **Commit:** `b37741010c132428602c18cc91d26f9683251e73` (2026-12-01, v0.1.6).
- **License:** MIT (Copyright 2026 Rayane Bouafia) for own source; bundled fonts separate **OFL 1.1** (`THIRD-PARTY-NOTICES.md`, `licenses/OFL-1.1.txt`, `app/src/main/assets/licenses/world-map-notices.txt`). README credits fork lineage from `rbouaf/material-clock` and `samuelbeckman/expressive-clock`.
- **Build versions:** compileSdk 37 (minor 2), minSdk 26, targetSdk 36, Java 17; Material 3 expressive (`MaterialExpressiveTheme`, `MotionScheme.expressive()`), materialkolor for seed/contrast scheme generation, Google Sans Flex.
- **UI code locations (71 Kotlin files):**
  - `app/src/main/java/com/dev/expressiveclock/ui/ClockApp.kt` (663 lines: edge-to-edge, navigation, transitions, floating toolbar, tabs alarms/timers/stopwatch).
  - `ui/theme/{Theme.kt, Type.kt, Palettes.kt (941 lines), ClockFace.kt}`.
  - `ui/responsive/{AppWindowSizeInfo.kt, TwoPaneLayout.kt}`.
  - `ui/screens/alarms/`, `ui/screens/timers/{TimersScreen.kt, TimersComponents.kt (1365 lines)}`, `ui/screens/stopwatch/StopwatchScreen.kt`, `ui/screens/settings/SettingsScreen.kt`, `WorldClockScreen.kt`.
  - `ui/sheets/{PillDial.kt, AddCitySheet.kt, AlarmEditSheet.kt, TimerPresetsSheet.kt, ThemePresetSheet.kt, ...}`.
  - `ui/AnimatedTopAppBar.kt`, `ui/ClockDock.kt`, `ui/Glass.kt`; widgets/renderers under `widget/`.
- **Observed patterns:**
  - Theme: `MaterialExpressiveTheme(colorScheme, motionScheme = MotionScheme.expressive(), typography)`; dynamic color API 31+; seed-color scheme via materialkolor with palette style/contrast/spec; AMOLED black override + `LocalTonalElevationEnabled = false`; transparent system bars via `enableEdgeToEdge`.
  - Typography: Google Sans Flex variable font with per-size optical size (`opsz`) and weights 400/500/700; full baseline + emphasized M3 type styles (30 styles).
  - Navigation: bottom `HorizontalFloatingToolbar` with vibrant colors + separate 56dp vibrant FAB, animated with `motionScheme` fast/default specs; `LookaheadScope` row; `ButtonGroup` connected shapes for segmented choices (dark mode, timer presets, stopwatch actions).
  - Motion: `MaterialTheme.motionScheme` specs in ClockApp/Settings/Timers; **also hardcoded springs** (`spring(dampingRatio=0.86f, stiffness=560f)` etc.) in `ClockDock`/`TimersScreen`/`StopwatchScreen`, and `spring(stiffness = StiffnessLow)` in `AnimatedTopAppBar`.
  - Adaptive: `AppWindowSizeInfo` uses `LocalConfiguration.screenWidthDp/HeightDp` with two classes at 600dp (width and height >=600) and `TwoPaneLayout` row with 24dp spacing; simpler than current 5 M3 breakpoints (compact/medium/expanded/large/extra-large).
  - Accessibility example: `WorldClockScreen` adds `CustomAccessibilityAction("Remove ${city...}")`; dialogs/tooltips use content descriptions.
  - Custom `PillDial` canvas dial with `detectTapGestures` for alarm time selection — bespoke picker instead of stock time picker.
- **Limitations / gaps:**
  - Only two-class 600dp breakpoint; no large/extra-large handling; no hinge/foldable posture.
  - Mixed motion scheme + ad-hoc springs; no reduced-motion detection (`areAnimatorsEnabled`/duration scale) found.
  - No tests beyond default example tests; app is feature-rich with alarms/services/permissions, not a reusable kit.
- **Why useful:** strong example for **clock/timer**, **settings**, and **adaptive/two-pane** inspiration; demonstrates MaterialExpressiveTheme + expressive typography + floating toolbar + connected button groups.

## 5. sameerasw/essentials

- **Commit:** `ddc8040ca8de8179821b9b3eeb3bedf393efabc2` (2026-12-14, active development).
- **License:** MIT (Copyright (c) 2025 Sameera Sandakelum); source files carry MIT headers (`Theme.kt`, `Shapes.kt` show `Copyright (c) 2026 sameerasw.com / License: MIT License`).
- **Scale:** 2152 blobs; **418 UI files** under `app/src/main/java/com/sameerasw/essentials/ui/`, plus `island/`, `translation/`, features, activities.
- **UI code locations:**
  - `ui/theme/{Theme.kt, Type.kt, Shapes.kt, Color.kt, SquircleShape.kt, AppColorOptions.kt, UiDesignState.kt, ...}` (9 files).
  - `ui/components/` (20 files): `EssentialsFloatingToolbar.kt` (739 lines upstream vs 393 in old skill), `PullTitleHeader.kt` (188 lines), `FeatureCard.kt`? under core/cards, `StackedActionCard.kt`, `FavoriteCarousel.kt`, `DeviceHeroCard.kt`, `ReusableTopAppBar.kt`, `SegmentedMenu.kt`, etc.
  - `ui/core/containers/` (`RoundedCardContainer.kt`, `RoundedCardLazyContainer.kt`, `FilledSidesCarousel.kt`), `ui/core/cards/` (12 files), `ui/core/pickers/` (14 files), `ui/core/sheets/` (44 files).
  - `ui/navigation/`: `TwoPaneScene.kt` (271 lines; adaptive list-detail with hinge support via `currentWindowAdaptiveInfoV2`), `AppNavTransitions.kt`, `BottomBarHost.kt`.
  - `ui/features/`: display, system, audio, battery, power, freeze, automation, modes, network, wallpapers, live updates, etc. (many domain-specific feature sheets/screens).
  - Build: compileSdk 37, minSdk 26, targetSdk 37, `material3 1.5.0-alpha24` and adaptive libraries; Kotlin opt-ins list `ExperimentalMaterial3Api`, `ExperimentalMaterial3ExpressiveApi`.
- **Observed patterns (current upstream vs old skill kit):**
  - Theme now uses `materialkolor` dynamic/seed schemes, monochrome surface transform, pitch-black mode, blur gating by device/power-save and SharedPreferences change listeners; old skill's `Theme.kt` is a simplified snapshot.
  - Navigation uses `currentWindowAdaptiveInfoV2` and a hinge-aware two-pane scene with `MIN_TWO_PANE_WIDTH=600dp`, min list 360dp, min detail 280dp.
  - `Shapes.kt` upstream defines only small 12 / medium 16 / large 20 overrides (old skill expanded to 4/12/16/20/28).
  - Source headers preserve MIT attribution (old skill stripped headers when copying kit).
- **Limitations:**
  - Very large, permission-heavy utility app with Android-system-specific APIs (StatFs, Vibrator, blur, SharedPreferences, Quick Settings, accessibility services). Not a generic M3 reference and not small enough for a low-context skill.
  - Old skill's `kit-contents.md` already admits partial porting (many upstream files unported). Upstream moves quickly; any port needs re-verification.
  - Fixed Essentials visual identity (pitch black, grouped 24dp cards, Google Sans Flex, pill toolbar) is one product's style, not M3's default; applying it to all tasks causes template repetition.
- **License note:** MIT requires attribution if any code/values are carried over. Old skill did not include the MIT notice — must not repeat that omission.

## Raw evidence index

- `raw/tree-*.json` — recursive GitHub git tree at audited commit.
- `raw/repos/nyas1_Material-You-app-list/README.md`
- `raw/repos/mohdamaan1_JustForPixel-ExpressiveLab/{README.md,app_build.gradle.kts,settings.gradle.kts,gradle_libs.versions.toml}`
- `raw/repos/lnkiai_m3e-canvas/{README.md,LICENSE,NOTICE,package.json,packages_mcp_LICENSE}`
- `raw/repos/dev778g-me_expressive-clock/{README.md,LICENSE,THIRD-PARTY-NOTICES.md,app_build.gradle.kts,licenses_OFL-1.1.txt}`
- `raw/repos/sameerasw_essentials/{README.md,LICENSE,app_build.gradle.kts,gradle_libs.versions.toml}`

All repository files were read only; none were executed.
