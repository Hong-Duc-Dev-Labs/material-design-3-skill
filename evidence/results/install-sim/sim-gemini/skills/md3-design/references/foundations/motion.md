# Motion & M3 Expressive Motion Physics

Sources (read 2026-12-15):
- https://m3.material.io/styles/motion/overview/how-it-works
- https://m3.material.io/styles/motion/overview/specs
- https://m3.material.io/blog/m3-expressive-motion-theming
- https://m3.material.io/styles/motion/easing-and-duration/tokens-specs
- https://m3.material.io/styles/motion/transitions/transition-patterns
- AndroidX Compose Material3 `MotionScheme.kt`, `ExpressiveMotionTokens.kt`, `StandardMotionTokens.kt` (1.5.0 release notes; androidx-main snapshot saved in `evidence/baseline/raw/`)
- `evidence/baseline/github-repos-audit.md` + `../inspiration/justforpixel-expressive-lab.md` (JustForPixel ExpressiveLab, Expressive Clock observations)
- bunpod `expressive_sheet` / `expressive_snack` packages (Apache-2.0; behavior reference for spring-driven sheets, see NOTICE.md)
- Compose `MotionDurationScale` docs + `WindowRecomposer.android.kt` (animator duration scale)

## Decisions

### 1. Use the motion physics system (springs), not legacy easing/duration
M3 Expressive replaced component easing/duration with **motion physics**. The legacy easing/duration tokens are still used for screen **transitions** and are not maintained for new component motion.

- Choose a **motion scheme** at theme level:
  - **Expressive** (recommended default): overshoots/bounces; use for most UI, hero moments, key interactions.
  - **Standard**: minimal bounce, utilitarian; use for utilitarian products.
- Custom schemes are possible by implementing `MotionScheme` with custom spring specs, but start from a preset.

### 2. Spatial vs effects specs
| Spec type | Animate | Behavior |
|---|---|---|
| **Spatial** | position (x/y), rotation, size, shape, bounds, rounded corners | Overshoots and bounces into place |
| **Effects** | color, alpha, opacity (non-spatial properties) | **No overshoot** |

A spring = stiffness + damping (+ initial velocity). Springs support interruption, retargeting, and gestures naturally; avoid stacking concurrent tween/spring animations that fight each other.

**Gesture-driven sheets (optional pattern):** when implementing a draggable modal sheet, enter on the expressive default spatial spring and exit on a fast standard spatial spring; carry the release fling velocity into the open/close spring simulation instead of starting from zero; apply overdrag resistance past the open position; dismiss on either a fling velocity threshold (~0.9 sheet-heights/s) or a resting position past ~50% height (tune per design); fade the scrim with clamped animation progress so spring overshoot never flashes it. Prefer `AnchoredDraggable`/Material `ModalBottomSheet` state APIs that accept initial velocity; under reduced motion skip the spring (immediate open/close + short fade or `snap()`).

### 3. Speeds
Both spec types have `fast`, `default`, `slow`:
- **Default:** most motion; partially covering the screen (bottom sheets, expanded navigation rail), rail content opacity.
- **Fast:** small components (switch, button press, shared elements), color change of a switch handle.
- **Slow:** full-screen animations, full-screen content refresh.

Speed tokens are device-relative (watch vs phone vs tablet); use token APIs, not hardcoded numbers. M3 blog (May 2025) confirms the same fast/default/slow token stays ordered across devices while its physics values adapt per device class.

### 4. Spring token values in Compose Material3 1.5.0

From `ExpressiveMotionTokens` / `StandardMotionTokens` (dampingRatio / stiffness):

| Token | Expressive | Standard |
|---|---|---|
| fast spatial | 0.6 / 800 | 0.9 / 1400 |
| default spatial | 0.8 / 380 | 0.9 / 700 |
| slow spatial | 0.8 / 200 | 0.9 / 300 |
| fast effects | 1.0 / 3800 | 1.0 / 3800 |
| default effects | 1.0 / 1600 | 1.0 / 1600 |
| slow effects | 1.0 / 800 | 1.0 / 800 |

M3 web conversion table (curves for non-Compose platforms; **not** for Compose):
| Token | Curve | Duration |
|---|---|---|
| Expressive fast spatial | 0.42, 1.67, 0.21, 0.90 | 350ms |
| Expressive default spatial | 0.38, 1.21, 0.22, 1.00 | 500ms |
| Expressive slow spatial | 0.39, 1.29, 0.35, 0.98 | 650ms |
| Expressive fast/default/slow effects | 0.31,0.94,0.34,1 / 0.34,0.80,0.34,1 / 0.34,0.88,0.34,1 | 150 / 200 / 300ms |
| Standard fast/default/slow spatial | 0.27, 1.06, 0.18, 1.00 | 350 / 500 / 750ms |
| Standard fast/default/slow effects | same as expressive effects | 150 / 200 / 300ms |

