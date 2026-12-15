# Elevation

Sources (read 2026-12-15):
- https://m3.material.io/styles/elevation/overview
- https://m3.material.io/styles/color/roles (surface container roles)
- https://developer.android.com/jetpack/androidx/releases/compose-material3

## Decisions

1. **Elevation is distance on the z-axis (dp), expressed through tokens/levels.** M3 prefers **tonal surface color** to communicate elevation; shadows are used only when needed for separation/protection against busy backgrounds or to prompt interaction.
2. **Keep a small number of levels.** Use M3 component defaults (cards, sheets, dialogs, menus, FABs, navigation bars) instead of custom elevations; avoid changing default elevation of M3 components.
3. **Layer with surface roles first.** Prefer `surface` for the base and `surfaceContainerLow/Low/Container/High/Highest` for raised regions; elevation tokens add tonal tint/behavior where components consume them.
4. **Shadows are optional and functional.** Use a shadow only to separate a floating element from content it overlaps (e.g. FAB/menu/sheet over scrolling content). Don't use drop shadows for every card.
5. **Dark/AMOLED caveat:** if a product disables tonal elevation (`LocalTonalElevationEnabled = false` in Material3) or forces black surfaces, add another separator (container tone, outline, divider) so layers remain distinguishable.
6. **Compose:** components already read elevation defaults (`Surface(tonalElevation = ...)`, `CardDefaults.cardElevation(...)`, `FloatingActionButtonDefaults.elevation(...)`, `NavigationBarDefaults`). Override only with a reason and test in light/dark.

## Anti-examples

- Every card given `shadowElevation = 4.dp` + border + tonal color ("elevation stacking").
- Using elevation to signal importance when color/typography/hierarchy should do it.
- Custom arbitrary dp elevation values not tied to M3 levels.
- Pure-black dark mode that removes all tonal separation while also removing outlines.
- Relying on shadow alone in high-contrast/low-vision contexts.
- Floating toolbar/FAB/snackbar overlapping content because bottom insets/padding were not accounted for (elevation is not a substitute for layout spacing).

## Verification checklist

- [ ] Components use default M3 elevation unless there is a documented reason.
- [ ] Raised elements are distinguishable by surface role/outline as well as shadow.
- [ ] No shadow abuse; overlays don't hide content.
- [ ] Dark and light themes both preserve layer hierarchy.
