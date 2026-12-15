# Typography & Type Scale

Sources (read 2026-12-15):
- https://m3.material.io/styles/typography/type-scale-tokens
- https://m3.material.io/styles/typography/applying-type
- https://developer.android.com/jetpack/androidx/releases/compose-material3 (1.5.0 / 1.6.0-alpha02 letterSpacing fixes)
- https://m3.material.io/foundations/writing/text-resizing

## Decisions

1. **Use the M3 type scale:** 15 baseline styles + 15 emphasized styles across five roles × three sizes (display, headline, title, body, label).
2. **Role intent:**
   - Display: largest, short important text or numerals (best on larger screens or hero moments).
   - Headline: short, high-emphasis text on smaller screens / key passages.
   - Title: medium-emphasis section/item titles.
   - Body: long-form readable content.
   - Label: controls, chips, buttons, navigation labels (shorter text).
3. **Baseline scale tokens (sp / weight / letter spacing):**

| Style | Size | Line height | Weight | Tracking |
|---|---|---|---|---|
| displayLarge | 57 | 64 | Regular 400 | -0.25 |
| displayMedium | 45 | 52 | Regular 400 | 0 |
| displaySmall | 36 | 44 | Regular 400 | 0 |
| headlineLarge | 32 | 40 | Regular 400 | 0 |
| headlineMedium | 28 | 36 | Regular 400 | 0 |
| headlineSmall | 24 | 32 | Regular 400 | 0 |
| titleLarge | 22 | 28 | Regular 400 | 0 |
| titleMedium | 16 | 24 | Medium 500 | 0.15 |
| titleSmall | 14 | 20 | Medium 500 | 0.1 |
| bodyLarge | 16 | 24 | Regular 400 | 0.5 |
| bodyMedium | 14 | 20 | Regular 400 | 0.25 |
| bodySmall | 12 | 16 | Regular 400 | 0.4 |
| labelLarge | 14 | 20 | Medium 500 | 0.1 |
| labelMedium | 12 | 16 | Medium 500 | 0.5 |
| labelSmall | 11 | 16 | Medium 500 | 0.5 |

4. **Emphasized styles** share the same sizes/line heights with heavier weights (Medium/Bold depending on style), added in M3 Expressive. Use them selectively for selected states, primary actions, headlines/editorial emphasis, badges, unread/active rows. Components do **not** use emphasized styles by default — swap the baseline token for the emphasized token where emphasis is intended (Compose 1.5+: `displayLargeEmphasized`, `titleMediumEmphasized`, etc.).
5. **Default font is Roboto**; M3 allows a brand typeface for display/headline and a plain typeface for body/label. Optional Google Sans Flex variable font: configure weight/width/roundness axes (`ROND`, `opsz` when supported). Bundling fonts requires their license notice (Google Sans Flex is OFL 1.1 — include `OFL.txt`; the old skill omitted it).
6. **Apply via `MaterialTheme.typography`**, e.g. `MaterialTheme.typography.titleMedium`, not raw `fontSize`/`fontFamily` overrides. When a component uses a default text style, let it unless overriding a documented token.
7. **Text resizing:** UIs must support at least **200%** text scaling. Text size and line height scale with fontScale; component padding/gaps stay constant at 1x. Avoid fixed-height text containers; allow wrap/scroll; test 200% in dark compact. Components without text (checkboxes, progress indicators) don't need to resize.
8. **Language height:** M3 scales line height by script height category (small base Latin/Cyrillic/Greek; medium ~7% for most scripts incl. CJK/Arabic/Devanagari/Vietnamese; large ~30%; extra-large for Nastaliq). Don't hardcode tight line heights that clip taller scripts.

Minimal Compose setup:

```kotlin
val base = Typography() // M3 defaults; override selected styles with token values
MaterialTheme(typography = base) { /* use MaterialTheme.typography.* */ }
```

## Anti-examples

- Using display/headline styles for paragraphs or dense list metadata.
- Using 11sp `labelSmall` for long labels or critical body text.
- Overriding every `Text` with custom `fontSize = 18.sp` and `fontFamily = ...`, breaking scale and large-font adaptation.
- Fixed row/dialog heights so 200% text clips or overlaps controls.
- Applying emphasized weights to everything, erasing hierarchy.
- Using Google Sans Flex without `ROND`/weight axes or without the OFL license notice.
- Language-specific tight line heights that clip Arabic/Telugu/Nastaliq.
- Using default M3 1.5.0 letterSpacing values without knowing the 1.6.0-alpha02 fixes (`displayLarge -0.25`, `titleMedium 0.15`, `bodyMedium 0.25`, `bodyLargeEmphasized 0.5`).

## Verification checklist

- [ ] Styles come from `MaterialTheme.typography`; hierarchy uses role/size contrast, not bold everywhere.
- [ ] At fontScale 2.0, text wraps/scrolls, no clipping/overlap, controls still reachable.
- [ ] Emphasized styles only on intentional emphasis/selection moments.
- [ ] Any bundled font has its license file and correct variable-font settings.