### 5. Compose usage
```kotlin
// Material3 1.5.0: use Expressive theme + inherited motion scheme
MaterialExpressiveTheme(
    colorScheme = colorScheme,
    motionScheme = MotionScheme.expressive(),
    typography = typography,
    shapes = shapes,
) { content() }

// Inside composables read specs from the theme (1.5.0: MaterialTheme.motionScheme; LocalMotionScheme deprecated)
val motion = MaterialTheme.motionScheme
animateDpAsState(target, animationSpec = motion.defaultSpatialSpec(), label = "size")
animateColorAsState(target, animationSpec = motion.fastEffectsSpec(), label = "color")
```
- Spatial: `defaultSpatialSpec`, `fastSpatialSpec`, `slowSpatialSpec`.
- Effects: `defaultEffectsSpec`, `fastEffectsSpec`, `slowEffectsSpec`.
- `MaterialExpressiveTheme` and `MotionScheme.expressive()` are stable in Material3 **1.5.0**; update older `1.4.0-alphaXX` references.
- For custom `animate*AsState`/`AnimatedContent`/`AnimatedVisibility`, use motion-scheme specs instead of ad-hoc `tween`/`spring` unless there is a documented reason. (Reference repos sometimes mix both; prefer consistency.)

### 6. Transitions
Six transition patterns: container transform, forward/backward (shared axis), lateral, top level (fade through), enter/exit, skeleton loaders. Transitions still use the legacy easing/duration system per M3 docs; keep transitions purposeful (container transform for card→detail, lateral for peer switching, fade-through for top-level destinations).

### 7. Reduced-motion fallback (required)
- Compose observes the system animator duration scale (`Settings.Global.ANIMATOR_DURATION_SCALE`, changed by **Accessibility → Remove animations**) and injects it as `MotionDurationScale`; when `scaleFactor == 0`, motion finishes in the next frame callback. Duration-based Compose animations therefore collapse automatically.
- **Do not rely on that alone.** Spring/physics animations, raw frame loops, infinite transitions, and canvas/gesture animations may still move or loop. Rules:
  1. State changes (play/pause, selected, saved, running) must be visible in the **static frame** without motion.
  2. No essential information or confirmation conveyed only by animation.
  3. Avoid infinite decorative animation; if present, provide a setting/system check and stop it under reduced motion.
  4. For custom non-Compose animations use `ValueAnimator.areAnimatorsEnabled()` (API 26+); for custom frame loops check the animation scale/duration scale or skip them.
  5. In Compose UI tests you can inject a zero `MotionDurationScale` via `effectContext` to test the reduced-motion state.
  6. Keep gesture feedback; remove/shorten non-essential transitions rather than blocking interaction.
- JustForPixel ExpressiveLab observation: its press-scale tokens (standard 0.92, FAB 0.88, card 0.96) and bouncy/gentle spring helpers show a good tactile feel, but they do not handle reduced motion; translate the feel to theme motion specs and add the fallback above.

## Anti-examples

- Using `tween(300)`/`CubicBezierEasing` for every component animation in new M3 Expressive code instead of `MotionScheme` specs.
- Applying spatial springs (bounce/overshoot) to color or opacity (must use effects specs, no overshoot).
- Mixing random hardcoded springs with `MaterialTheme.motionScheme` across screens (inconsistent motion).
- Animating layout size with expensive `animateContentSize` loops or decorative infinite animations in lists.
- Motion that hides content or blocks interaction during transitions; motion longer than needed for tiny controls.
- Ignoring reduced motion; or assuming "Remove animations" turns off custom canvas/spring loops automatically.
- Using legacy web curve durations in Compose instead of spring specs.

## Verification checklist

- [ ] Theme sets an explicit `MotionScheme` (Expressive or Standard) and custom animations read `MaterialTheme.motionScheme`.
- [ ] Spatial vs effects chosen correctly; no overshoot on color/alpha.
- [ ] Transitions connect elements meaningfully; no gratuitous motion.
- [ ] With animator duration scale 0, all primary actions and state feedback still work; no infinite motion.
- [ ] Interrupting/retargeting animations looks natural (spring-based).
