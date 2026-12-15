# Component Selection Guide

Use this guide to load **only 3–5 relevant components**. Do not read the entire [catalog.json](catalog.json) for a single screen.

## Progressive disclosure workflow

1. **Check the project tier first** (one command, read-only):
   `python scripts/inspect_project.py /path/to/android-project`
   - `expressive_supported` → Material3 `1.5.0+` stable (pairs with Compose UI/foundation 1.12.0). Expressive branch is available; use stable API names (`SplitButtonLayout`, not the alpha-only top-level `SplitButton`).
   - `baseline_only` → Material3 `< 1.5.0`. Use baseline components and fallbacks.
   - `unknown` → run `dependencyInsight` first; do **not** assume Expressive APIs exist.
2. **Pick the task row** in the tables below.
3. **Fetch only the matched components** (compact output: import, opt-in, snippet, motion, fallback):
   - Task rule: `python scripts/lookup_component.py --task "Save with options" --tier expressive_supported`
   - By ID: `python scripts/lookup_component.py --id split-button,buttons,menus`
   - By intent: `python scripts/lookup_component.py --intent "confirm destructive action" --limit 4`
   - By category: `python scripts/lookup_component.py --category navigation --limit 5`
4. **Verify the version branch** against [api-compatibility.md](../platforms/api-compatibility.md) before writing Kotlin. Open only the linked [motion](../foundations/motion.md) or [adaptive layout](../foundations/adaptive.md) rules you need.

## Task → component tables

### Actions

| User task | Component IDs | Notes |
|---|---|---|
| Trigger a labeled action | `buttons` | Filled/tonal/outlined/text/elevated variants |
| Trigger an icon-only action | `icon-buttons` | Always provide `contentDescription` |
| Promote the main screen action | `floating-action-button`, `extended-fab` | Extended FAB when a label is required |
| Show 2–6 related actions from a FAB | `fab-menu` | Expressive only; replaces stacked small FABs |
| Primary action + related options | `split-button` / `buttons` + `menus` | Dual branch; see below |
| Group related buttons or replace segmented buttons | `button-groups` | Expressive only; connected variant replaces segmented |
| Overflow or context actions | `menus` | Expressive selectable/checkable items on 1.5.0 |

### Communication

| User task | Component IDs | Notes |
|---|---|---|
| Show loading under ~5s | `loading-indicator` / `progress-indicators` | Expressive only vs baseline circular |
| Show determinate/indeterminate progress | `progress-indicators`, `wavy-progress-indicators` | Wavy is Expressive 1.5.0 |
| Show unread count/status | `badges` | Max 4 chars including `+` |
| Confirm or undo an action | `snackbar` | Non-blocking, one active at a time |
| Explain an icon or truncated label | `tooltips` | Never the only accessible label |

### Containment

| User task | Component IDs | Notes |
|---|---|---|
| Group related content | `cards` | Elevated/filled/outlined |
| Show secondary content from bottom | `bottom-sheets` | Modal or standard |
| Show secondary content from side | `side-sheets` | No official Compose API in snapshot; custom `Surface` |
| Confirm a critical decision | `dialogs` | Focus-trapped, blocking |
| Browse visual items horizontally | `carousel` | Multi-browse/uncontained stable in 1.5.0 |
| Show a vertical collection | `lists` | Expressive segmented list items in 1.5.0 |
| Separate content groups | `divider` | Decorative, not focusable |

### Navigation

| User task | Component IDs | Notes |
|---|---|---|
| 3–5 top-level destinations (compact) | `navigation-bar` | Flexible/shorter in 1.5.0 |
| 3–7 destinations (medium+ windows) | `navigation-rail` | Expanded rail replaces drawer in Expressive |
| App-level navigation panel | `navigation-drawer` / `navigation-rail` | Legacy vs Expressive branch |
| Screen title + 1–2 actions | `app-bars` | Flexible top app bars stable in 1.5.0 |
| Switch views inside a screen | `tabs` | Primary/secondary tabs |
| Actions docked to an edge | `toolbar-docked` / `bottom-app-bar` | Expressive vs baseline |
| Floating actions with optional FAB | `toolbar-floating` | Expressive only |
| Bottom actions on baseline | `bottom-app-bar` | Not recommended in Expressive |

