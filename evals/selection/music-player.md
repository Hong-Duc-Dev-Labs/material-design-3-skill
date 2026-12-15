# B1 Music Player — Selection Decision Record

Brief: [B1 Music Player](../briefs/music-player.md) · Pattern loaded: [music.md](../../md3-design/references/patterns/music.md) · Selection guide: [selection-guide.md](../../md3-design/references/components/selection-guide.md)

## Product role

- **Role:** local 5-track music player with two screens (Now Playing and Queue/Library) and no network/audio files.
- **Primary action:** play/pause toggle (`play_pause_toggle` in `evals/briefs/manifest.json`).
- **Identity anchor:** artwork-led Now Playing hero with transport controls anchored for one-hand reach; queue is a scannable list, not cards.
- **Expressive level:** **L3** for Now Playing (hero ~30–40% of compact height, 3–5 visible controls/sections, shape contrast `small`→`extraLarge`, type jump ~2.0–3.0×, 3–4 surface roles, Expressive spatial motion); **L1–L2** for the queue/library list.

## Tier and fallback branch

| Tier | Decision |
|---|---|
| `expressive_supported` | Primary branch: L3 Now Playing with Expressive motion scheme, `floating-action-button` play/pause, `bottom-sheets` queue, `navigation-rail` on wide. |
| `baseline_only` | Fallback branch: keep the same hierarchy/interaction using baseline-valid components: `progress-indicators` instead of `loading-indicator` for short waits, `segmented-buttons` instead of `button-groups` if queue filters are segmented, `navigation-drawer` instead of `navigation-rail` on wide, and explicit `spring(dampingRatio, stiffness)` fallbacks for motion. Core transport (`floating-action-button`, `icon-buttons`, `sliders`, `lists`) is valid on both tiers. |
| `unknown` | Run `inspect_project.py` / `dependencyInsight` first; do not emit Expressive-only symbols or claim Expressive support before Material3 1.5.0 is confirmed. |

## Component IDs (catalog-verified)

`app-bars`, `cards`, `sliders`, `icon-buttons`, `floating-action-button`, `lists`, `bottom-sheets`, `tabs`, `navigation-bar`, `navigation-rail`, plus fallback `progress-indicators` and `navigation-drawer`.

## Layout options

### Option A — Now Playing hero + thumb-zone transport (selected)

- **Hierarchy:** artwork container (~35% compact height) → track title/artist → progress `sliders` → transport row (previous / play-pause / next) → secondary like/shuffle/repeat.
- **Interaction:** single Now Playing screen; queue/library opens in a `bottom-sheets` sheet (compact) or persistent side pane (wide); selecting a queue row returns to Now Playing with the new track.
- **Compact:** transport docked near the bottom above insets; artwork/title scroll if 200% text grows; sheet scrolls independently.
- **Wide:** `navigation-rail` + Now Playing pane + Queue pane side by side.
- **Components:** `app-bars`, `cards`, `sliders`, `icon-buttons`, `floating-action-button`, `lists`, `bottom-sheets`, `tabs`, `navigation-bar`, `navigation-rail`.
- **Selected because:** it satisfies the brief's hierarchy (track/artwork → transport → secondary actions) and keeps play/pause reachable one-handed at all times.

### Option B — Library-first with persistent mini transport bar (rejected)

- **Hierarchy:** queue/library `lists` first → persistent mini transport bar at bottom → expandable Now Playing detail.
- **Interaction:** browsing is primary; play/pause lives in the mini bar; tapping expands a now-playing sheet/screen via container transform.
- **Why rejected:** conflicts with the brief's requirement that transport controls are the visual anchor and Now Playing is the primary screen; on a 5-track library it gives browsing more prominence than playback and makes the transport row cramped at 200% text scale.

### Option C — Tabbed utility split (Now Playing / Queue tabs) (rejected)

- **Hierarchy:** `tabs` switch between Now Playing and Queue; each tab is a separate vertical column with stacked cards.
- **Interaction:** user must switch tabs to change tracks; transport is inside the Now Playing tab only.
- **Why rejected:** adds navigation friction to the primary play/pause action and queue selection; makes the two-pane wide advantage impossible and duplicates state across tabs.

Cosmetic variants (same Option A structure with a different palette, font, or card radius) were rejected without being counted as options.

## States

- Playback: paused (initial), playing; visible via icon + label/state description, not color alone.
- Track: `Midnight Drive` initial; long title/artist wraps/ellipsis without pushing transport off-screen; track change updates title, artist, duration, artwork placeholder.
- Controls: liked/unliked, shuffle off/on, repeat all/off, slider dragging/focused, next/previous disabled at bounds if applicable.
- Queue: selected/current row, sheet expanded/collapsed, playlist entries (`Late Night`, `Focus`, `Commute`) visible.
- Loading/error: short loading state (if simulated) and unavailable/error state.

## Motion

- **Spatial:** artwork/like control press and play/pause icon shape/position morph (fast spatial); bottom sheet expand and player panel changes (default spatial); queue-item → Now Playing shared element on wide/compact.
- **Effects:** track title/artist crossfade, like/shuffle/repeat tint, progress color (fast/default effects — no bounce on color/alpha).
- **Reduced motion:** with `ANIMATOR_DURATION_SCALE == 0`, show static Playing/Paused icon + label/state description, skip container transform and sheet animation, and keep slider/transport immediate. No infinite visualizer/loop animation.

## Verification and measurement criteria

- **Component validity:** all IDs above resolve via `python scripts/lookup_component.py --id ... --tier expressive_supported` and the fallback IDs via `--tier baseline_only`.
- **Primary action:** UI/instrumented test asserts play/pause state changes, icon/label/state description updates, and playback state remains visible with reduced motion.
- **Navigation:** queue selection returns to Now Playing with selected track; next/previous update track within the 5-track queue.
- **Slider semantics:** accessibility dump shows value/range/state description; seek changes position.
- **Accessibility:** like toggle and queue item have content descriptions/state descriptions; all targets ≥48dp.
- **200% text:** compact dark at font scale 2.0 — assertions/measurements confirm no clipping/overlap of title, artist, progress, and transport.
- **Wide:** 1280×800 uses rail + two panes (Now Playing + Queue) or side-by-side panes; assert pane bounds rather than a stretched phone column.
- **Visual proportions:** Now Playing hero measured at 30–40% of compact height (L3 target); queue uses dense `lists` (not repeated cards).
- **Rubric:** ≥85/100 and no blocking failures (build, primary action, clipping, a11y, generic-template fingerprint).
