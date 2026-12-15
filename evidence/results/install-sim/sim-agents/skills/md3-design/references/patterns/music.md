# Music / Media Playback Patterns

Default role: browse a small local library and control playback quickly, usually one-handed. The transport control is the visual anchor; the queue is dense and scannable. Recommended expressive level: **L3–L4 for Now Playing**, **L1–L2 for queue/library lists**.

## Approach A — Now Playing hero + thumb-zone transport (L3/L4)

- **Hierarchy:** artwork hero (≈30–40% of compact height) → track title/artist → progress slider → transport row → like/queue secondary actions.
- **Interaction:** single screen with large play/pause in the bottom thumb zone; queue and playlists open as a `bottom-sheets` sheet on compact, or as a persistent side pane on wide.
- **Compact:** artwork/title top, scrollable content laid out **above** the docked progress/transport bar (use `Scaffold(bottomBar = ...)` or bottom content padding equal to the dock's measured height; at 200% text the dock wraps and grows, so the whole track title/artist stays visible when scrolled); secondary actions beside transport; sheet scrolls independently.
- **Wide (1280×800):** `navigation-rail` + now-playing pane and queue pane side by side (two-pane, not a stretched phone column).
- **Components:** `cards` (artwork/hero container), `sliders`, `icon-buttons`, `floating-action-button`, `lists`, `bottom-sheets`, `tabs`, `navigation-rail`, `navigation-bar`, `app-bars`.
- **Fit:** primary playback app where track identity and transport are the core value.

## Approach B — Library-first with persistent mini transport (L2)

- **Hierarchy:** search/tabs or playlist headings → dense queue/library `lists` → persistent mini-player bar at the bottom (track title + play/pause + next).
- **Interaction:** browsing is primary; tapping a track updates the mini player; expanding the mini player opens a now-playing detail screen/sheet with container transform. Play/pause is always one tap away in the dock.
- **Compact:** library/queue list scrolls under a fixed mini transport bar; expanded now-playing uses a large artwork header but stays below L4 hero proportions.
- **Wide:** list pane + now-playing detail pane, with the mini transport bar only in single-pane/compact states.
- **Components:** `lists`, `cards`, `app-bars`, `icon-buttons`, `floating-action-button`, `sliders`, `bottom-sheets`, `tabs`, `chips` (playlist filters), `navigation-bar`, `navigation-rail`.
- **Fit:** library-heavy or playlist-first experiences.

## Component notes

- **Play/pause:** use `floating-action-button` or prominent `icon-buttons` with `contentDescription` and a visible playing/paused cue (icon + label/state description), never color alone.
- **Player control cluster:** give Play/Pause the largest square target in the thumb zone, and group skip back/forward (typically ±10–30s for podcasts, previous/next for music), like, and queue into a balanced square 2×2 cluster of equal cells. Keep at most 4–5 primary controls visible; put secondary actions (chapters/transcript/show notes, playback speed, sleep timer, download/share) in a sheet or secondary rows with text labels, not extra tiny icon buttons (pattern observed in bunpod, ideas only).
- **Content-derived color:** for media apps, derive a per-track/show seed from artwork, build a content-variant scheme, keep a neutral/monochrome fallback while loading or on failure, cache the seed, tint only hero/dock surfaces, animate scheme changes with an effects spec (`snap()` under reduced motion), and verify text/icon contrast (see [color.md](../foundations/color.md) decision 6).
- **Progress/seek:** use `sliders` with value range and state description exposed to accessibility services.
- **Queue:** use dense `lists`, not a grid of identical `cards`; keep track title, artist, and duration scannable.
- **Like/shuffle/repeat:** `icon-buttons` with toggle semantics and visible on/off state.
- **Playlists entry:** `tabs`, `chips`, or a `bottom-sheets` list rather than buried overflow.
- **Version branches:** `loading-indicator` is Expressive-only (`progress-indicators` on baseline); if segmented controls are used for queue filters, `button-groups` on Expressive vs `segmented-buttons` on baseline; wide navigation uses `navigation-rail` on Expressive vs `navigation-drawer` on baseline.
- **Wide layout:** split now-playing and queue into panes; do not center a narrow phone column in empty space.

## Anti-patterns

- Burying Play/Pause in an overflow menu or behind a queue screen.
- Rendering the queue as a grid of identical settings-like cards.
- Showing playback state only by tint color.
- Applying L4 hero proportions to the queue/library list.
- A slider with no accessible value/range semantics.
- Stretching the compact transport row across a 1280dp window or hiding content behind the navigation bar.
- A fixed transport dock that overlays track title/artist at 200% font scale because the scrollable content has no bottom inset for the growing dock.

## States

- Playback: paused, playing, buffering/loading (short wait), error/unavailable.
- Track: default, liked/unliked, long title/artist wrapping or ellipsis without pushing transport off-screen.
- Queue: current track, selected, disabled/unavailable; shuffle/repeat on/off.
- Controls: pressed, focused, disabled; reduced-motion equivalent states.

## Motion

- **Spatial:** play/pause icon shape/position morph and artwork scale/expansion (fast/default spatial springs); expand/collapse bottom sheet (default spatial); shared element from queue item to now playing.
- **Effects:** track title/artist/crossfade opacity, like tint, progress color (fast/default effects, no bounce).
- **Guardrails:** never animate essential playback state only through motion; progress updates must remain legible. With reduced motion (`ANIMATOR_DURATION_SCALE == 0`), show a static Playing/Paused icon/label, skip shared-element transforms, and keep slider/transport immediate. Long titles must not cause the transport row to jump during transitions.

## Verification

- [ ] Play/Pause toggles state and updates icon/label/state description; next/previous changes track.
- [ ] Seek slider exposes value range/state description; like toggle announces state.
- [ ] Compact dark at 200% text scale: transport and track info do not clip/overlap; targets ≥48dp.
- [ ] Content-derived color (if used): seed extraction has a neutral fallback, only content-adjacent surfaces are tinted, and text/icon contrast ≥4.5:1 / 3:1 in light, dark, and dynamic OFF.
- [ ] Wide layout uses rail + panes or side-by-side now playing/queue.
- [ ] Reduced-motion pass keeps all actions usable and state visible.
- [ ] Queue reads as a dense list; no generic settings-card template.
