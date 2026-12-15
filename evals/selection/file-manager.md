# B3 File Manager — Selection Decision Record

Brief: [B3 File Manager](../briefs/file-manager.md) · Pattern loaded: [file.md](../../md3-design/references/patterns/file.md) · Selection guide: [selection-guide.md](../../md3-design/references/components/selection-guide.md)

## Product role

- **Role:** dense local file browser for `/Internal storage/Documents` with folders/files, metadata, multi-select, sort, create folder, and delete with undo.
- **Primary action:** open a folder/file (`open_folder_or_file` in manifest) with clear path and back/up navigation.
- **Identity anchor:** dense scannable `lists` rows with folder/file icon, name, and supporting metadata; contextual selection actions; no card bloat.
- **Expressive level:** **L1–L2** (dense info, hero area 0–10%, ≥7 visible rows, shape contrast 1–2 steps, 8dp spacing grid, 1–2 surface roles, Standard/subtle motion). No L3/L4 hero treatment on file lists.

## Tier and fallback branch

| Tier | Decision |
|---|---|
| `expressive_supported` | Contextual actions: `toolbar-docked` or `toolbar-floating`; sort segments: `button-groups`; wide navigation: `navigation-rail`. `lists`, `checkbox`, `dialogs`, `snackbar`, `text-fields`, `menus`, `floating-action-button`, `extended-fab` are valid. |
| `baseline_only` | Contextual actions: `bottom-app-bar`; sort segments: `segmented-buttons`; wide navigation: `navigation-drawer`; keep `floating-action-button`/`extended-fab` if current, `menus`, `lists`, `checkbox`, `dialogs`, `snackbar`, `text-fields`. `bottom-app-bar` is only flagged once Expressive is confirmed. |
| `unknown` | Inspect with `inspect_project.py`; keep baseline components until tier is known; do not replace `bottom-app-bar`/`segmented-buttons` speculatively. |

## Component IDs (catalog-verified)

`app-bars`, `lists`, `checkbox`, `divider`, `search`, `floating-action-button`, `extended-fab`, `menus`, `button-groups`, `segmented-buttons`, `dialogs`, `snackbar`, `text-fields`, `toolbar-docked`, `toolbar-floating`, `bottom-app-bar`, `side-sheets`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.

## Layout options

### Option A — Dense browser with contextual action bar (selected)

- **Hierarchy:** `app-bars` current path/title + up affordance → storage summary (`42.6 GB used of 128 GB`, secondary) → dense `lists` of folders/files → primary create-folder action.
- **Interaction:** tap opens folder/file; long-press or `checkbox` enters multi-select; contextual `toolbar-docked`/`toolbar-floating` (Expressive) or `bottom-app-bar` (baseline) shows count + delete; delete confirms in `dialogs` then `snackbar` with Undo; sort via `menus` or connected segments; create folder uses dialogs with `text-fields`.
- **Compact:** path always visible; metadata in supporting line/trailing; create-folder `floating-action-button` or `extended-fab` reserves bottom padding so the last row is reachable.
- **Wide:** `navigation-rail` + main file pane; optional item detail/preview pane via `side-sheets` or split pane; constrain content width.
- **Components:** `app-bars`, `lists`, `checkbox`, `divider`, `search`, `floating-action-button`, `extended-fab`, `menus`, `button-groups`, `dialogs`, `snackbar`, `text-fields`, `toolbar-docked`, `toolbar-floating`, `navigation-rail`, `navigation-bar`.
- **Selected because:** matches the brief's dense-browsing requirement, path clarity, and selection/delete/undo flow with minimal chrome.

### Option B — Master-detail two-pane coordinator (rejected)

- **Hierarchy:** list pane + detail/preview pane; compact list navigates to a detail route.
- **Interaction:** selecting a file opens a metadata/preview pane; actions live in the detail pane or contextual toolbar.
- **Why rejected:** the brief has no preview requirement and its primary flow is browsing/navigating folders; promoting a detail pane splits attention and reduces list density on compact, where the main task is scanning and opening folders.

### Option C — Visual card-grid file gallery (rejected)

- **Hierarchy:** folders and files as large icon `cards` in an adaptive grid.
- **Interaction:** tap card opens; selection via card overlay.
- **Why rejected:** directly violates the brief's dense list rows and scannable metadata requirement; card grids waste vertical space, truncate long names/metadata at 200% text scale, and blur the folder/file hierarchy.

Cosmetic variants (same dense list with different radius/color/font) were rejected and not counted.

## States

- Browser: current path `/Internal storage/Documents`; folders (`Projects`, `Receipts`, `Travel`) and files with size/date; empty folder; loading/error; root siblings (`Downloads`, `Pictures`) reachable.
- Selection: none, single, multi-select with count and non-color selection cue; contextual toolbar visible/disabled actions.
- Delete: confirmation dialog open/canceled/confirmed; item removed; Snackbar with Undo restores the row.
- Sort: Name / Date modified / Size selected, list order updates.
- Create folder: dialog with labeled `text-fields`, inline error for empty/duplicate name, Cancel/Create, validation blocks creation.

## Motion

- **Spatial:** selection check/shape morph (fast spatial); contextual toolbar and snackbar reveal (fast/default spatial); dialog expand (default spatial); row removal spatial subtle/interruptible with undo.
- **Effects:** selected row tonal highlight, error text color, snackbar fade (fast effects — no bounce on color/alpha).
- **Reduced motion:** skip toolbar/snackbar/row-removal animations; keep selection, delete confirmation, and Undo immediately visible; preserve focus in dialogs and restore it to the triggering row/action.

## Verification and measurement criteria

- **Component validity:** IDs resolve for selected tier; baseline fallbacks (`bottom-app-bar`, `segmented-buttons`, `navigation-drawer`) resolve via lookup.
- **Navigation:** folder open and up/breadcrumb update the current path; back behavior is unambiguous.
- **Multi-select/delete/undo:** UI test asserts selection count, delete confirmation, row removal, and Snackbar Undo restore.
- **Sort/create:** changing sort reorders UI; empty/duplicate folder name shows inline error and does not create.
- **Density measurement:** compact view shows ≥7 rows with 8dp grid; row height 56–72dp at 1×; inserted shape range `extraSmall`/`small`/`medium` (≤2 steps for dense rows).
- **200% text:** compact dark test asserts metadata/actions not clipped and rows tappable (≥48dp).
- **Wide:** 1280×800 uses rail + list/detail or constrained width; no edge-to-edge stretched rows.
- **Reduced motion:** delete/undo and selection usable with animator scale 0; focus restored.
- **Rubric:** ≥85/100, no blockers, and layout fingerprint differs from Settings/Weather/Clock/Music.
