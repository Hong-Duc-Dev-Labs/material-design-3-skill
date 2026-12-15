# Clock / Timer / Alarm Patterns

Default role: glanceable time plus fast timer and alarm control. Time numerals are the primary content; Start/Pause must stay thumb-reachable. Recommended expressive level: **L2–L3** (active timer card may use L3; alarm lists stay L1–L2).

## Approach A — Time-first dashboard (L2/L3)

- **Hierarchy:** current time (display style, top) → active timer card with remaining time and Start/Pause → stopwatch summary → alarms list below.
- **Interaction:** all major blocks visible or one scroll away; tapping a block opens its detail/edit sheet. Tabs switch Alarm/Timer/Stopwatch when the screen grows.
- **Compact:** current time and active timer fit in the first viewport; controls sit in the lower thumb zone; alarms scroll below.
- **Wide:** `navigation-rail` + two-pane layout (time/timer focus pane + alarms/stopwatch list pane).
- **Components:** `tabs`, `cards`, `lists`, `switch`, `button-groups` (or `segmented-buttons` fallback), `sliders` (duration adjust if used), `buttons`, `icon-buttons`, `chips` (presets), `bottom-sheets`, `dialogs`, `navigation-bar`, `navigation-rail`.
- **Fit:** utility clock apps where multiple time tools coexist.

## Approach B — Mode-focused single tool (L1/L2)

- **Hierarchy:** compact mode selector → one large tool region (timer or stopwatch or alarm list) → presets/controls → secondary list.
- **Interaction:** `button-groups` (Expressive) or `segmented-buttons` (baseline) switches modes; each mode has a large numeral readout, a primary Start/Pause button, and quick presets. Creation uses `dialogs` or `bottom-sheets` with `time-pickers`.
- **Compact:** one tool occupies the viewport; no competing sections; primary Start/Pause is fixed in the thumb zone.
- **Wide:** mode selector stays at the top of a constrained content column (≤720dp) beside a `navigation-rail` or secondary list; avoid stretching a single column edge to edge.
- **Components:** `button-groups`, `segmented-buttons` (baseline), `cards`, `lists`, `switch`, `buttons`, `icon-buttons`, `chips`, `time-pickers`, `date-pickers`, `dialogs`, `bottom-sheets`, `snackbar`, `navigation-rail`, `navigation-bar`.
- **Fit:** focused timer/stopwatch experiences with fewer simultaneous widgets.

## Component notes

- **Alarms:** `lists` rows with `switch` toggles; Switch is valid on every Material3 tier and must not be flagged as legacy.
- **Timer controls:** primary Start/Pause as `buttons` or `floating-action-button`/`icon-buttons` with labels; +1 min/reset as `buttons` or `icon-buttons`; never hide Start/Pause in overflow.
- **Presets:** `chips` or `buttons` with clear labels (1, 5, 10, 25 min); creation flow uses `time-pickers` and `dialogs`/`bottom-sheets`.
- **Progress:** `progress-indicators` for determinate timer rings/bars; `wavy-progress-indicators` only on `expressive_supported` for wave styling; avoid inventing an unlabeled canvas dial.
- **Numerals:** use display styles with tabular/monospaced or stable-width digits where available so seconds do not shift layout.
- **Version branches:** `button-groups` on Expressive vs `segmented-buttons` on baseline; `wavy-progress-indicators` on Expressive vs `progress-indicators` baseline; time picker uses `VibrantTimePickerDialog` on Expressive vs `TimePicker` fallback; `navigation-rail` on Expressive vs `navigation-drawer` baseline.
- **Wide:** two-pane or rail + constrained content; do not stretch a timer card across 1280dp.

## Anti-patterns

- A canvas dial without accessibility labels or an editable alternative.
- Start/Pause hidden in overflow or below a long alarm list.
- Using L4 giant digits that push the active timer or alarms off-screen.
- Color-only running/paused indication; tiny targets below 48dp.
- Fixed-width numeral containers that clip or jump at 200% text scale.
- Stretching controls across the entire wide window.

## States

- Timer: idle, running, paused, finished; remaining time updates; +1 min/reset enabled states.
- Stopwatch: running/stopped, lap list appends, empty lap state.
- Alarms: on/off, edit, add, disabled; current time updates.
- Sheets/dialogs: open, dismiss, error/validation (empty label), focus trapped.

## Motion

- **Spatial:** Start/Pause button press/shape change and mode selector selection (fast spatial); sheet/dialog expand and collapse (default spatial).
- **Effects:** running-state color/tonal change, progress color (fast/default effects, no bounce).
- **Guardrails:** numeric updates must stay legible; do not pulse digits or ring infinitely as the only running indicator. Under reduced motion, show a static Running/Paused label/icon, stop pulsing loops, and keep all timer controls immediate. Time-picker/dialog focus must be preserved and restored.

## Verification

- [ ] Current time, active timer, and stopwatch readable at a glance on compact.
- [ ] Start/Pause updates state and remaining display; +1 min and reset work.
- [ ] Alarm Switch semantics/state correct and valid on all tiers; stopwatch lap appends.
- [ ] Creation sheet/dialog shows fixed presets, traps focus, and dismisses with back.
- [ ] 200% text scale: digits and horizontal control groups wrap/stack without clipping.
- [ ] Wide layout uses rail + content or two-pane, not a stretched column.
- [ ] Reduced-motion pass keeps running/paused state visible without animation.
