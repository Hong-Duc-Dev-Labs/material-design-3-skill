# Internal Expressive Levels (L1–L4)

Use these four internal levels to make M3 Expressive decisions concrete. They are **measurable structural parameters**, not aesthetic adjectives. Pick the lowest level that fits the product role; escalate only when the primary content is short and benefits from a hero treatment. All numbers are for the 412×892dp compact reference; on wide windows preserve the intent (convert vertical hero to side-by-side, never stretch a phone column).

## Level table

| Parameter | L1 Utilitarian / Calm | L2 Functional / Focused | L3 Expressive / Balanced | L4 High-Impact / Hero Expressive |
|---|---|---|---|---|
| **Product role** | Dense tools, settings, file browsing, forms, data tables | Everyday utilities, dashboards, productivity, clock, communication | Media, weather, gallery, onboarding, identity-rich primary screens | Single-purpose hero moments: now playing, big timer/stopwatch, current weather, hero onboarding, immersion gallery |
| **Hero area** (compact viewport height) | 0–10% (0–90dp) or none | 10–22% (90–200dp) | 22–35% (200–320dp) | 35–50% (320–450dp); never >50% so content and primary action stay visible |
| **Information density** | High: ≥7 list rows visible; 8dp base grid; 16dp section gap; rows 56–72dp | Medium: 5–7 rows/sections; 16–24dp section gap | Medium-low: 3–5 rows/sections; 24–32dp section gap | Low: 1–3 primary controls per region; secondary content scrolls below the hero |
| **Shape contrast** (M3 corner tokens) | 1–2 steps, small radii (`extraSmall` 4dp / `small` 8dp / `medium` 12dp); no custom shapes | 2–3 steps, e.g. `small` 8dp → `large` 16dp; pills/full for primary buttons only | 3–4 steps, `small` 8dp → `extraLarge` 28dp; hero control vs list control differ by ≥16dp; connected groups allowed | 3+ steps or `full`/circle/pill + `extraLarge` 28–48dp; hero vs list shape delta ≥20dp; experimental `MaterialShapes` only with opt-in and only on hero |
| **Typography scale jump** (hero vs body) | ≤1.5×: `titleLarge` 22sp or smaller vs `bodyLarge`/`bodyMedium` 14–16sp | 1.6–2.2×: `headlineLarge` 32–36sp or `displaySmall` 36sp vs 14–16sp body | 2.0–3.0×: `displayMedium` 45sp or `displaySmall` 36sp vs 14–16sp body; emphasized styles only for selected/primary | ≥3.0×: `displayLarge` 57sp or `displayMedium` 45sp vs 14–16sp body; only for short numerals/hero titles, never sentences or labels |
| **Elevation / tonal separation** | 1–2 surface roles (`surface`, `surfaceContainerLow`); tonal separation + dividers/`outlineVariant`; no decorative shadows | 2–3 container roles; tonal layering + outline/divider; shadow only on floating/overlay elements | 3–4 roles (`surface`, `surfaceContainerLow`, `surfaceContainer`, `surfaceContainerHigh`); selective shadow under floating/hero; content-tinted container only with ≥4.5:1 text contrast | 4–5 roles with a distinct hero container (`primaryContainer`/`tertiaryContainer` or content-tinted surface) plus layered list surfaces; verify contrast in light/dark and dynamic color ON/OFF |
| **Motion tier** | Standard scheme; fast/default effects for color/alpha; spatial only for essential feedback with minimal overshoot (damping ≥0.9); no shape morph | Standard or subtle Expressive; fast/default spatial for state changes; fast/default effects; selective shape morph on selection | Expressive scheme; spatial default/fast with bounce for hero/state transitions and shape morph; effects for color/alpha; transitions purposeful and interruptible | Expressive scheme; slow/default spatial for hero/container transforms, fast spatial for controls and shape morph, effects for color/alpha; reduced-motion path mandatory |

## Level selection rules

1. **Start low.** Choose L1 for settings, files, dense lists, forms, and data tables. Choose L2 for most utility apps. Choose L3 when a media/content hero is part of the core value. Reserve L4 for a single hero area with short content.
2. **Never put L4 on dense content.** A long list of settings rows, file metadata, or forecast rows stays at L1–L2; only the hero region inside a screen may use a higher treatment.
3. **Measure, don't vibe.** Verify the chosen level by measuring compact hero height ÷ viewport height, counting visible rows/sections, comparing corner-token deltas, comparing hero vs body type style ratio, counting surface container roles, and checking the motion scheme/spec calls in code.
4. **Adapt without changing intent.** At 200% text scale, hero height becomes a minimum (never a fixed height that clips); text wraps or scrolls. On wide windows, turn a vertical hero into a side-by-side region or constrained column (for example ≤720dp reading width) instead of stretching.
5. **Content-tinted surfaces need proof.** If a hero uses album/weather/content color, verify text/icon contrast ≥4.5:1 for body text and ≥3:1 for large text/graphics in light, dark, and dynamic color OFF.

