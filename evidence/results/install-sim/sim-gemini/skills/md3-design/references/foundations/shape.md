# Shape & Corner Radius Scale

Sources (read 2026-12-15):
- https://m3.material.io/styles/shape/corner-radius-scale
- https://m3.material.io/styles/shape/overview (→ `/styles/shape/overview-principles`)
- https://m3.material.io/styles/shape/shape-scale-tokens (→ `/styles/shape/shape-morph`)
- AndroidX Compose Material3 1.5.0 / 1.6.0-alpha02 release notes

## Decisions

1. **Use the 10-step M3 corner scale** (roundedness-based, not component-size-based):

| Token | Radius |
|---|---|
| None | 0dp |
| Extra small | 4dp |
| Small | 8dp |
| Medium | 12dp |
| Large | 16dp |
| Large increased | 20dp |
| Extra large | 28dp |
| Extra large increased | 32dp |
| Extra extra large | 48dp |
| Full | fully rounded (capsule/circle) |

2. **Apply by component intent, through `MaterialTheme.shapes` tokens** (`extraSmall`, `small`, `medium`, `large`, `extraLarge`, plus size-increased tokens in newer Material3). Buttons are typically mapped to full/rounded shapes; cards/sheets use medium/large family; chips and small controls use smaller radii. The old skill's `4/12/16/20/28` override is an Essentials product choice, **not** the full M3 scale.
3. **Asymmetric shapes/inner corners:** compare closely grouped items (menus, split buttons, connected button groups); inner corners use individual corner tokens (e.g. outer 28dp, inner 8dp for connected runs). Keep relative radii consistent.
4. **Nested corners need optical roundness:** `outer radius - padding = inner radius`. Don't give a nested child the same radius as its parent.
5. **Shape morph / shape library:** M3 Expressive adds 35 shapes and morphing between shapes (loading indicator, connected button groups, pressed/selected buttons). Use morph to connect state/function, not as decoration. In Material3 1.5.0, `MaterialShapes` / `toShape` / `toPath` are **experimental** (`@OptIn(ExperimentalMaterial3ExpressiveApi::class)`, verified in the 1.5.0 AAR); shape morph uses the expressive motion scheme by default (can switch to standard). For custom morphs, `androidx.graphics.shapes` (`RoundedPolygon`, `Morph`, `androidx.graphics.shapes:1.0.1`, already a Material3 1.5.0 dependency) only morphs contiguous rounded polygons with cubic edges: it matches curves by proximity/feature mapping and splits curves when vertex counts differ, so do not expect clean interpolation between arbitrary `Path`s. Drive `Morph` progress with a spatial spring and show a static end shape under reduced motion. (bunpod implements the same algorithm for Flutter — reference for behavior, not Compose code.)
6. **Custom shapes are for emphasis:** use them sparingly on hero/visual elements; avoid unconventional shapes on text-heavy or information-dense containers.
7. **Cut vs rounded:** cut corners clip content more; add padding in dense components if using cut shapes. Avoid large/full radii on information-dense cards.

Minimal Compose notes:

```kotlin
// Prefer theme tokens
Surface(shape = MaterialTheme.shapes.large) { /* ... */ }
// Experimental expressive library shapes (opt-in, 1.5+)
// MaterialShapes.Cookie9Sided.toShape()
```

## Anti-examples

- Applying 24dp cards + 4dp inner items + 2dp gaps to every screen regardless of task (Essentials clone fingerprint, not M3 default).
- Using the same radius for a card and the image inside it (no optical roundness).
- Giant full-round cards for dense file lists or long settings forms.
- Using abstract library shapes behind paragraphs of text.
- Remapping all component shapes to one custom radius; breaks hierarchy and accessibility of boundaries.
- Inconsistent outer/inner radius in connected button groups or split buttons.
- Treating `MaterialShapes` as stable API without experimental opt-in/version check (`MaterialShapes` still needs `@OptIn(ExperimentalMaterial3ExpressiveApi::class)` in 1.5.0).
- Morphing arbitrary `Path`s/shapes with mismatched structure and expecting a clean transition; use `RoundedPolygon` + `Morph`.

## Verification checklist

- [ ] Corner radii trace to the 10-step scale or a documented product override.
- [ ] Nested radii follow outer − padding = inner.
- [ ] Shapes support hierarchy; dense content is not over-rounded.
- [ ] Shape-morph animations are purposeful and reduced-motion safe.
