# Brief B2 — Clock & Timer (“Tempo”)

## Product purpose

A clock utility combining current time, alarms, a countdown timer, and a stopwatch. The user wants to glance at time, start/pause a timer quickly, and adjust alarms with minimal steps.

## Screens required

1. **Main (Clock / Alarms / Timers / Stopwatch)** — sections or tabs; at least one active timer and stopwatch visible or one tap away.
2. **Create/Edit Timer or Alarm** — dialog or bottom sheet with fixed options.

## Fixed mock data

- Current date/time: **Tuesday, 15 December 2026**, **09:41**
- Alarms:
  - `07:00` — label “Wake up” — On — Mon, Tue, Wed, Thu, Fri
  - `08:30` — label “Weekend” — Off — Sat, Sun
- Active timer: **“Pasta”** — total `08:00`, remaining `05:32`, running
- Timer presets: `1 min`, `5 min`, `10 min`, `25 min`
- Stopwatch: elapsed `00:42.37`, running; laps: `00:12.84`, `00:29.53`

## Required actions

- **Primary:** Start/Pause the active countdown timer (state and remaining display update).
- Add `+1 min` to the timer; Reset timer back to `08:00`.
- Toggle alarm On/Off (switch semantics).
- Stopwatch Start/Stop and Lap; new lap appends to the lap list.
- Open timer/alarm creation sheet/dialog and show the fixed preset options.

## Design requirements

- Large time numerals use display styles with tabular/monospaced or stable-width digits where available; avoid layout jump when seconds change.
- Timer controls are prominent and thumb-reachable; don't hide Start/Pause in overflow.
- Alarm rows use list-item conventions with switch semantics; timers can appear as cards/segmented containers appropriate to the task.
- Time pickers/dialogs use M3 picker patterns; don't invent a canvas dial without accessibility labels.
- Motion: timer/stopwatch state change can animate shape/color subtly; respect reduced motion and keep numeric updates legible.
- Use clear labels alongside icons; distinguish running vs paused by more than color.

## Task-specific checks

- [ ] Current time, active timer, and stopwatch readable at a glance on compact.
- [ ] At 200% font scale (compact dark), large digits and controls reflow without clipping; horizontal control groups wrap or stack.
- [ ] Wide window uses two-pane or rail + content; don't stretch a single column across 1280dp.
- [ ] Switch/radio/slider semantics and content descriptions present.
- [ ] Running-state animation stops or becomes a static state under reduced motion.
- [ ] Add timer sheet traps focus/back correctly and is dismissible.

## Evaluation emphasis

| Criterion | Pts | What to look for |
|---|---|---|
| M3 conformance | 15 | Type scale for numerals, switches, buttons, dialogs/sheets |
| Component selection | 15 | Clock/timer-specific controls (segmented/connected buttons, switch, picker, list) |
| Hierarchy | 15 | Time first, active timer next, secondary lists below |
| Identity | 15 | Time-utility composition; not the Settings template |
| Type & color | 10 | Display numerals, emphasis styles, contrast |
| Shape & layout | 10 | Grouping, spacing, reachable controls |
| Motion | 10 | Subtle state transitions, reduced-motion safe |
| Accessibility | 5 | Switch/timer labels, touch targets, live/state announcements |
| Adaptive | 5 | Rail/two-pane on wide |
