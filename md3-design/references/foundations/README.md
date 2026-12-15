# Material 3 Foundations — Reference Index

Load **only the topic files needed for the current task**. Each file is self-contained: decisions, anti-examples, sources, and minimal Compose notes. Keep context small; do not read all files at once.

| Topic | File | Read when |
|---|---|---|
| Color roles & dynamic color | [color.md](color.md) | Choosing colors/surfaces, dark theme, dynamic color fallback, contrast |
| Typography | [typography.md](typography.md) | Picking text styles, font family, emphasized styles, large-text behavior |
| Shape | [shape.md](shape.md) | Choosing corner radii, shape morph, nested corners |
| Elevation | [elevation.md](elevation.md) | Deciding tonal vs shadow elevation, surface layering |
| Spacing | [spacing.md](spacing.md) | Padding/gaps/margins, density, insets, layout rhythm |
| Motion | [motion.md](motion.md) | Expressive/standard motion schemes, spatial vs effects springs, reduced motion |
| Accessibility | [accessibility.md](accessibility.md) | Semantics, contrast, touch targets, 200% text, focus |
| Adaptive layout | [adaptive.md](adaptive.md) | Compact vs medium/expanded/wide layouts, panes, navigation |

## Source baseline

- Material Design 3 (`https://m3.material.io/`), read 2026-12-15; full inventory in `evidence/baseline/m3-components-inventory.md`.
- AndroidX Compose Material3 **1.5.0 stable** (2026; `MotionScheme`, Expressive components stable) and 1.6.0-alpha02 release notes.
- Reference audits in `../inspiration/` (e.g. `JustForPixel-ExpressiveLab` for motion, `Expressive Clock`, `Essentials`, `M3E Canvas`).

## Rules that apply across topics

1. Use `MaterialTheme` tokens (`colorScheme`, `typography`, `shapes`, `motionScheme`) before inventing values.
2. Design for **compact light**, **compact dark at 200% font**, and **wide window**; verify on device/emulator with text evidence.
3. If an API or page is unavailable/unverified, state it rather than guessing.
4. Never copy third-party code or assets without a verified license (see `../inspiration/README.md`).
