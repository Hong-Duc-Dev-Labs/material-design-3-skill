# Compose Material3 API Compatibility Guide

Read date: **2026-12-15**. Sources: [Compose Material3 release notes](https://developer.android.com/jetpack/androidx/releases/compose-material3#1.5.0), [catalog.json](../components/catalog.json), and the Phase 1 snapshot (`evidence/baseline/m3-components-inventory.md`).

Use this file before writing Compose code. Pair it with [selection-guide.md](../components/selection-guide.md) and run [inspect_project.py](../../scripts/inspect_project.py) on the target project.

## Version tiers

| Capability tier | Detected Material3 | Expressive components | Motion API | Selection policy |
|---|---|---|---|---|
| `expressive_supported` | Stable `1.5.0` or newer (e.g. `1.6.0-alpha02` with a pre-release warning) | Stable: `SplitButton`, `ButtonGroup`, `ToggleButton*`, `FloatingActionButtonMenu`, `FloatingToolbar`/`HorizontalFloatingToolbar`, wavy progress, expressive chips/menus/text fields/time picker. Experimental in 1.5.0: `LoadingIndicator`, `MaterialShapes`, `AppBarWithSearch`, `Modifier.carouselParallaxScrollEffect`, standalone `BottomSheet`. | `MaterialTheme.motionScheme` (`defaultSpatialSpec()`, `fastEffectsSpec()`, etc.); `MaterialExpressiveTheme` available. | Use the Expressive branch in `catalog.json` and `task_rules`. |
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
| `SplitButton`, `ButtonGroup`, `ToggleButton*`, `FloatingActionButtonMenu`, `FloatingToolbar`, `HorizontalFloatingToolbar`, `SelectableDropdownMenuItem`, `CheckableDropdownMenuItem`, `Wavy*ProgressIndicator` (`LinearWavyProgressIndicator`/`CircularWavyProgressIndicator`), expressive `FilterChip`/`InputChip`/`TextField` styling | Stable | None | Graduated in 1.5.0; remove `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` added for 1.4.0-alpha builds. |
| `TopAppBar` variants (`MediumFlexibleTopAppBar`, `LargeTopAppBar`, `LargeFlexibleTopAppBar`, `TwoRowsTopAppBar`), `BottomAppBar` | Stable | None in 1.5.0; `ExperimentalMaterial3Api` on 1.3.x | Version-dependent; see fallback fields. |
| `LoadingIndicator`, `ContainedLoadingIndicator`, `LoadingIndicatorDefaults` | Experimental | `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` (verify exact annotation in Phase 4) | Reverted from stable in 1.5.0. |
| `MaterialShapes`, `toShape`, `toPath` | Experimental | Requires opt-in; annotation to confirm in Phase 4 | Not a standalone component entry in this catalog. |
| `AppBarWithSearch` | Experimental | Requires opt-in; annotation to confirm in Phase 4 | `SearchBar` slot-based APIs are stable. |
| `Modifier.carouselParallaxScrollEffect` | Experimental | Requires opt-in; annotation to confirm in Phase 4 | Multi-browse/uncontained carousels are stable. |
| `DatePickerDialog`, `DatePicker`, `TimePicker`, `VibrantTimePickerDialog`, `ModalBottomSheet`, `PlainTooltip`/`TooltipBox` | Not listed as graduated in 1.5.0 notes | `@OptIn(ExperimentalMaterial3Api::class)` | Confirm exact annotation in Phase 4; keep opt-in local. |

`@Material3ExpressiveApi` (marker annotation added in 1.5.0 alpha) does not require `@OptIn`. Do not confuse it with `@ExperimentalMaterial3ExpressiveApi`.

## Deprecated and no-longer-recommended migrations

| Discouraged/renamed API | Kind | Expressive replacement | Baseline policy |
|---|---|---|---|
| `SegmentedButton` / `SingleChoiceSegmentedButtonRow` / `MultiChoiceSegmentedButtonRow` | No longer recommended in M3 Expressive (May 2025) | `ButtonGroup` connected variant (`button-groups`) | Keep segmented buttons on `baseline_only`; flag only when `expressive_supported`. |
| `BottomAppBar` | No longer recommended in M3 Expressive | Docked toolbar (`toolbar-docked`) or floating toolbar (`toolbar-floating`) | Keep on `baseline_only`. On 1.5.0 flag for review; note the dedicated Compose docked-toolbar symbol is still `unknown` in the Phase 1 snapshot, so verify before replacing. |
| `ModalNavigationDrawer` / `NavigationDrawer` | No longer recommended in M3 Expressive | Expanded navigation rail (`navigation-rail`) | Keep drawer on `baseline_only`; migrate on `expressive_supported`. |
| `SplitButtonLayout` | Renamed/deprecated in 1.5.0 | `SplitButton` | Always flag; `SplitButtonLayout` was a pre-release expressive API. |
| `LocalMotionScheme` | Deprecated in 1.5.0 | `MaterialTheme.motionScheme` | Always flag; on pre-1.5 codebases use explicit `spring(dampingRatio, stiffness)`. |
| Small FAB / stacked small FABs | No longer recommended in M3 Expressive | FAB menu (`fab-menu`) or medium/large FAB | Keep existing FAB on baseline. |
| Assist / suggestion chips | No longer recommended in M3 Expressive | XS buttons (`buttons`) | Keep on baseline. |
| Baseline extended FAB styling | No longer recommended in M3 Expressive | Sized extended FAB variants | Verify symbols in Phase 4. |

Still-valid traditional components: `Switch` (including notification toggles), `Checkbox`, `RadioButton`, `Button`, `IconButton`, `FloatingActionButton`, `Text`, and other baseline components not listed above. Do not flag them as deprecated.

## Dual-branch decision rules

**Rule:** resolve the capability tier first, then emit exactly one branch. Never collapse both branches to the same fallback to make code compile everywhere.

### Save with options

| Tier | Selected components | Symbols | Catalog rule |
|---|---|---|---|
| `expressive_supported` | `split-button` | `SplitButton` | `save-with-options` |
| `baseline_only` | `buttons` + `menus` | `Button` + `DropdownMenu` | `save-with-options` |
| `unknown` | `buttons` + `menus` (temporary fallback) with a required `inspect_project.py` step | `Button` + `DropdownMenu` | `save-with-options` |

- Supported branch: use `SplitButton` with the primary action immediately executable and a separate menu trigger for related options.
- Unsupported branch: use `Button` for the default action and an overflow trigger + `DropdownMenu` for the related options.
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

## Branch compliance checklist

- [ ] `inspect_project.py` tier recorded (`expressive_supported`, `baseline_only`, or `unknown`).
- [ ] Conflicting versions resolved with `dependencyInsight` on a trusted project; no dependency was auto-upgraded.
- [ ] Expressive branch uses `SplitButton` when tier is `expressive_supported`; fallback branch uses `Button` + `DropdownMenu` only when the API is unavailable.
- [ ] `Switch` remains selected for notification toggles.
- [ ] Opt-in annotations are minimal and correct for the detected version.
- [ ] Compile verification is claimed only after a real Phase 4 build (`verification_level: compile_verified_in_phase_4`).

## Related references

- [selection-guide.md](../components/selection-guide.md)
- [catalog.json](../components/catalog.json)
- [motion.md](../foundations/motion.md)
- [adaptive.md](../foundations/adaptive.md)
- [inspect_project.py](../../scripts/inspect_project.py)
