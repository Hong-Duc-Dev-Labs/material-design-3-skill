# Color Roles, Dynamic Color & Fallback

Sources (read 2026-12-15):
- https://m3.material.io/styles/color/roles
- https://m3.material.io/styles/color/system/overview
- https://m3.material.io/styles/color/dynamic-color/overview (→ `/styles/color/dynamic/choosing-a-source`)
- https://m3.material.io/foundations/designing/color-contrast

## Decisions

1. **Map every color to a role, not a hex value.** M3 defines 26 standard roles in six groups: primary, secondary, tertiary, error, surface, outline, plus add-on roles (inverse, fixed accents, extra surface containers). Compose exposes them as `MaterialTheme.colorScheme.<role>`.
2. **Use intended pairs only.** Text/icons use `on*` against their paired parent (`onPrimary` on `primary`, `onSurface` on `surface`/surface containers). `*Container` roles are **fills** for components (buttons, cards, badges), not text/icon colors. `onSurfaceVariant` is lower-emphasis text on surfaces.
3. **Role emphasis:**
   - `primary` / `primaryContainer`: most important actions and active states (FAB, high-emphasis button, selected state).
   - `secondary` / `secondaryContainer`: less prominent elements (filter chips, tonal buttons, selected nav icon).
   - `tertiary` / `tertiaryContainer`: contrasting accents for small attention moments (badges, input accents).
   - `error` / `errorContainer`: error states; **error stays static in dynamic schemes** (still adapts light/dark).
4. **Surfaces create hierarchy.** `surface` for backgrounds; `surfaceContainerLowest/Low/Container/High/Highest` for cards, sheets, navigation areas, dialogs. Keep the same layout region on the same role across breakpoints. `surfaceContainer` is the default container; extra containers help larger/nested layouts.
5. **Outline rules:** `outline` for important boundaries (text field border, focusable container edge) providing 3:1 contrast; `outlineVariant` for decorative dividers/less prominent boundaries. Don't use `outline` for dividers or `outlineVariant` for boundaries that must carry 3:1 contrast on their own.
6. **Dynamic color:**
   - Baseline static scheme (`lightColorScheme()`/`darkColorScheme()`) is the default; dynamic color is optional personalization.
   - **User-generated** (wallpaper) is best for personalization and showcasing Material features.
   - **Content-based** (album art, book cover) fits media/content apps, best for contained elements adjacent to the source image (e.g. now-playing hero), not necessarily the whole app chrome. Practical workflow (verified pattern from bunpod, ideas only): downscale the artwork (~112px), extract a seed with material-color-utilities quantization/score (`QuantizerCelebi` + `Score`, or Android Palette), derive a content-variant scheme from that seed (`SchemeContent` / `ColorScheme.fromSeed(seed, brightness, dynamicSchemeVariant = content)`), and cache the seed per item. Show a neutral/monochrome fallback while extraction is pending or fails. Tint only the content-adjacent hero/dock; animate a scheme change with an **effects** spec (`snap()` under reduced motion); verify text/icon contrast in light, dark, and dynamic OFF.
   - Multiple sources are possible but require more design control.
   - Android: dynamic schemes require API 31+ (`Build.VERSION_CODES.S`): `dynamicLightColorScheme(context)` / `dynamicDarkColorScheme(context)`.
7. **Fallback below API 31 or dynamic OFF:** use a static baseline scheme with a chosen seed color (`lightColorScheme(primary = ...)` / `darkColorScheme(...)`), keeping the same role semantics. Never crash or fall back to unstyled defaults.
8. **Contrast levels:** M3 supports standard / medium / high contrast token sets; if dynamic color provides contrast control, keep custom components on role pairs so they adapt. Minimum contrast targets: **4.5:1** small text, **3:1** large text (≥14pt bold / ≥18pt regular) and graphics; clustered containers need 3:1 against background; standalone prominent components (e.g. FAB) are exempt from the container/background 3:1 rule. Disabled states are exempt.
9. **Dark theme:** use dark surface roles, not pure black by default. If a product offers OLED/pitch-black, test that containers remain distinguishable via tonal/outline hierarchy; M3's baseline dark theme uses elevated surface tones.
10. **State must not rely on color alone.** Pair selection/error/like with icon, label, shape, or state description.

Minimal Compose fallback pattern:

```kotlin
val scheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    dark -> darkColorScheme(primary = seed, secondary = seedSecondary, tertiary = seedTertiary)
    else -> lightColorScheme(primary = seed, secondary = seedSecondary, tertiary = seedTertiary)
}
MaterialTheme(colorScheme = scheme) { /* content */ }
```

## Anti-examples

- Putting `onPrimary` text on `primaryContainer`, or using `primaryContainer` as text color against `surface`.
- Using `onSurface` and `onSurfaceVariant` interchangeably for emphasis; using body text on an unfilled container.
- Mapping semantic error to a dynamic accent; changing role meaning when the wallpaper changes.
- Using `outlineVariant` for focus rings, text-field borders, or boundaries that must be visible at 3:1.
- Hardcoding colors from one palette (`Color(0xFF6750A4)`) inside screens instead of roles; the UI breaks in dark mode/high contrast.
- White text over an arbitrary gradient/album color without checking 4.5:1/3:1 contrast.
- Pitch-black cards all set to `#000000` with no outline/tonal separation, so groups disappear.
- Dynamic color only, with a broken/low-contrast static fallback on API < 31.
- Color-only selection/error state (e.g. red without icon/label/state description).

## Verification checklist

- [ ] All screen colors come from `colorScheme` roles (or documented brand roles mapped to roles).
- [ ] Light, dark, dynamic ON, dynamic OFF, and high-contrast checks pass contrast ratios.
- [ ] Surface containers still distinguish groups in dark/OLED mode.
- [ ] Selected/error/disabled states have non-color cues and semantics.