## M3 Expressive motion rules

### Spec selection

| Property being animated | Spec type | Rule |
|---|---|---|
| Position, translation, rotation, bounds, size, corner radius, shape morph | Spatial (`*SpatialSpec`) | Springs may overshoot/bounce; choose fast/default/slow by travel distance |
| Color, alpha/opacity, elevation/tonal change | Effects (`*EffectsSpec`) | Damping must be 1.0 — **no bounce/overshoot on color or alpha** |
| Screen-to-screen transitions | Transition pattern + legacy easing/duration where documented | Use container transform, shared axis, lateral, fade-through, enter/exit, or skeleton purposefully; connect meaningfully, never gratuitously |
| Press/select feel | Spatial fast (shape/size) + effects fast (color) | Keep tactile feedback; use the same theme motion scheme across the app |

In Compose Material3 1.5.0+, read specs from `MaterialTheme.motionScheme`:

```kotlin
val motion = MaterialTheme.motionScheme
val size by animateDpAsState(target, motion.defaultSpatialSpec(), label = "size")
val color by animateColorAsState(targetColor, motion.fastEffectsSpec(), label = "color")
```

For `baseline_only` projects without `motionScheme`, use explicit springs from [api-compatibility.md](../platforms/api-compatibility.md) (for example fast spatial `spring(dampingRatio = 0.6f, stiffness = 800f)`, fast effects `spring(dampingRatio = 1.0f, stiffness = 3800f)`). Never mix ad-hoc `tween` values with theme specs on the same screen without a documented reason.

### Mandatory behavioral guarantees

1. **No blocking decoration.** Decorative animation must never block touches, delay the primary action, or repeat indefinitely as an obstacle. Essential state must not depend on animation.
2. **Static-frame equivalence.** With system animator duration scale 0 (`ANIMATOR_DURATION_SCALE == 0` / Accessibility → Remove animations), every state change (playing/paused, saved, selected, running, expanded) must still be visible in a static frame with icon, label, shape, or state description. No content may disappear.
3. **Reduced-motion fallback.** Compose duration animations collapse automatically when the system scale is 0, but do not rely on that alone: springs, raw frame loops, infinite transitions, canvas gestures, and custom `ValueAnimator`s may still move. Stop infinite loops, gate custom animations (`ValueAnimator.areAnimatorsEnabled()` on API 26+ or check duration scale), keep gesture feedback, and remove/shorten non-essential transitions. In Compose UI tests, inject a zero `MotionDurationScale` via `effectContext` to verify.
4. **Focus preservation.** Dialogs, sheets, menus, and animated state changes must preserve focus on the triggering control, move focus to the first meaningful target when an overlay opens, trap focus inside it, and restore focus on dismiss. Animations must not steal focus or drop keyboard/D-pad visibility.
5. **Long text and localization.** Do not animate measured text widths or fixed text heights. Allow wrapping/ellipsis per content type, keep controls reachable at 200% font scale, and ensure longer localized strings (including Vietnamese with diacritics and other scripts with taller line heights) do not clip, overlap, or push controls off-screen.
6. **Interruptible.** Prefer springs that retarget naturally when a user interrupts or rapidly toggles; avoid stacking concurrent tween/spring animations that fight over the same property.

See also [motion.md](../foundations/motion.md) for the full source notes and token values, and [api-compatibility.md](../platforms/api-compatibility.md) for version branches.

## Verification checklist

- [ ] Level recorded (L1–L4) and matches product role; dense screens are not L4.
- [ ] Hero proportion, density, shape range, type ratio, and surface roles match the level table.
- [ ] Spatial specs used only for position/size/shape; effects specs used for color/alpha/elevation with no bounce.
- [ ] No decorative animation blocks interaction or conveys essential state alone.
- [ ] Reduced-motion pass (`ANIMATOR_DURATION_SCALE == 0`) keeps all primary tasks usable and state visible.
- [ ] Focus order and focus restoration verified for dialogs/sheets/menus.
- [ ] 200% text scale and long/localized text do not clip or overlap during or after animation.
