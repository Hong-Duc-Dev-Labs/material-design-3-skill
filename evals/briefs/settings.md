# Brief B5 — Settings (“Studio Settings”)

## Product purpose

An app settings screen with grouped preferences, profile presets, theme controls, data actions, and a primary Save action with related menu options. This brief reflects the old skill's strongest area, so it tests whether the new skill improves component choice and behavior instead of just repeating a familiar layout.

## Screens required

1. **Settings** — grouped sections with rows, switches, selection controls, and primary Save action.
2. **Profile dialog/sheet** — text fields (display name, email) with validation and Save/Cancel.
3. **Appearance picker** (inline or dialog) — theme mode, dynamic color toggle, accent choice, font size.

## Fixed mock data

- Account: name **“Hong Duc”**, email **“hongduc@example.com”**
- Profile presets: `Work` (selected), `Personal`, `Travel`
- Appearance:
  - Theme: `System` selected; options `System`, `Light`, `Dark`
  - Dynamic color: On
  - Accent: `Plum` selected; options `Plum`, `Ocean`, `Forest`
  - Font size: `100%` selected; options `100%`, `125%`, `150%`
- Notifications:
  - Master `Notifications` On
  - `Practice reminders` On
  - `Weekly summary` Off
- Data & privacy:
  - `Export data` row
  - `Clear cache` row with value `84 MB`
- About: version `1.4.2` (build `260`)
- Cache size is fixed at `84 MB`; export produces a visible Snackbar “Export started”.

## Required actions

- **Primary Save action with menu:** `Save` executes save (shows Snackbar “Settings saved”); trailing menu offers `Save as copy` and `Export JSON`.
  - **Expressive branch:** where Material3 1.5.0+ is available, use the Expressive split button (primary action + menu trigger).
  - **Fallback branch:** on an older/unsupported config, use a standard button plus a menu affordance (icon button/menu) with the same actions. Both branches must be independently verified.
- Toggle switches (Notifications, Practice reminders, Weekly summary).
- Change theme mode (System/Light/Dark) and font size; selecting updates app theme/typography preview immediately.
- Open Profile dialog, edit name/email (validate non-empty name and email containing `@`), Save updates displayed account and shows confirmation; Cancel discards.
- Clear cache → confirmation dialog → sets cache to `0 MB` / shows “Cache cleared” Snackbar.
- Export data shows Snackbar “Export started”.

## Design requirements

- Group related settings with clear section headers; rows have leading icon/title/supporting text/trailing control where appropriate.
- Switches, radio/segmented choices, and text fields use proper semantics (role/state; labels).
- Don't show all settings as identical cards; use spacing/dividers/containers according to M3 lists and grouping guidance.
- Primary Save action is clearly the most prominent action; destructive Clear cache is visually distinct and confirmed.
- Appearance theme switch must handle dynamic color ON/OFF fallback cleanly (API < 31 or toggled off).
- Wide window: two-pane (section navigation + detail) or constrained reading width (~max 720dp) with rail; don't let switch rows span the entire 1280dp width.
- Motion: dialogs/sheets and selection state changes use M3 motion; both Save branches show pressed/expanded states; reduced motion safe.

## Task-specific checks

- [ ] Both Save branches (Expressive split button and fallback button+menu) execute Save / Save as copy / Export JSON independently.
- [ ] Switch/radio/text-field semantics and error states work with TalkBack semantics tree.
- [ ] 200% font scale wraps labels without clipping switches or trailing controls.
- [ ] Dynamic color ON and OFF both render readable themes; switching theme/large font updates preview.
- [ ] Clear cache requires confirmation and updates value.
- [ ] Wide layout uses two-pane or constrained width.

## Evaluation emphasis

| Criterion | Pts | What to look for |
|---|---|---|
| M3 conformance | 15 | List rows, switches, buttons/split button, dialogs, text fields, color roles |
| Component selection | 15 | Correct control for each setting; split-button/fallback handling |
| Hierarchy | 15 | Section grouping, primary Save prominence, destructive action clarity |
| Identity | 15 | Settings-specific composition, not the old Essentials clone |
| Type & color | 10 | Label/body hierarchy, error color, contrast |
| Shape & layout | 10 | Grouping, dividers, spacing, max width on wide |
| Motion | 10 | Dialog/split-menu open/close, state changes, reduced motion |
| Accessibility | 5 | Semantics, labels, errors, 48dp targets |
| Adaptive | 5 | Two-pane/constrained wide layout |
