# B2 Clock & Timer — Selection Decision Record

Brief: [B2 Clock & Timer](../briefs/clock-timer.md) · Pattern loaded: [clock.md](../../md3-design/references/patterns/clock.md) · Selection guide: [selection-guide.md](../../md3-design/references/components/selection-guide.md)

## Product role

- **Role:** time utility combining current time, alarms, countdown timer, and stopwatch; user glances at time, starts/pauses a timer quickly, and adjusts alarms with minimal steps.
- **Primary action:** start/pause the active countdown timer (`start_pause_active_timer` in manifest).
- **Identity anchor:** large stable-width time numerals and a prominent active timer card with Start/Pause in the thumb zone; alarm rows use switch semantics.
- **Expressive level:** **L2–L3** (active timer card may use L3 22–35% hero emphasis; alarm/stopwatch lists stay L1–L2). Hero numerals use display style with stable-width/tabular digits.

## Tier and fallback branch

| Tier | Decision |
|---|---|
| `expressive_supported` | `button-groups` for single-choice mode/segment controls, `wavy-progress-indicators` for wave timer styling (optional), `VibrantTimePickerDialog` via `time-pickers`, `navigation-rail` on wide, Expressive spatial motion. |
| `baseline_only` | Keep `segmented-buttons` instead of `button-groups`, `progress-indicators` instead of `wavy-progress-indicators`, `TimePicker` fallback via `time-pickers`, `navigation-drawer` on wide, explicit spring fallbacks. `switch`, `lists`, `cards`, `buttons`, `icon-buttons`, `chips`, `dialogs`, `bottom-sheets` are valid on both tiers. |
| `unknown` | Inspect first with `inspect_project.py`; do not migrate segmented controls to `button-groups` or emit Expressive-only symbols before 1.5.0 is confirmed. `switch` stays valid on every tier. |

## Component IDs (catalog-verified)

`tabs`, `button-groups`, `segmented-buttons`, `cards`, `lists`, `switch`, `buttons`, `icon-buttons`, `chips`, `time-pickers`, `dialogs`, `bottom-sheets`, `progress-indicators`, `wavy-progress-indicators`, `text-fields`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.

## Layout options

### Option A — Time-first dashboard (selected)

- **Hierarchy:** current date/time header (display numerals) → active timer `cards` (remaining `05:32`, Start/Pause, +1 min, Reset) → stopwatch summary → alarms `lists` with switches.
- **Interaction:** start/pause is a direct primary button in the timer card; presets and +1 min/reset are direct buttons/chips; alarm toggle updates immediately; timer/alarm creation opens a `bottom-sheets`/`dialogs` with `time-pickers`.
- **Compact:** time and active timer fit in the first viewport; controls in the lower thumb zone; alarms/stopwatch scroll below; tabs switch sections if needed.
- **Wide:** `navigation-rail` + two-pane (time/timer focus pane + alarms/stopwatch list pane); do not stretch one column across 1280dp.
- **Components:** `tabs`, `cards`, `lists`, `switch`, `button-groups`, `buttons`, `icon-buttons`, `chips`, `progress-indicators`, `bottom-sheets`, `dialogs`, `time-pickers`, `navigation-bar`, `navigation-rail`.
- **Selected because:** satisfies "current time, active timer, and stopwatch visible or one tap away" and keeps Start/Pause prominent for the primary action.

### Option B — Mode-focused single tool with segmented switcher (rejected)

- **Hierarchy:** `button-groups`/`segmented-buttons` mode selector → one large tool (timer or stopwatch or alarm list) → presets/controls.
- **Interaction:** user switches modes to see alarms or stopwatch; each mode owns the full viewport.
- **Why rejected:** the brief asks for at least one active timer and stopwatch visible or one tap away and quick alarm adjustment; mode switching hides alarms/stopwatch and adds a step to the primary action when another mode is open.

### Option C — Alarm-schedule-first screen with timer in FAB/sheet (rejected)

- **Hierarchy:** alarm list first → FAB/secondary action opens timer sheet → stopwatch in another secondary destination.
- **Interaction:** scheduling is primary; timer controls live behind a sheet.
- **Why rejected:** contradicts the primary action (Start/Pause active timer) and hides running state/controls; timer Start/Pause would no longer be immediately reachable.

Cosmetic variants (same Option A layout with only different numeral font/color/radius) were rejected and not counted.

## States

- Timer: running (`Pasta`, remaining `05:32`), paused, reset to `08:00`, +1 min applied; presets `1/5/10/25 min`; finished state.
- Stopwatch: running (`00:42.37`), stopped, lap list with `00:12.84`/`00:29.53` and new laps appended.
- Alarms: `07:00 Wake up` On, `08:30 Weekend` Off; switch semantics and non-color cues; add/edit sheet with label `text-fields`.
- Dialog/sheet: open, dismissed via back, focus trapped/restored.
- Numerals: stable-width digits; 200% text reflow; running/paused indicated by label/icon not color alone.

## Motion

- **Spatial:** Start/Pause button press and mode/segment selection shape change (fast spatial); sheet/dialog expand (default spatial); timer card state morph.
- **Effects:** running-state color/tone and progress color (fast/default effects — no bounce on color/alpha).
- **Reduced motion:** show static Running/Paused label/icon and numeric values; stop any pulsing/looping animation; keep Start/Pause, +1 min, reset, stopwatch lap, and sheets immediately usable. Numeric updates must not animate in a way that reduces legibility.

## Verification and measurement criteria

- **Component validity:** IDs resolve for expressive tier; fallback IDs resolve for baseline tier (`button-groups` vs `segmented-buttons`, `wavy-progress-indicators` vs `progress-indicators`, `navigation-rail` vs `navigation-drawer`).
- **Primary action:** UI test starts/pauses timer and asserts remaining display/state text and button semantics update; +1 min/reset work.
- **Alarm switches:** semantics tree shows role/checked/state for both alarms; audit does not flag `Switch`.
- **Stopwatch:** Start/Stop and Lap append a new lap row; list semantics present.
- **Create/edit:** bottom sheet/dialog shows fixed timer presets, traps focus, and is dismissible with back.
- **200% text:** compact dark test asserts large digits/controls reflow without clipping; control groups wrap/stack; targets ≥48dp.
- **Wide:** 1280×800 uses two-pane or rail + content; measured panes avoid a stretched phone column.
- **Reduced motion:** with animator scale 0, running/paused state and timer controls remain visible/usable; looping animation stops.
- **Rubric:** ≥85/100, no blockers, and layout fingerprint differs from Settings/File/Weather/Music.
