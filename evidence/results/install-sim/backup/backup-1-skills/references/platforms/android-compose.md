# Android Jetpack Compose Integration (Phase 4 Verified)

Verified on **2026-12-15** against the local reference project (`evals/compose/`). Read this before emitting Compose code or copying an example from `assets/`.

## Verified toolchain and artifacts

| Item | Verified value |
|---|---|
| JDK / Gradle / AGP / Kotlin | Temurin JDK 17.0.21 · Gradle 9.3.1 · AGP 9.1.0 · Kotlin 2.3.10 |
| Android SDK | compileSdk 37 · minSdk 26 · targetSdk 35 · AVD `wp_pixel_7_pro` (API 35) |
| `baseline_only` flavor | `material3:1.3.1` + Compose BOM `2024.12.01` (Compose UI 1.7.6) — compiled and tested |
| `expressive_supported` flavor | `material3:1.5.0` (stable) + Compose BOM `2026.08.00` (Compose UI 1.12.0) — compiled and tested |

**API trap (verified from the 1.5.0 AAR and sources):** the top-level `SplitButton(...)` wrapper existed only in `1.5.0-alpha26` and was removed before `1.5.0` stable. Stable 1.5.0 exposes `SplitButtonLayout` + `SplitButtonDefaults.LeadingButton/TrailingButton` (no `@OptIn`, not deprecated). Do not pin the alpha for the wrapper.

```kotlin
// Expressive branch — compile-verified on Material3 1.5.0 stable
Box {
    SplitButtonLayout(
        leadingButton = {
            SplitButtonDefaults.LeadingButton(onClick = onSave) { Text("Save") }
        },
        trailingButton = {
            SplitButtonDefaults.TrailingButton(
                onClick = { expanded = true },
                modifier = Modifier.semantics { contentDescription = "More save options" },
            ) { Text("▾") }
        },
    )
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        DropdownMenuItem(text = { Text("Save as copy") }, onClick = onSaveAsCopy)
    }
}
```

`SplitButtonLayout(leadingButton, trailingButton, modifier = Modifier, spacing = SplitButtonDefaults.Spacing)` takes slot composables; the menu is a sibling `DropdownMenu` anchored in the wrapping `Box`. The baseline branch is `Button` + `IconButton` + `DropdownMenu` from `assets/component-examples/SaveWithOptionsBaseline.kt`.

**Platform direction:** Material Android is Compose-first; Material Views 1.14.0 is the final feature release (maintenance mode) and Compose Material 2 is deprecated. Target Compose Material 3 only.

## Theme and tokens

- Expressive: wrap the app in `MaterialExpressiveTheme(colorScheme, motionScheme = MotionScheme.expressive(), shapes, typography)`. Baseline: plain `MaterialTheme(...)`; there is no `motionScheme` property.
- Read all colors, shapes, type, and motion from `MaterialTheme`. Support dynamic color ON (Android 12+) with a static fallback scheme (verified in `evals/compose/.../ThemeSupport.kt`); never hardcode pitch-black surfaces or external fonts.
- Keep every `@OptIn(...)` scoped to the smallest composable/file that needs it.

## State hoisting and version branches

- Component examples and optional Essentials patterns take state, callbacks, and `Modifier` from the caller and read the caller's theme. No hidden app shell, singleton state, or global theme overrides.
- Version-specific symbols live in **separate source sets/flavors** (`src/expressive`, `src/baseline`), not `if (version >= ...)` runtime checks. The reference project proves this with `PlatformExpressive.kt` / `PlatformBaseline.kt` exposing the same `PlatformTheme`, `SaveWithOptions`, and motion helper signatures.
- Both branches must be compiled and executed independently. A dual-branch component is not done when only one flavor builds.

## Motion and reduced motion

