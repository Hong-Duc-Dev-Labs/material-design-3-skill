# File Manager Patterns

Default role: information-dense browsing, path clarity, multi-select, and safe destructive actions. Recommended expressive level: **L1–L2** (no hero treatment on lists). Motion must stay subtle and never delay selection or deletion feedback.

## Approach A — Dense browser with contextual action bar (L1/L2)

- **Hierarchy:** top path/title + up affordance → storage summary (secondary) → dense folders/files `lists` with metadata → primary create-folder action.
- **Interaction:** long-press or checkbox enters multi-select; contextual `toolbar-docked` (Expressive) or `bottom-app-bar` (baseline) replaces normal actions with count + delete/move; delete opens a `dialogs` confirmation then `snackbar` with Undo. Sort/filter uses `menus` or a connected button group.
- **Compact:** path is always visible in `app-bars`; list rows 56–72dp with name first and metadata below/trailing; `floating-action-button` or `extended-fab` creates a folder without covering the last row.
- **Wide:** `navigation-rail` + main file pane; optionally a detail/preview pane for selected item; max content width for readable metadata.
- **Components:** `app-bars`, `lists`, `checkbox`, `divider`, `search`, `floating-action-button`, `extended-fab`, `menus`, `dialogs`, `snackbar`, `text-fields`, `chips`, `toolbar-docked`, `toolbar-floating`, `bottom-app-bar`, `navigation-bar`, `navigation-rail`, `navigation-drawer`, `button-groups`, `segmented-buttons`.
- **Fit:** standard local file browser with breadcrumb/up navigation and multi-select.

## Approach B — Master-detail two-pane coordinator (L2)

- **Hierarchy:** navigation/list pane (folders + files) → detail pane (item metadata, preview, actions) on wide; on compact, list navigates to a detail view with a clear back/up path.
- **Interaction:** single tap opens/navigates; selection mode uses checkboxes for explicit multi-select; item actions live in a contextual `toolbar-floating` (Expressive) or `toolbar-docked`/`bottom-app-bar` (baseline), with a `menus` overflow for less common actions.
- **Compact:** breadcrumb/title in `app-bars`, list dense, inline metadata; create-folder uses `extended-fab` or `floating-action-button`; delete confirms in `dialogs` and undoes via `snackbar`.
- **Wide:** two-pane list-detail with a `navigation-rail` or constrained list; detail pane shows metadata/actions without stretching phone rows.
- **Components:** `app-bars`, `lists`, `checkbox`, `divider`, `search`, `menus`, `dialogs`, `snackbar`, `text-fields`, `chips`, `toolbar-floating`, `toolbar-docked`, `bottom-app-bar`, `side-sheets`, `navigation-rail`, `navigation-drawer`, `navigation-bar`, `button-groups`, `segmented-buttons`.
- **Fit:** tablet/desktop-first file managers or apps with preview/metadata detail.

## Component notes

- **Rows:** `lists` with leading folder/file icon, name, and supporting metadata; use `divider` intentionally, not on every row by habit.
- **Multi-select:** `checkbox` with selection semantics and visible selected treatment beyond color; contextual toolbar shows selected count.
- **Navigation:** current path visible in `app-bars` (breadcrumb or title + up action); avoid ambiguous back behavior.
- **Create folder:** `floating-action-button`/`extended-fab` opens a `dialogs` with labeled `text-fields`, inline validation for empty/duplicate names, Cancel/Create.
- **Sort:** `menus` works on all tiers; if using visible segments, `button-groups` on Expressive vs `segmented-buttons` on baseline.
- **Contextual actions:** `toolbar-docked` or `toolbar-floating` on Expressive; keep `bottom-app-bar` on baseline (`no_longer_recommended` only when Expressive is confirmed).
- **Wide navigation:** `navigation-rail` on Expressive vs `navigation-drawer` baseline; never drawer on new Expressive layouts.
- **Long names:** end/middle ellipsis or wrap policy; metadata must not squeeze names to zero width at 200% text scale.

## Anti-patterns

- Card grids with large radii for dense file lists.
- Hiding the current path or relying on ambiguous hardware back only.
- Color-only selection or delete without confirmation/undo.
- FAB covering the last list row or bottom actions overlapping insets.
- Stretching rows and trailing metadata across a 1280dp window.
- Inline create-folder dialog without label/error association or duplicate-name validation.

## States

- List: default, focused, selected, multi-selected, empty folder, loading, error.
- Navigation: current path, navigating into folder, breadcrumb/up state.
- Selection toolbar: visible with count, disabled when nothing selected, destructive delete highlighted.
- Dialog/snackbar: confirm delete, undo available, validation error, focus trapped/restored.

## Motion

- **Spatial:** selection check/row highlight shape change (fast spatial); contextual toolbar slide/reveal and snackbar enter/exit (default/fast spatial); dialog/sheet expand (default spatial).
- **Effects:** selected row tonal/color change, error text color (fast effects, no bounce).
- **Guardrails:** selection and deletion feedback must remain visible statically; do not animate list reflow so long that it delays the next action. Under reduced motion, skip toolbar/snackbar motion, remove row-removal animations, and keep immediate state changes. Preserve focus in dialogs and restore it to the triggering control.

## Verification

- [ ] Folder open and up/breadcrumb navigation update current path.
- [ ] Multi-select shows count and accessible selection state; Delete confirms and Undo restores the row.
- [ ] Sort changes order; create-folder validates empty/duplicate names inline.
- [ ] 200% text scale keeps name + metadata scannable and rows ≥48dp.
- [ ] Wide layout uses rail + list/detail or constrained width.
- [ ] Reduced-motion pass keeps delete/undo and selection usable.
- [ ] Dense list fingerprint — not a settings or card-grid template.
