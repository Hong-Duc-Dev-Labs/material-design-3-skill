# Preview screen — design record (md3-design skill run)

Preview asset for `md3-design/README.md`, built by following the skill's own redesign/new-screen workflow. This folder is **not** part of the clean-session evidence chain (`evals/clean-session/`).

- **Brief:** commuter, one-handed on phone | primary action: play/pause + seek | priority: album/track identity → transport → queue/secondary actions | constraints: Material3 1.5.0 stable + Compose BOM 2026.08.00, compact light, compact dark at 200% text, wide 1280×800dp, no external images/fonts, reduced-motion fallback.
- **Tier:** `expressive_supported` (`inspect_project.py`: Material3 1.5.0, Compose BOM 2026.08.00).
- **Component audit before work:** `audit_components.py` → no restricted component usage.
- **Lookup used:** `cards`, `sliders`, `icon-buttons`, `floating-action-button`, `bottom-sheets`, `lists`, `navigation-rail`, `chips`, `button-groups` via `lookup_component.py --tier expressive_supported`.

## Options (distinctness check: hierarchy/interaction, not styling)

- **Option A — Album stage with pinned transport dock:** artwork hero → title/artist → pinned bottom dock with seek + transport; queue opens as a bottom sheet on compact, and sits beside the hero on wide with a navigation rail. Components: `cards`, `sliders`, `icon-buttons`, `floating-action-button`, `bottom-sheets`, `lists`, `navigation-rail`.
- **Option B — Library-first with mini player:** dense library/queue list first; small persistent mini-player dock; expanding opens now-playing sheet. Components: `lists`, `tabs`, `chips`, `bottom-sheets`, `icon-buttons`.
- **Option C — Poster split:** centered album cover with a giant circular play button overlaid on the artwork, title/controls in a sheet below. Components: `cards`, `floating-action-button`, `sliders`, `lists`.

## Selection

- **Selected:** Option A. Album/track identity leads, the main action stays in the thumb zone, and wide becomes a real two-pane layout (hero + control/queue pane) with navigation rail instead of a stretched phone column.
- **Rejected B:** library-first makes the preview about browsing, not the now-playing hero; transport is visually secondary.
- **Rejected C:** the overlaid play button competes with the album art and has no natural wide two-pane split; seek is buried below the fold.

## Expressive level

**L4 — High-Impact / Hero Expressive (hero region only; queue list stays L1–L2):**

- Hero area: artwork square ≈ 340–448dp / compact viewport 892dp ≈ 38% (within 35–50%, never >50%).
- Density: 1 hero + 1 title block + transport dock; queue list is dense/scrollable.
- Shape contrast: card/artwork `32–36dp` vs pills/FAB circle (`full`) → delta ≥ 20dp.
- Typography jump: `displaySmall` 36sp title / `displayLarge` 57sp artwork monogram vs 14–16sp body ≈ 2.25–3.6×.
- Surfaces: `surface`, `surfaceContainerLow`, `surfaceContainerHigh`, hero artwork gradient + bottom scrim; palette roles keyed per track (simulated content-derived seed with light/dark pairs in `GlowTheme.kt`). WCAG 2.1 relative-luminance ratios computed from the palette hex values: light — title `onSurface/surface` 16.30:1, artist `onSurfaceVariant/surface` 8.88:1, `onPrimary/primary` 7.25:1, secondary chip 13.27:1, tertiary chip 13.29:1, dock labels 7.63:1; dark — 14.33:1, 10.87:1, 8.11:1, 6.55:1, 7.27:1, 8.45:1. Artwork scrim alone (34% black) gives white-on-bottom ratios 5.82:1 (Midnight Drive), 4.62:1 (Paper Moon), 4.50:1 (Glass Cities), 6.14:1 (Slow Signal). The monogram sits in a 60% black rounded badge, raising it to 13.44–15.09:1 over the scrimmed artwork and 5.74:1 even over a white worst-case background.
- Motion: `MotionScheme.expressive()`; play button size uses `fastSpatialSpec()`; reduced motion → `snap()` via system animator scale.

## States / motion / verification

- **States:** paused/playing (icon + stateDescription + "Playing/Paused" queue label), liked/unliked (filled/outline icon + stateDescription), shuffle on/off, repeat off/all/one (icon + label), current track in queue, queue sheet open/closed, seek slider with value description.
- **Verification:** `assembleDebug`, `testDebugUnitTest` (3 unit tests); `python evals/preview/now-playing/check_contrast.py` verifies all recorded WCAG ratios (≥4.5:1, exits non-zero on failure); screenshots compact light, compact dark 200%, wide 1280×800 from emulator (`evidence/preview/`); 200% text scroll + pinned dock via Scaffold bottomBar; semantics/testTags on play, seek, queue, like, shuffle, repeat; no external assets/fonts.