### Selection

| User task | Component IDs | Notes |
|---|---|---|
| Select 2–5 compact options | `button-groups` / `segmented-buttons` | Expressive vs baseline |
| Pick a date or time | `date-pickers`, `time-pickers` | Time picker has vibrant/scroll variants |
| Select multiple list items | `checkbox` | Valid on all tiers |
| Select exactly one list item | `radio-button` | Valid on all tiers |
| Toggle an independent setting (notifications) | `switch` | Valid on all tiers; never flag as legacy |
| Filter content or enter tokens | `chips` | Expressive filter/input chips |
| Pick a value on a track | `sliders` | Stateful `SliderState` in 1.5.0 |

### Text input

| User task | Component IDs | Notes |
|---|---|---|
| Enter text in a form | `text-fields` | Filled/outlined; expressive label/shape options in 1.5.0 |
| Search with suggestions/results | `search` | Contained/divided; expanded variants on large windows |

## High-risk decision rules

### Save with options (dual branch)

- **`expressive_supported` (Material3 1.5.0+ stable)**: select `split-button` → `SplitButtonLayout` + `SplitButtonDefaults.LeadingButton/TrailingButton` (stable, no opt-in; `assets/component-examples/SaveWithOptionsExpressive.kt`).
- **Alpha-only trap**: top-level `SplitButton(...)` existed only in `1.5.0-alpha26` and was removed before stable; do not emit it or pin the alpha for it. `audit_components.py` flags it.
- **`baseline_only` (Material3 < 1.5.0)**: select `buttons` + `menus` → `Button` + `DropdownMenu`.
- **`unknown`**: run `inspect_project.py`; do not write `SplitButtonLayout` and do not claim the project is expressive until `1.5.0` is confirmed.
- **Never** collapse both branches silently. The catalog task rule `save-with-options` and the lookup script return distinct branches; tests assert this.

### Toggle notifications

- Select `switch` → `Switch` on every tier. It is a still-valid traditional component and must not be flagged by `audit_components.py` or migrated to a button.

### Single-select segments

- `expressive_supported`: `button-groups` (connected button group).
- `baseline_only`: `segmented-buttons` stays valid.
- `unknown`: inspect the version before migrating.

### Loading vs progress

- Wait under ~5 seconds and `expressive_supported`: `loading-indicator` (experimental opt-in in 1.5.0).
- Baseline or determinate/long progress: `progress-indicators`; expressive wave styling: `wavy-progress-indicators`.

## Version branch quick reference

| Capability tier | What is available | Source of truth |
|---|---|---|
| `expressive_supported` | Material3 `1.5.0+` stable Expressive components (`SplitButtonLayout`, ButtonGroup, FloatingToolbar, wavy progress, expressive search) and `MaterialTheme.motionScheme` | [api-compatibility.md](../platforms/api-compatibility.md), [android-compose.md](../platforms/android-compose.md) |
| `baseline_only` | Classic Material3 components; explicit `spring(dampingRatio, stiffness)` fallbacks | [api-compatibility.md](../platforms/api-compatibility.md) |
| `unknown` | Nothing assumed; run `dependencyInsight` on a trusted project | [inspect_project.py](../../scripts/inspect_project.py) |

## Related references

- [api-compatibility.md](../platforms/api-compatibility.md) — version tiers, opt-ins, migrations, dual-branch rules
- [motion.md](../foundations/motion.md) — spatial vs effects springs and reduced motion
- [adaptive.md](../foundations/adaptive.md) — window-size navigation and layout choices
- [catalog.json](catalog.json) — full machine-readable catalog; load individual entries through [lookup_component.py](../../scripts/lookup_component.py)
