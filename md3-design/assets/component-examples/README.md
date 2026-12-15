# Compose Component Examples (State-Hoisted)

Standalone Jetpack Compose examples extracted from the Phase 4 reference project (`evals/compose/`). Every example:

- takes `state`/values and callbacks from the caller (no hidden app shell or global state),
- accepts an external `Modifier`,
- reads colors, typography, shapes, and motion from `MaterialTheme` (the caller owns the theme),
- scopes any opt-in annotation to the smallest composable.

## Files

| File | Material3 tier | Purpose |
|---|---|---|
| `SaveWithOptionsExpressive.kt` | `expressive_supported` (`SplitButtonLayout` + `SplitButtonDefaults`) | Primary Save action + attached menu trigger (`Save as copy`, `Export JSON`) |
| `SaveWithOptionsBaseline.kt` | `baseline_only` (`Button` + `DropdownMenu`) | Same actions for Material3 1.3.x without Expressive symbols |
| `MotionExpressive.kt` | `expressive_supported` (`MaterialTheme.motionScheme`) | Spatial/effects springs via the theme motion scheme + reduced-motion bypass |
| `MotionBaseline.kt` | `baseline_only` (explicit `spring(dampingRatio, stiffness)`) | Same behavior using explicit spring tokens |
| `StateHoistedComponents.kt` | both tiers | `PlayPauseTransport`, `PreferenceSwitchRow`, `DenseFileRow` |

## Version verification note (2026-12-15)

`SaveWithOptionsExpressive.kt` and `MotionExpressive.kt` were compile-verified in `evals/compose/` against `androidx.compose.material3:material3:1.5.0` (stable, paired with Compose UI/foundation 1.12.0 from BOM `2026.08.00`). The top-level `SplitButton` wrapper existed only in `1.5.0-alpha26` and was removed before `1.5.0` stable; use `SplitButtonLayout` + `SplitButtonDefaults.LeadingButton/TrailingButton`, which are stable with no opt-in. `baseline` is compile-verified against `material3:1.3.1`.

## Reduced motion

Both motion examples accept `reducedMotion: Boolean` and collapse animated values with `snap()`. The caller derives `reducedMotion` from the system animator duration scale (`Settings.Global.ANIMATOR_DURATION_SCALE == 0f`) or injects it in tests. State changes remain visible in the static frame without motion.
