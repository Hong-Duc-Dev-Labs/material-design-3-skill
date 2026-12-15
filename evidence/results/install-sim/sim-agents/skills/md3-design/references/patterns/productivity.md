# Productivity Patterns

Default role: capture tasks/notes quickly, scan today's work, and edit details. Fast capture and reliable checkbox states matter more than decoration. Recommended expressive level: **L2** (compact task lists stay L1–L2; focus/hero area optional at L2).

## Approach A — Today focus list + quick capture (L2)

- **Hierarchy:** date/title in `app-bars` → `tabs`/filters (Today, Upcoming, Done) → grouped task `lists` with `checkbox` → quick capture action.
- **Interaction:** capture opens a `bottom-sheets` composer with labeled `text-fields` and optional due controls; checking a task updates state immediately and offers `snackbar` undo for delete; `chips` filter by tag or priority; primary add uses `floating-action-button` or `extended-fab`.
- **Compact:** today's tasks first; grouping headers (Overdue/Today/Upcoming) visible; composer sheet traps focus and dismisses with back; `navigation-bar` for top-level destinations.
- **Wide:** `navigation-rail` + list pane + detail/editor pane or constrained reading column; keep task text readable, not stretched edge-to-edge.
- **Components:** `app-bars`, `lists`, `checkbox`, `chips`, `tabs`, `bottom-sheets`, `text-fields`, `floating-action-button`, `extended-fab`, `icon-buttons`, `snackbar`, `dialogs`, `date-pickers`, `time-pickers`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.
- **Fit:** to-do and note apps built around daily execution.

## Approach B — Master-detail editor with quick-action menu (L2/L3)

- **Hierarchy:** compact list → task/note detail editor; wide rail + list + editor panes.
- **Interaction:** tapping a task opens the editor with title/notes `text-fields`, due `date-pickers`/`time-pickers`, and checklist `checkbox` items; wide shows list and editor side by side; unsaved changes prompt via `dialogs`; quick capture uses `fab-menu` (Expressive only, with `extended-fab`/`floating-action-button` fallback) for task/note/event.
- **Compact:** list and detail are separate routes with clear back behavior; editor actions in `app-bars` or bottom action area; save/discard explicit.
- **Wide:** rail + list + detail three-region layout or two-pane; preserve selection state across resize.
- **Components:** `app-bars`, `lists`, `checkbox`, `chips`, `tabs`, `text-fields`, `date-pickers`, `time-pickers`, `menus`, `dialogs`, `snackbar`, `fab-menu`, `extended-fab`, `floating-action-button`, `icon-buttons`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.
- **Fit:** note-taking and project/task editors with rich details.

## Component notes

- **Tasks:** `checkbox` with state semantics; completed items use check + text/strikethrough style, not color alone.
- **Capture:** `floating-action-button`/`extended-fab` or `fab-menu` (Expressive only) must stay reachable and not cover content/insets; fallback to `extended-fab`/`floating-action-button` on baseline.
- **Composer/edit:** `bottom-sheets` or dedicated editor with `text-fields`; labels, validation, and focus handling are required.
- **Due dates:** `date-pickers` and `time-pickers` (baseline `TimePicker` fallback; Expressive `VibrantTimePickerDialog`).
- **Grouping/filtering:** `tabs` for views on all tiers; `chips` for filter tokens; `menus` for overflow actions.
- **Delete/undo:** `snackbar` undo for task removal; `dialogs` for destructive or discard confirmation.
- **Wide navigation:** `navigation-rail` Expressive vs `navigation-drawer` baseline.

## Anti-patterns

- Settings-style rows of switches for task properties.
- Every task wrapped in a large rounded card, wasting scan space.
- Capture hidden behind an overflow menu or obstructed by the navigation bar.
- Checkbox state indicated only by color; missing state semantics.
- Losing unsaved edits without confirmation.
- L4 hero treatment on task lists or editors.

## States

- Task: default, focused, completed, overdue, selected, disabled.
- List: empty, grouped, filtered-empty, loading/error.
- Composer/editor: empty, editing, validation error, dirty/unsaved, saved.
- Quick-action menu: collapsed/expanded (Expressive only); fallback FAB pressed.

## Motion

- **Spatial:** checkbox check shape morph and quick-capture sheet/editor open (fast/default spatial); task removal/reorder spatial subtle and interruptible.
- **Effects:** completed tint/alpha, priority/tag color, snackbar fade (fast effects, no bounce).
- **Guardrails:** completion and undo must be visible in a static frame under reduced motion; skip sheet/reflow motion when animations are off. Long task titles/notes must wrap/scroll at 200% text scale without the checkbox or trailing controls being clipped.

## Verification

- [ ] Add/edit/check task works end-to-end; deletion offers undo via snackbar.
- [ ] Checkbox semantics/state and labels verified; completed state has non-color cue.
- [ ] Composer/editor sheet traps focus, validates, and dismisses with back.
- [ ] 200% text scale keeps task rows tappable (≥48dp) and text readable.
- [ ] Wide layout uses rail + list-detail/two-pane, not a stretched column.
- [ ] Reduced-motion pass keeps check/undo/capture usable without animation.
- [ ] Capture is prominent; screen is not a settings form.
