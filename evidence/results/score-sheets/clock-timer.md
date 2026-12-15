# Score Sheet — B2 Clock & Timer (“Tempo”)

- **Brief:** `evals/briefs/clock-timer.md`
- **Clean session:** `evals/clean-session/clock-timer` (independent fresh agent, model `opencode-go/deepseek-v4.1-flash:high`, text-only)
- **Source tree SHA-256:** `07c0825b3db2…` (full value in capture/recording JSON)
- **APK SHA-256:** `b6e70bf3e8b0…` (`app/build/outputs/apk/debug/app-debug.apk`)
- **Build:** `build-log.txt` — `BUILD SUCCESSFUL` (`assembleDebug`, `testDebugUnitTest`, `assembleDebugAndroidTest`); unit tests `FormatsTest` 4/4 pass
- **Capability tier:** `expressive_supported` (Material3 1.5.0-alpha26, Compose BOM 2026.08.00)
- **Screenshots (from this APK):**
  - compact light: `screens/clock-timer-compact-light.png` (1440×3120, font 1.0, light)
  - compact dark 200%: `screens/clock-timer-compact-dark-large-font.png` (1440×3120, font 2.0, dark)
  - wide light: `screens/clock-timer-wide-light.png` (2560×1600 @320dpi = 1280×800dp, light)
- **Interaction recording:** `recordings/clock-timer-interaction.mp4` (+ `.json`, `.xml`): 18/18 steps pass — timer Pause→Paused, Start→Running, +1 min, Reset→08:00, stopwatch Stop→Stopped, Start→Running, Lap→Lap 3, New timer sheet shows `25 min`, back dismisses sheet.

## Score

| Criterion | Pts | Awarded | Evidence / reason |
|---|---|---|---|
| M3 conformance | 15 | 15 | `MaterialExpressiveTheme`, `ButtonGroup`/`toggleableItem`, `FilterChip` presets, `ListItem` alarm rows, `Switch`, `ModalBottomSheet` + `TimePicker`, `Surface` containers; shape/type roles from `MaterialTheme` (source + screenshots). |
| Component selection | 15 | 15 | Clock/timer-specific controls: prominent timer card with Start/Pause, +1 min/Reset, switch alarm rows, stopwatch controls, sheet with presets/picker; no generic card wall. |
| Hierarchy | 15 | 15 | Time + date first, active timer + Running badge second, stopwatch next, alarms below; primary Pause/Start visible in compact (screenshot). |
| Product identity | 15 | 15 | Time-first utility composition (display numerals, timer hero, stopwatch, alarm list); structurally distinct from settings/file/weather/music screens. |
| Typography & color | 10 | 9 | Display numerals with tabular figures and primaryContainer timer hero; strong light/dark contrast. Timer hero does not use a second accent cue beyond label/badge; minor. |
| Shape & layout | 10 | 9 | 16→28dp hero shape, pill controls, stacked layout at 200% text without clipping; stopwatch controls sit below the fold on compact 200% but the column scrolls. |
| Motion | 10 | 8 | `rememberReducedMotion()` (ANIMATOR_DURATION_SCALE + `ValueAnimator.areAnimatorsEnabled()`), `snap()` fallback, static Running/Paused/Stopped labels, built-in M3 button/sheet motion; spring smoothness not measured frame-by-frame. |
| Accessibility | 5 | 4 | Switch/timer/stopwatch labels and state text in accessibility tree; sheet close/Cancel labels and focus request present in source; sheet focus trap not directly asserted by the device recording. |
| Adaptive | 5 | 5 | Wide layout is a centered two-pane (clock+timer left, stopwatch+alarms right, max 1160dp) in the wide screenshot. |
| **Total** | **100** | **95** | **Pass (≥85), no blockers** |

## Brief task-specific checks

- [x] Current time, active timer, stopwatch readable at a glance on compact — screenshots.
- [x] 200% font scale dark reflows without clipping; horizontal groups stack/wrap — compact dark screenshot.
- [x] Wide uses two-pane, not a stretched column — wide screenshot.
- [x] Switch/radio/slider semantics and content descriptions present — source + accessibility tree (`Wake up alarm at 07:00`, `Edit … alarm`).
- [x] Running-state motion becomes static under reduced motion — source `rememberReducedMotion` + static badge/dot; no infinite motion blocking actions.
- [x] Add-timer sheet dismissible with back — recording step `assertGone: 25 min` after `KEYCODE_BACK`.

**Verdict:** PASS 95/100.
