# Score Sheet — B1 Music Player (“Pulse”)

- **Brief:** `evals/briefs/music-player.md`
- **Clean session:** `evals/clean-session/music-player` — **run 2** after fixing the skill's dock/content-overlap guidance (run 1 archived at `evals/clean-session/_archive/music-player-run1`, attempt evidence in `evidence/results/attempts/music-player-run1/`). Independent fresh agent, model `opencode-go/deepseek-v4.1-flash:high`, text-only.
- **Source tree SHA-256:** `61d8b0ad148ef5b4…` (full value in capture/recording JSON)
- **APK SHA-256:** `69cdac93d467167c…` (`app/build/outputs/apk/debug/app-debug.apk`)
- **Build:** `build-log.txt` — `BUILD SUCCESSFUL` (`assembleDebug`, `testDebugUnitTest`, `assembleDebugAndroidTest`); unit tests `PlaybackStateTest` 9/9 pass; androidTest `PulseAppUiTest` compiled
- **Capability tier:** `expressive_supported` (Material3 1.5.0-alpha26, Compose BOM 2026.08.00)
- **Screenshots (from this APK):**
  - compact light: `screens/music-player-compact-light.png`
  - compact dark 200%: `screens/music-player-compact-dark-large-font.png`
  - wide light: `screens/music-player-wide-light.png` (1280×800dp)
- **Interaction recording:** `recordings/music-player-interaction.mp4` (+ `.json`, `.xml`): 15/15 steps pass — Play→Playing, Pause→Paused, Next→Paper Moon (like label), Previous→Midnight Drive, seek slider moves off 1:18, queue selects Paper Moon.
- **Reduced-motion pass:** `reduced-motion/music-player-reduced-motion.json` — 5/5 steps with `animator_duration_scale=0` (Play→Playing, Pause→Paused).

## Run 1 defect and resolution

Run 1 passed interaction checks but the compact dark 200% screenshot showed the fixed transport dock covering the artist line (`Nova Lane` clipped under the dock) — an obscured-content blocker. The skill was updated (`android-compose.md`, `accessibility.md`, `patterns/music.md`) to require `Scaffold(bottomBar = ...)` or reserved bottom padding for fixed docks at 200% text. Run 2 uses `Scaffold(bottomBar)`; the 200% screenshot shows artwork, wrapped title/artist (`Nova Lane · Neon Hours`), Paused badge above the dock with no overlap.

## Score (run 2)

| Criterion | Pts | Awarded | Evidence / reason |
|---|---|---|---|
| M3 conformance | 15 | 15 | `MaterialExpressiveTheme` + `MotionScheme.expressive`, `Scaffold(bottomBar)`, `Slider` (wrapped progress semantics), icon buttons, 72dp hero FAB, `LazyColumn`, app bar; shape/type/color roles from `MaterialTheme`. |
| Component selection | 15 | 15 | Playback-specific controls: docked slider + transport, hero play FAB, like/shuffle/repeat toggles, dense queue rows, playlist entry; no generic settings card wall. |
| Hierarchy | 15 | 15 | Artwork/track identity → progress/transport dock → secondary actions; queue/library readable dense list on compact and persistent side pane on wide. |
| Product identity | 15 | 15 | Music-specific hero artwork (`MD / NEON HOURS` deterministic placeholder), thumb-zone transport, queue pane; clearly distinct from other briefs. |
| Typography & color | 10 | 10 | Display/title/body/label roles, wrapped long title/artist, artwork-tinted palette readable in dark; `Paused`/`Playing` badge text in addition to color. |
| Shape & layout | 10 | 10 | 28dp artwork/dock, 16dp rows, 72dp circular play morphing to rounded square; 200% text reflows with no clipped/overlapped content (compact dark screenshot). |
| Motion | 10 | 8 | Spatial specs for play morph/artwork scale, effects specs for color/crossfade; reduced motion snaps and keeps static state (device pass 5/5); smoothness not measured frame-by-frame. |
| Accessibility | 5 | 5 | Content descriptions (`Play`/`Pause`, `Previous track`, `Next track`, `Like <title>`), state descriptions, slider semantics/range/state, queue row descriptions + `Now playing`/`In queue`; controls ≥48dp. |
| Adaptive | 5 | 5 | Wide screenshot: Now Playing pane + persistent Queue/Library pane; dock constrained; not a stretched column. |
| **Total** | **100** | **98** | **Pass (≥85), no blockers** |

## Brief task-specific checks

- [x] Title, artist, duration, position visible; long titles wrap/truncate without breaking transport — compact screenshots (artist wraps at 200%).
- [x] 200% font scale (dark, compact) transport and track info do not clip/overlap; controls ≥48dp — compact dark screenshot after bottomBar fix.
- [x] Wide window uses space intentionally (now playing + queue side by side) — wide screenshot.
- [x] Queue selection and like toggle announced by semantics — recording assertions + source semantics.
- [x] Play/Pause works with reduced motion enabled — reduced-motion device pass.

**Verdict:** PASS 98/100 (run 2). Run 1 blocked on obscured content, fixed and re-verified.
