# Spacing

Sources (read 2026-12-15):
- https://m3.material.io/styles/spacing/overview
- https://m3.material.io/styles/spacing/tokens
- https://m3.material.io/foundations/layout/understanding-layout/overview (layout overview)
- https://m3.material.io/foundations/layout/grids-spacing/density (48dp target note)
- https://m3.material.io/blog/whats-new-at-io26 (I/O 2026 8dp spacing system / spacing tokens)

## Decisions

1. **Base scale is 8dp:** `space100 = 8dp`. Prefer multiples of 8dp for layout spacing (`8, 16, 24, 32, 40, 48, 64, 96dp`) and section/page rhythm. M3's I/O 2026 spacing system exposes spacing tokens for margins, padding, and gaps so values can adapt to device type and density; when the project has spacing tokens, use them instead of scattered fixed `dp` values, and keep the 8dp rhythm otherwise.
2. **Nested units:** M3 also defines smaller values used by components/layouts: `2dp, 4dp, 6dp, 10dp`. Use them only for tight component internals (icon-label gaps, connected groups, slider/badge spacing), not general page spacing.
3. **Three categories:**
   - **Padding:** space inside a container/component (leading, trailing, top, bottom).
   - **Gap:** space between sibling elements (horizontal/vertical, grid gap).
   - **Margin:** space outside an element / page margins. Prefer padding and gaps on the parent; use margins mainly in layouts.
4. **Page margins & widths:** use consistent layout margins (common phone margin is 16dp; canonical layouts define per-breakpoint values). On wide windows, constrain reading width or switch to multiple panes instead of only adding margins.
5. **Insets once:** consume `Scaffold`/`WindowInsets` padding exactly once. Don't add status-bar padding manually on top of `Scaffold` content padding; don't double apply navigation-bar insets.
6. **Floating overlays:** reserve bottom content padding equal to the floating toolbar/FAB/nav bar height + inset + breathing room via layout measurements or a documented value. A fixed `150dp` is an Essentials-specific choice, not universal; compute/verify per layout and test scroll-to-end reachability.
7. **Density vs targets:** denser lists may reduce padding, but interactive targets must stay at least **48×48dp** (use larger touch bounds if visuals are smaller).
8. **Consistent rhythm communicates grouping:** closer spacing = related; larger gap/section header = new group. Don't use identical gaps between all elements.

## Anti-examples

- Mixing arbitrary values (`13dp`, `17dp`, `21dp`) with no system; breaks alignment and rhythm.
- Applying margins to every child instead of parent padding/gap.
- Double insets: `Scaffold` padding plus per-screen `statusBarsPadding()`/`navigationBarsPadding()`.
- Hardcoded bottom padding (e.g., 150dp) with no toolbar, or missing padding so content hides behind a floating toolbar/FAB.
- Stretching rows edge-to-edge across a 1280dp window with a 1000dp-wide switch/label pair.
- Compressing padding below 48dp touch targets to fit more list rows.
- Using spacing alone to separate tiny dense items without dividers/containers when scanning suffers.

## Verification checklist

- [ ] Spacing values come from the 8dp scale (or documented 2/4/6/10 nested units).
- [ ] Section grouping is visible; alignment consistent across rows/cards.
- [ ] Insets applied once; last scroll item fully visible above floating elements.
- [ ] All touch targets ≥48dp at 1x and 2x font scale.
- [ ] Wide layouts use constrained width/panes, not stretched rows.
