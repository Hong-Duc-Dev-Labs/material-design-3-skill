# Compose Material3 API Compatibility Guide

Read date: **2026-12-15**; AAR/source-checked and compile-verified against Material3 **1.5.0 stable** on the same date. Sources: [Compose Material3 release notes](https://developer.android.com/jetpack/androidx/releases/compose-material3#1.5.0), [M3 blog — Compose Material 3 1.5.0 is stable (Nov 18, 2026)](https://m3.material.io/blog/compose-material-3-is-stable), [What's new at Google I/O 2026](https://m3.material.io/blog/whats-new-at-io26), [Material Android is Compose-first](https://m3.material.io/blog/material-is-compose-first), [catalog.json](../components/catalog.json), the Phase 1 snapshot (`evidence/baseline/m3-components-inventory.md`), and the Phase 4 reference builds (`assets/component-examples/` + `evals/compose/`).

Use this file before writing Compose code. Pair it with [selection-guide.md](../components/selection-guide.md) and run [inspect_project.py](../../scripts/inspect_project.py) on the target project.

## Version tiers

| Capability tier | Detected Material3 | Expressive components | Motion API | Selection policy |
|---|---|---|---|---|
| `expressive_supported` | `1.5.0` stable or newer (e.g. `1.6.0-alpha02` with a pre-release warning). Stable 1.5.0 pairs with Compose UI/foundation **1.12.0**. | Stable (no opt-in in 1.5.0): `SplitButtonLayout` + `SplitButtonDefaults` (`LeadingButton`/`TrailingButton`), `ButtonGroup`, `ToggleButton*`, `FloatingActionButtonMenu`, `HorizontalFloatingToolbar`/`VerticalFloatingToolbar`, `LinearWavyProgressIndicator`/`CircularWavyProgressIndicator`, expressive search (`SearchBar`, `ExpandedFullScreenContainedSearchBar`), flexible `TopAppBar` variants, expressive chips/menus/text fields. Experimental: `LoadingIndicator`/`ContainedLoadingIndicator` and `MaterialShapes` (`@OptIn(ExperimentalMaterial3ExpressiveApi::class)`), `AppBarWithSearch` (`@OptIn(ExperimentalMaterial3Api::class)`), standalone `BottomSheet`. **The top-level `SplitButton` wrapper existed only in `1.5.0-alpha26` and is absent from stable 1.5.0 — use `SplitButtonLayout`.** | `MaterialTheme.motionScheme` (`defaultSpatialSpec()`, `fastEffectsSpec()`, etc.) and `MaterialExpressiveTheme` stable (compile-verified on 1.5.0). | Use the Expressive branch in `catalog.json` and `task_rules`; use stable API names (not alpha-only wrappers). |
| `baseline_only` | `1.3.x` (and treat `1.4.x` as baseline unless externally verified) | Do not assume any Expressive component symbol exists. | No `MaterialTheme.motionScheme`; use explicit `spring(dampingRatio = ..., stiffness = ...)` and keep shape/color animations separate. | Use baseline components and the `fallback` mapping in each catalog entry. |
| `unknown` | BOM-only, unresolved, or conflicting declarations | None assumed. | None assumed. | Run `dependencyInsight` on a trusted project, then [inspect_project.py](../../scripts/inspect_project.py) again with resolved output. |

### BOM and resolved dependency inspection

`inspect_project.py` reads `build.gradle`, `build.gradle.kts`, `gradle/libs.versions.toml`, and an optional resolved dependency output. It never edits project files and never upgrades dependencies.

- If only a Compose BOM is found, the script reports `capability_tier: unknown` because the BOM version alone is not a Material3 version in this guide.
- If declarations conflict (for example `1.5.0` in one module and `1.3.1` in another), the script reports `unknown` plus conflict warnings and instructs running `dependencyInsight` on a trusted project:
  - Windows: `.\gradlew.bat :app:dependencyInsight --dependency androidx.compose.material3:material3 --configuration debugRuntimeClasspath`
  - Unix/macOS: `./gradlew :app:dependencyInsight --dependency androidx.compose.material3:material3 --configuration debugRuntimeClasspath`
  - Full tree alternative: `./gradlew :app:dependencies --configuration debugRuntimeClasspath`
- Re-run with the resolved output: `python scripts/inspect_project.py /path/to/project --resolved resolved.txt`
- The resolved version is authoritative, but do not claim compile verification in Phase 2. Catalog entries stay at `verification_level: verified_from_release_notes` until Phase 4 builds and runs them.

## Opt-in annotations

Scope `@OptIn(...)` to the smallest composable or file that needs it; never opt in a whole module.

| API | 1.5.0 status | Opt-in | Notes |
|---|---|---|---|
| `SplitButtonLayout`, `SplitButtonDefaults` | Stable in `1.5.0` (AAR/source + compile-verified) | None | Stable signature: `SplitButtonLayout(leadingButton = { SplitButtonDefaults.LeadingButton(...) }, trailingButton = { SplitButtonDefaults.TrailingButton(...) }, modifier = ..., spacing = SplitButtonDefaults.Spacing)`; menu is a sibling `DropdownMenu` in a wrapping `Box`. The top-level `SplitButton(...)` wrapper existed only in `1.5.0-alpha26` and was removed before stable — do not emit it (see `assets/component-examples/SaveWithOptionsExpressive.kt`). |
| `ButtonGroup`, `ToggleButton*`, `FloatingActionButtonMenu`, `HorizontalFloatingToolbar`/`VerticalFloatingToolbar`, `SelectableDropdownMenuItem`, `CheckableDropdownMenuItem`, `LinearWavyProgressIndicator`/`CircularWavyProgressIndicator`, expressive `FilterChip`/`InputChip`/`TextField` styling | Stable | None | Graduated in 1.5.0; remove `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` added for 1.4.0-alpha builds. |
| `TopAppBar` variants (`MediumFlexibleTopAppBar`, `LargeTopAppBar`, `LargeFlexibleTopAppBar`, `TwoRowsTopAppBar`), `BottomAppBar` | Stable | None in 1.5.0; `ExperimentalMaterial3Api` on 1.3.x | Version-dependent; see fallback fields. |
| `LoadingIndicator`, `ContainedLoadingIndicator`, `LoadingIndicatorDefaults` | Experimental in 1.5.0 stable (AAR-verified) | `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` | Not graduated in 1.5.0. |
| `MaterialShapes`, `toShape`, `toPath` | Experimental in 1.5.0 stable (AAR-verified) | `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` | Not a standalone component entry in this catalog. |
| `AppBarWithSearch` | Experimental in 1.5.0 stable (AAR-verified) | `@OptIn(ExperimentalMaterial3Api::class)` | `SearchBar` (state-based) and `ExpandedFullScreenContainedSearchBar` are stable with no opt-in; old `TopSearchBar`/`DockedSearchBar` overloads are deprecated. |
| `Modifier.carouselParallaxScrollEffect` | Experimental | Requires opt-in; annotation to confirm in Phase 4 | Multi-browse/uncontained carousels are stable. |
| `DatePickerDialog`, `DatePicker`, `TimePicker`, `VibrantTimePickerDialog`, `ModalBottomSheet`, `PlainTooltip`/`TooltipBox` | Not listed as graduated in 1.5.0 notes | `@OptIn(ExperimentalMaterial3Api::class)` | Confirm exact annotation in Phase 4; keep opt-in local. |

`@Material3ExpressiveApi` (marker annotation added in 1.5.0 alpha) does not require `@OptIn`. Do not confuse it with `@ExperimentalMaterial3ExpressiveApi`.

Prerelease versions such as `1.5.0-alpha26`, `beta01`, or `rc01` classify as `unknown` in `inspect_project.py`: their symbols can differ from stable (the alpha-only `SplitButton` wrapper is the concrete example). Resolve and confirm stable `1.5.0+` before emitting Expressive APIs.

## Deprecated and discouraged APIs

| Discouraged/renamed API | Kind | Expressive replacement | Baseline policy |
|---|---|---|---|
| `SegmentedButton` / `SingleChoiceSegmentedButtonRow` / `MultiChoiceSegmentedButtonRow` | Not recommended in M3 Expressive (May 2025) | `ButtonGroup` connected variant (`button-groups`) | Keep segmented buttons on `baseline_only`; flag only when `expressive_supported`. |
| `BottomAppBar` | Not recommended in M3 Expressive | Docked toolbar (`toolbar-docked`) or floating toolbar (`toolbar-floating`) | Keep on `baseline_only`. On 1.5.0 flag for review; note the dedicated Compose docked-toolbar symbol is still `unknown` in the Phase 1 snapshot, so verify before replacing. |
| `ModalNavigationDrawer` / `NavigationDrawer` | Not recommended in M3 Expressive | Expanded navigation rail (`navigation-rail`) | Keep drawer on `baseline_only`; migrate on `expressive_supported`. |
| Top-level `SplitButton` wrapper (alpha-only) | Removed before 1.5.0 stable | `SplitButtonLayout` + `SplitButtonDefaults` | Flag when targeting stable 1.5.0: the wrapper existed only in `1.5.0-alpha26`; `SplitButtonLayout` is the stable API (not deprecated). `audit_components.py` reports it as `alpha_only_removed`. |
| `LocalMotionScheme` | Deprecated in 1.5.0 | `MaterialTheme.motionScheme` | Always flag; on pre-1.5 codebases use explicit `spring(dampingRatio, stiffness)`. |
| Small FAB / stacked small FABs | Not recommended in M3 Expressive | FAB menu (`fab-menu`) or medium/large FAB | Keep existing FAB on baseline. |
| Assist / suggestion chips | Not recommended in M3 Expressive | XS buttons (`buttons`) | Keep on baseline. |
| Baseline extended FAB styling | Not recommended in M3 Expressive | Sized extended FAB variants | Verify symbols in Phase 4. |

Still-valid traditional components: `Switch` (including notification toggles), `Checkbox`, `RadioButton`, `Button`, `IconButton`, `FloatingActionButton`, `Text`, and other baseline components not listed above. Do not flag them as deprecated.

## Dual-branch decision rules

**Rule:** resolve the capability tier first, then emit exactly one branch. Never collapse both branches to the same fallback to make code compile everywhere.

### Save with options

| Tier | Selected components | Symbols | Catalog rule |
|---|---|---|---|
| `expressive_supported` | `split-button` | `SplitButtonLayout` + `SplitButtonDefaults` | `save-with-options` |
| `baseline_only` | `buttons` + `menus` | `Button` + `DropdownMenu` | `save-with-options` |
| `unknown` | inspect first; temporary `buttons` + `menus` until tier is resolved | `Button` + `DropdownMenu` | `save-with-options` |

- Supported branch: use `SplitButtonLayout(leadingButton = { SplitButtonDefaults.LeadingButton(...) }, trailingButton = { SplitButtonDefaults.TrailingButton(...) })` with the primary action immediately executable and a separate menu trigger for related options; anchor the `DropdownMenu` in a wrapping `Box`.
- Unsupported branch: use `Button` for the default action and an overflow trigger + `DropdownMenu` for the related options.
- Do not pin `1.5.0-alpha26` for the top-level `SplitButton` wrapper: it was removed before 1.5.0 stable. On `expressive_supported`, use `SplitButtonLayout`; on `baseline_only`, use `Button` + `DropdownMenu`.
- Verification: the selection test must fail if `expressive_supported` and `baseline_only` return the same component set. Keep the two source branches separate in Phase 4 (separate source sets when the old configuration cannot import the new symbol).

### Toggle notifications

| Tier | Selected component | Symbol |
|---|---|---|
| `expressive_supported` | `switch` | `Switch` |
| `baseline_only` | `switch` | `Switch` |
| `unknown` | `switch` | `Switch` |

`Switch` is valid on every tier and must not be flagged by `audit_components.py`.

### Single-select segments

| Tier | Selected component | Symbols |
|---|---|---|
| `expressive_supported` | `button-groups` | `ButtonGroup` |
| `baseline_only` | `segmented-buttons` | `SingleChoiceSegmentedButtonRow`, `SegmentedButton` |

### Other branch pairs

- Short loading: `loading-indicator` (`expressive_supported`) vs `progress-indicators` (`baseline_only`).
- Wide navigation: `navigation-rail` (`expressive_supported`) vs `navigation-drawer` (`baseline_only`).
- Bottom actions: `toolbar-docked` / `toolbar-floating` (`expressive_supported`) vs `bottom-app-bar` (`baseline_only`).

## Motion fallback values

If `MaterialTheme.motionScheme` is unavailable (`baseline_only`), use explicit springs that match the Expressive motion tokens:

| Use | Spec | Fallback |
|---|---|---|
| Fast spatial (button press, switch thumb, shape morph) | `fastSpatialSpec()` | `spring(dampingRatio = 0.6f, stiffness = 800f)` |
| Default spatial (sheets, expand/collapse) | `defaultSpatialSpec()` | `spring(dampingRatio = 0.8f, stiffness = 380f)` |
| Slow spatial (full-screen transitions) | `slowSpatialSpec()` | `spring(dampingRatio = 0.8f, stiffness = 200f)` |
| Fast effects (color/alpha) | `fastEffectsSpec()` | `spring(dampingRatio = 1.0f, stiffness = 3800f)` |
| Default effects | `defaultEffectsSpec()` | `spring(dampingRatio = 1.0f, stiffness = 1600f)` |
| Slow effects | `slowEffectsSpec()` | `spring(dampingRatio = 1.0f, stiffness = 800f)` |

Never apply spatial overshoot to color or alpha. See [motion.md](../foundations/motion.md) for reduced-motion requirements.

## Phase 4 compile verification

Verified/re-verified on 2026-12-15 in `evals/compose/` (two product flavors, same instrumented test suite), including the Material3 **1.5.0 stable** update:

| Flavor | Artifacts | Result |
|---|---|---|
| `expressive` | `material3:1.5.0` (stable) + Compose BOM `2026.08.00` (UI 1.12.0) + `activity-compose:1.12.4` | `assembleExpressiveDebug` + `testExpressiveDebugUnitTest` + `connectedExpressiveDebugAndroidTest` PASS (SplitButtonLayout branch) |
| `baseline` | `material3:1.3.1` + Compose BOM `2024.12.01` (UI 1.7.6) + `activity-compose:1.9.3` | `assembleBaselineDebug` + `testBaselineDebugUnitTest` + `connectedBaselineDebugAndroidTest` PASS |

- Stable `material3-android:1.5.0` AAR + sources check (2026-12-15): `SplitButtonKt` has only `SplitButtonLayout`; `SplitButtonDefaults.LeadingButton/TrailingButton` are stable, not deprecated, and need no opt-in. The top-level `SplitButton(...)` wrapper is present only in `1.5.0-alpha26`. M3 blog (Nov 18, 2026) lists split buttons, button groups, floating toolbars, wavy progress, and expressive color/shape/motion as graduated to stable.
- Compile-verified templates: `assets/component-examples/` (state-hoisted Save/options branches, motion branches, transport/rows) and the schema of the reference screens.
- `MaterialShapes`, `LoadingIndicator` remain experimental in 1.5.0 (AAR-verified); `AppBarWithSearch` requires `@OptIn(ExperimentalMaterial3Api::class)`.
- The reference app cannot use `MaterialTheme.motionScheme` on baseline (symbol absent); baseline helpers use explicit `spring(...)` values matching the table above.

## M3 blog / I/O 2026 updates (read 2026-12-15)

- **Compose-first Android** ([material-is-compose-first](https://m3.material.io/blog/material-is-compose-first), May 19 2026): Material Views 1.14.0 is the final feature release and Views is in maintenance mode; Compose is the only path for new Material features. Compose Material 2 (`androidx.compose.material`) is deprecated; migrate to Material 3. This skill targets Compose Material 3 only.
- **Compose Material 3 1.5.0 stable** ([compose-material-3-is-stable](https://m3.material.io/blog/compose-material-3-is-stable), Nov 18 2026): most M3 Expressive APIs graduated to stable, including split buttons (`SplitButtonLayout`), button groups, shape-morphing toggle buttons/chips, floating toolbars (`HorizontalFloatingToolbar`/`VerticalFloatingToolbar`), wavy progress, nested menu and segmented list items; expressive color/shape/motion stable; improved accessibility and keyboard navigation; Compose 1.13 release.
- **Expressive layout / I/O 2026** ([whats-new-at-io26](https://m3.material.io/blog/whats-new-at-io26), May 19 2026): new expressive layout scaffold for mobile/desktop/spatial/watch; 8dp **spacing tokens** for margins/padding/gaps that adapt to device type and density; refreshed expressive lists/menus and expressive search/search app bar (Compose-first); watches and XR guidance (out of scope for this phone/tablet Compose skill — do not invent watch/XR layouts).
- **Motion physics** ([m3-expressive-motion-theming](https://m3.material.io/blog/m3-expressive-motion-theming), May 20 2025): standard vs expressive schemes; spatial springs may overshoot, effects springs must not; fast/default/slow tokens adapt speed by device class; springs interrupt/retarget cleanly compared with tweens.

## Branch compliance checklist

- [ ] `inspect_project.py` tier recorded (`expressive_supported`, `baseline_only`, or `unknown`).
- [ ] Conflicting versions resolved with `dependencyInsight` on a trusted project; no dependency was auto-upgraded.
- [ ] Expressive branch uses `SplitButtonLayout` + `SplitButtonDefaults` when tier is `expressive_supported`; fallback branch uses `Button` + `DropdownMenu` only when the API is unavailable.
- [ ] `Switch` remains selected for notification toggles.
- [ ] Opt-in annotations are minimal and correct for the detected version.
- [ ] Compile verification is claimed only after a real Phase 4 build (`verification_level: compile_verified_in_phase_4`).

## Related references

- [selection-guide.md](../components/selection-guide.md)
- [catalog.json](../components/catalog.json)
- [motion.md](../foundations/motion.md)
- [adaptive.md](../foundations/adaptive.md)
- [inspect_project.py](../../scripts/inspect_project.py)
