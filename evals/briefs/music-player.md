# Brief B1 — Music Player (“Pulse”)

## Product purpose

A local music player for browsing a small library and controlling playback. The user wants to see what is playing, control transport quickly with one hand, and switch tracks from a queue without hunting through menus.

## Screens required

1. **Now Playing** — current track, artwork treatment, progress, transport controls, like/queue actions.
2. **Queue / Library** — the 5-track queue (and playlists entry point); opening a track returns to Now Playing.

## Fixed mock data (no network, no real audio files)

- Now playing: **“Midnight Drive”** — **Nova Lane** — album **“Neon Hours”**
  - Duration `3:42`, position `1:18`
  - `liked = true`, `shuffle = false`, `repeat = all`, `isPlaying = false`
- Queue (in order):
  1. Midnight Drive — Nova Lane — 3:42
  2. Paper Moon — Tessa Vale — 4:05
  3. Glass Cities — Kairo — 3:28
  4. Slow Signal — Mara Jun — 2:57
  5. Afterglow — Nova Lane — 4:12
- Playlists: `Late Night` (12 tracks), `Focus` (28 tracks), `Commute` (9 tracks)
- Artwork: deterministic placeholder (e.g. gradient/color field with initials or icon); do not bundle copyrighted images.

## Required actions (must work end-to-end)

- **Primary:** Play/Pause toggles playback state (icon/label/state must update; progress may be static or simulated).
- Next / Previous changes the displayed track within the queue.
- Seek slider changes position (accessible value semantics).
- Like toggle updates state.
- Open Queue/Library, select a track, return to Now Playing showing the selected track.
- Shuffle/Repeat toggles at least reflect state in UI.

## Design requirements

- Transport controls are the visual anchor and must remain reachable in compact layout; avoid burying Play/Pause in a menu.
- Show clear playback state (playing vs paused) beyond color alone.
- Use M3 color roles for surfaces; artwork accent can tint a container but keep text/icons readable across light/dark and contrast settings.
- Progress must expose slider semantics (value range, state description).
- Queue/Library reads as a list (dense, scannable), not a grid of identical settings cards.
- Motion: play/pause and track changes use purposeful M3 motion (spatial vs effects), interruptible; reduced motion still shows state changes.

## Task-specific checks

- [ ] Track title, artist, duration, position visible; long titles truncate/wrap without breaking transport row.
- [ ] At 200% font scale (dark, compact), transport controls and track info do not clip or overlap; controls remain ≥48dp targets.
- [ ] Wide window (1280×800) uses space intentionally (e.g. now playing + queue side by side, or rail + now playing) — not a stretched phone column.
- [ ] Queue item selection and like toggle are announced by accessibility semantics (contentDescription/stateDescription).
- [ ] Play/Pause works with reduced motion enabled.

## Evaluation emphasis (weights follow common rubric)

| Criterion | Pts | What to look for |
|---|---|---|
| M3 conformance | 15 | Correct roles, slider, icon buttons, shape/elevation discipline |
| Component selection | 15 | Playback-specific components (slider, icon buttons/FAB, list/sheet), not generic cards |
| Hierarchy | 15 | Track/artwork → transport → secondary actions |
| Identity | 15 | Music-specific composition; not the Settings template |
| Type & color | 10 | Display/title/body/label roles; artwork tint with contrast |
| Shape & layout | 10 | Thumb-zone transport, spacing, no occlusion |
| Motion | 10 | Spatial/effects distinction, state morph, reduced-motion fallback |
| Accessibility | 5 | Labels, slider semantics, touch targets |
| Adaptive | 5 | Compact vs wide layout change |
