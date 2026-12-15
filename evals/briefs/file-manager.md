# Brief B3 — File Manager (“Local Files”)

## Product purpose

A local file browser for navigating folders, scanning file metadata, selecting items, and performing basic file actions (new folder, delete with undo). It is information-dense and must stay efficient on phone and wide windows.

## Screens required

1. **Browser** — current path, storage summary, folders and files with metadata, sort/filter, create folder FAB/action.
2. **Selection / Confirmation flow** — contextual selection state and delete confirmation dialog with snackbar undo.

## Fixed mock data

- Current path: `/Internal storage/Documents`
- Storage: `42.6 GB used of 128 GB`
- Folders:
  - `Projects` — 12 items — modified Dec 12
  - `Receipts` — 8 items — modified Dec 10
  - `Travel` — 24 items — modified Nov 28
- Files:
  - `budget-2026.xlsx` — 124 KB — Dec 14
  - `rental-agreement.pdf` — 2.4 MB — Dec 08
  - `notes.txt` — 18 KB — Dec 15
  - `design-spec.pdf` — 5.1 MB — Dec 11
- Sort options: `Name`, `Date modified`, `Size`
- Root siblings for navigation: `/Internal storage/Downloads`, `/Internal storage/Pictures`

## Required actions

- **Primary:** Open a folder/file (navigate into `Projects` and back via breadcrumb/up).
- Select one or multiple rows; contextual top/bottom action bar appears with count.
- Trigger Delete → confirmation dialog → confirm → item removed and Snackbar with Undo restores it.
- Change sort order (Name/Date/Size) and see order update.
- Create folder via FAB/dialog (text field + validation for empty/duplicate name).

## Design requirements

- Dense list rows with leading icon, file/folder name, supporting metadata; use dividers/grouping only when helpful.
- Current path visible (breadcrumb or title + up affordance); avoid ambiguous back behavior.
- Multi-select uses a clear selection state and accessible state semantics; don't rely on color alone.
- Create-folder dialog includes labeled text field, error state, Cancel/Create actions.
- Long names: middle/end ellipsis or wrap policy; metadata shouldn't push names to zero width at 200% font scale.
- Wide window: list-detail or navigation rail + file pane; don't render phone-width list stretched edge-to-edge.

## Task-specific checks

- [ ] Folder navigation and back/breadcrumb work; current path updates.
- [ ] File sizes/dates visible and scannable; sort changes order in UI.
- [ ] Delete requires confirmation; Snackbar Undo actually restores the row.
- [ ] 200% font scale doesn't clip metadata/actions and rows remain tappable (≥48dp).
- [ ] Wide layout adapts (two-pane or rail) with sensible max content width.
- [ ] Empty/duplicate folder name shows inline error and does not create.

## Evaluation emphasis

| Criterion | Pts | What to look for |
|---|---|---|
| M3 conformance | 15 | List items, dialogs, snackbar, text field, FAB, selection states |
| Component selection | 15 | File-browsing patterns (list, breadcrumb/top bar, contextual actions, dialog) |
| Hierarchy | 15 | Path → items → metadata/actions; storage summary secondary |
| Identity | 15 | Task-specific dense browser; not a settings clone |
| Type & color | 10 | Scannable hierarchy, error/selection contrast |
| Shape & layout | 10 | Density, alignment, padding, no card bloat |
| Motion | 10 | Selection/action transitions, reduced-motion safe |
| Accessibility | 5 | Row labels/states, dialog labels, 48dp targets |
| Adaptive | 5 | Two-pane / rail on wide |
