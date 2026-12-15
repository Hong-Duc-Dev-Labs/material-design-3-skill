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

- Hero area: artwork poster ≈ 508×518dp on compact (~44% of the 1188dp viewport height) and 436×474dp on wide; stays under 50% of the viewport.
- Density: 1 hero + 1 title block + transport dock; queue list is dense/scrollable.
- Shape contrast: asymmetric artwork corners (`46/18dp` compact, `48/20dp` wide) plus a rotated `secondaryContainer` underlay vs pills and the circular play button (`full`) → delta ≥ 20dp.
- Typography jump: serif italic track title 40–46sp and 34sp album-cover type vs 12–16sp labels/body ≈ 2.8–3.5×.
- Surfaces: warm paper `surface`/`surfaceContainerLow`, peach `secondaryContainer` underlay, ink `inverseSurface` transport card, lime `tertiaryContainer` controls, and a 66% black artwork scrim; palette roles keyed per track (simulated content-derived seed with light/dark pairs in `GlowTheme.kt`). WCAG 2.1 relative-luminance ratios computed from the palette hex values: light — title `onSurface/surface` 16.19:1, artist `onSurfaceVariant/surface` 7.71:1, `onPrimary/primary` 10.00:1, secondary chip 12.88:1, tertiary chip 13.56:1, dock labels 14.20:1, play accent 13.56:1; dark — 14.59:1, 11.06:1, 7.91:1, 6.17:1, 6.59:1, 12.79:1, 9.38:1. White artwork type sits on scrims: artist label over 18% black gives 16.29–19.28:1 and album title over 66% black gives 10.97–12.89:1 across the four artworks. `check_contrast.py` asserts every pair.
- Motion: `MotionScheme.expressive()`; play button size uses `fastSpatialSpec()`; reduced motion → `snap()` via system animator scale.

## States / motion / verification

- **States:** paused/playing (icon + stateDescription + "Playing/Paused" queue label), liked/unliked (filled/outline icon + stateDescription), shuffle on/off, repeat off/all/one (icon + label), current track in queue, queue sheet open/closed, seek slider with value description.
- **Verification:** `assembleDebug`, `testDebugUnitTest` (3 unit tests); `python evals/preview/now-playing/check_contrast.py` verifies all recorded WCAG ratios (≥4.5:1, exits non-zero on failure); screenshots compact light, compact dark 200%, wide 1280×800 from emulator (`evidence/preview/`); README banner composed from the compact-light and wide-light captures (`md3-design/assets/preview/glow-hero.png`); 200% text scroll + pinned dock via Scaffold bottomBar; semantics/testTags on play, seek, queue, like, shuffle, repeat; no external assets/fonts.
