# JustForPixel ExpressiveLab (mohdamaan1)

- Repo: https://github.com/mohdamaan1/JustForPixel-ExpressiveLab
- Audited commit: `59d4edd59889ce290ad8008126b705e3b3ab5734` (2026-09-09)
- License: **unverified** — no LICENSE file in the repository; GitHub API reports no license, while the README displays an MIT badge. Treat as unlicensed: links only, do not copy code, fonts, or assets.

## What it contains

An Android Compose library module (`expressivelab/`) plus a showcase app. Relevant paths at the audited commit:

- `expressivelab/src/main/java/com/ermohdamaan/justforpixel/justforpixelexpressivelab/core/theme/TactileMotionTokens.kt`
- `expressivelab/.../core/components/buttons/ExpressivePushButton.kt`
- `expressivelab/.../core/components/sliders/ExpressiveWavySlider.kt`
- `expressivelab/.../core/components/shapes/ExpressiveShapes.kt`
- `expressivelab/.../core/components/progress/ExpressiveShapeMorphLoadingIndicator.kt`
- `app/.../app/ui/screens/{ExpressiveShowcaseScreen,MorphingButtonDetailScreen,ElasticPushControlsDetailScreen,...}.kt`
- `app/.../app/ui/theme/{Theme.kt,Type.kt}`

Build context: Kotlin 2.2.10, Compose BOM `2026.02.01`, `material3 1.5.0-alpha22`, compileSdk 37, minSdk 24.

## Observed motion and tactile patterns (ideas only)

- Press scale tokens: standard button ~0.92, FAB ~0.88, card ~0.96 — tactile compress feedback before a spring settle.
- Two named spring helpers:
  - “bouncy”: medium bounce, low stiffness (playful, elastic for buttons/controls).
  - “gentle”: no bounce, medium stiffness (structural/layout movement without overshoot).
- Uses Compose `MotionScheme.expressive()` (`defaultSpatialSpec`, `fastEffectsSpec`) in library components, but mixes in hardcoded `spring(...)` calls in some demo screens — prefer the theme motion scheme consistently for production.
- Haptic tap uses a light `HapticFeedbackType` and pairs with visual scale; haptics should be gated by user preference.
- Custom organic/squircle shapes, wavy sliders, shape-morph loading, segmented toggles, elastic push controls.

## Limitations and cautions

- Component playground, not product flows; no adaptive/wide-window layout found; no reduced-motion handling found; only default example tests.
- Pinned to an alpha Material3; APIs moved before stable 1.5.0 (e.g. top-level SplitButton removed, LoadingIndicator gradients still experimental).
- Custom springs bypass M3 Expressive spring tokens unless intentionally customized.

## Takeaway for the skill

Use it to illustrate **how expressive press/morph motion feels**, then map decisions to official M3 motion tokens in [`../foundations/motion.md`](../foundations/motion.md). Do not reuse its code or fonts without a verified license.