- Spatial specs (`fast/default/slowSpatialSpec`) for position, size, bounds, shape morph; effects specs (`*EffectsSpec`) for color/alpha/elevation — never bounce color or alpha.
- Baseline has no `MaterialTheme.motionScheme`: use explicit `spring(dampingRatio, stiffness)` matching [api-compatibility.md](api-compatibility.md).
- Derive `reducedMotion` from `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` (allow injection for tests) and collapse animated values with `snap()`. Essential state (playing/paused, saved, selected) must be visible in the static frame.
- Focus: after a dialog/sheet/menu dismisses, restore focus to the trigger (verified with `waitForFocusedTag` in the instrumented tests). In Compose 1.12 + Material3 1.5.0 (observed on alpha26 and re-checked on stable), `Modifier.focusRequester(fr)` on a Material clickable (Button/TextButton) did **not** take focus in the instrumented test; adding an explicit `.focusable()` after `.focusRequester(fr)` produced a direct focus target and `Focused = true`. Verify focus restoration with a semantics assertion after any focus change.
- Accessible labels on focusable wrappers: when a FAB/button carries an explicit `.focusable()` wrapper, give it an explicit label (`Modifier.semantics { contentDescription = "..." }` or `contentDescription` on the icon) and check the accessibility tree (`adb shell uiautomator dump` or TalkBack). In the reference stack, a text `ExtendedFloatingActionButton` with a focusable wrapper rendered its text visually but exposed a clickable accessibility node with empty text/content-desc — an unlabeled primary action.

## Layout, insets, and adaptive windows

- Edge-to-edge (`enableEdgeToEdge()`), `Scaffold` with `NavigationBar` on compact widths and `NavigationRail` at `>= 840dp`; constrain reading/detail content (`widthIn(max = 720.dp)`) instead of stretching on wide windows.
- At 200% font scale, rows wrap (no fixed heights), controls stay `>= 48dp`, and the primary action remains reachable. Verify by measuring `touchBoundsInRoot` and checking node bounds do not overlap (`getUnclippedBoundsInRoot`).
- Fixed bottom docks/action bars must reserve space for their measured height (`Scaffold(bottomBar = ...)` or bottom content padding), because they wrap and grow at 200% text. A dock painted over a scrollable column without reserved space covers track info/rows in the initial frame — treat overlapping bounds as a layout defect.
- Use Material 3 window size classes/adaptive APIs for production layouts; do not hardcode `screenWidthDp` when `androidx.compose.material3.adaptive` is available.

## Text-verifiable verification (no vision required)

Reference commands (from `evals/compose/`):

```bash
./gradlew :app:assembleExpressiveDebug :app:assembleBaselineDebug
./gradlew :app:testExpressiveDebugUnitTest :app:testBaselineDebugUnitTest
./gradlew :app:connectedExpressiveDebugAndroidTest :app:connectedBaselineDebugAndroidTest
```

Instrumented checks used by the reference tests:

- Semantics: labels, `contentDescription`, `stateDescription`, `ProgressBarRangeInfo`, checked/selected state, text after actions.
- Bounds: `touchBoundsInRoot` width/height `>= 48dp`; sibling nodes `getUnclippedBoundsInRoot()` must not overlap.
- Focus: `Focused` becomes true on the dialog's first field; after dismissal it returns to the trigger. A focused text field can consume the first back press to hide the IME — send back again if the overlay is still present.
- State after animation: assert the final text/state after `waitForIdle()`; run the reduced-motion test by injecting `reducedMotionOverride = true`.
- Window variants: compact light, compact dark at 200% font scale, wide layout (`LocalWideLayout`), and both capability branches. Each debug build logs `save_branch=<tier> symbols=... componentSet=... motion=...` for device-side proof (`adb logcat -s Md3Eval`).

## Assets and optional Essentials patterns

- `assets/component-examples/` — state-hoisted examples for both tiers (Save with options, motion, transport/rows). Copy only the example you need.
- `assets/essentials/` — opt-in patterns for explicitly requested Essentials-style tasks only. Install with `python scripts/install_essentials.py --module <module> --package <pkg> --dry-run` first; see `assets/essentials/README.md` for manifest checks, safe `--force`, and migration from the old kit.

## Done checks

- [ ] Capability tier recorded by `inspect_project.py`; Gradle artifacts match the tier table (stable 1.5.0 uses `SplitButtonLayout`, not the alpha-only `SplitButton`).
- [ ] Version-specific symbols isolated in source sets; both tiers compile and their instrumented tests pass.
- [ ] Theme tokens only; dynamic color ON/OFF fallback renders readable colors.
- [ ] Spatial vs effects motion, static-frame and reduced-motion behavior verified.
- [ ] Semantics, 48dp targets, 200% text, wide layout, back/dismiss, and focus restoration asserted with text evidence.
