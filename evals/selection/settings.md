# B5 Settings — Selection Decision Record

Brief: [B5 Settings](../briefs/settings.md) · Pattern loaded: [settings.md](../../md3-design/references/patterns/settings.md) · Selection guide: [selection-guide.md](../../md3-design/references/components/selection-guide.md) · Compatibility: [api-compatibility.md](../../md3-design/references/platforms/api-compatibility.md)

## Product role

- **Role:** settings screen with grouped preferences, profile editing, appearance controls, data actions, and a primary Save action with related menu options.
- **Primary action:** Save with options (`save_with_menu_both_branches` in `evals/briefs/manifest.json`) — Save executes save; trailing menu offers Save as copy and Export JSON.
- **Identity anchor:** grouped preference list with section headers and rows (not a grid of identical cards); primary Save is the most prominent action; destructive Clear cache is visually distinct and confirmed.
- **Expressive level:** **L1–L2** (dense settings form; optional L2 preview card in Approach B). Hero area 0–22%, medium-high density, shape contrast 1–3 steps, type jump ≤2.2×, 2–3 surface roles, Standard/subtle motion.

## Tier and fallback branch (dual branch required)

| Tier | Selected components | Symbols |
|---|---|---|
| `expressive_supported` | Save: `split-button`; segments: `button-groups`; wide navigation: `navigation-rail`; toggles: `switch` | `SplitButton`, `ButtonGroup`, `NavigationRail`, `Switch` |
| `baseline_only` | Save: `buttons` + `menus`; segments: `segmented-buttons`; wide navigation: `navigation-drawer`; toggles: `switch` | `Button` + `DropdownMenu`, `SingleChoiceSegmentedButtonRow`/`SegmentedButton`, `ModalNavigationDrawer`, `Switch` |
| `unknown` | Run `inspect_project.py` (and `dependencyInsight` for BOM/conflicts) first; temporary `buttons` + `menus` fallback with an explicit inspection note; never claim `SplitButton` support; never collapse both supported branches into the fallback | — |

- **Switch rule:** `switch` (`Switch`) remains selected for Notifications, Practice reminders, and Weekly summary on **every** tier; it must not be flagged as deprecated or replaced with a button.
- **Task rule check:** `python scripts/lookup_component.py --task "Save with options" --tier expressive_supported` returns `split-button`; with `--tier baseline_only` returns `buttons` + `menus`.

## Component IDs (catalog-verified)

`app-bars`, `lists`, `switch`, `radio-button`, `button-groups`, `segmented-buttons`, `dialogs`, `bottom-sheets`, `text-fields`, `split-button`, `buttons`, `menus`, `snackbar`, `divider`, `navigation-rail`, `navigation-drawer`.

## Layout options

### Option A — Grouped preference list with section headers (selected)

- **Hierarchy:** account/profile summary row → sections (Account, Appearance, Notifications, Data & privacy, About) → primary Save action with attached menu.
- **Interaction:** inline rows with leading icon/title/supporting text and trailing control (`switch`, `radio-button`, value text); Profile opens a `dialogs` or `bottom-sheets` with `text-fields`; Appearance uses inline controls or a picker sheet; Clear cache confirms in `dialogs`; Save uses the dual branch above.
- **Compact:** sections scroll; Save is pinned/placed prominently without covering the last row or switches; Clear cache separated and visually distinct.
- **Wide:** `navigation-rail` (Expressive) / `navigation-drawer` (baseline) + detail pane constrained to ≈≤720dp; switch rows do not span 1280dp.
- **Components:** `app-bars`, `lists`, `switch`, `radio-button`, `button-groups`, `dialogs`, `bottom-sheets`, `text-fields`, `split-button`, `buttons`, `menus`, `snackbar`, `divider`, `navigation-rail`.
- **Selected because:** matches the brief's grouping guidance, scales to all sections, keeps Save prominent, and works at 200% text without card bloat.

### Option B — Profile-first control center with preview cards (rejected)

- **Hierarchy:** profile `cards` → appearance preview `cards` → grouped rows → Save.
- **Interaction:** live preview card updates with theme/font changes; editing profile opens a sheet.
- **Why rejected:** the extra preview cards push Notifications/Data actions below the fold on compact and add L2 hero-like emphasis that competes with the primary Save action; the brief prioritizes grouped settings clarity, not a showcase card.

### Option C — Tabbed category pages (Account / Appearance / Notifications / Data) (rejected)

- **Hierarchy:** `tabs` across categories; each tab shows only its section; Save lives in a global action.
- **Interaction:** user switches tabs to change settings; notification toggles and appearance are on different pages.
- **Why rejected:** adds navigation and hides grouped sections the brief requires; at 200% text scale, tab labels clip and Save placement becomes ambiguous across tabs.

Cosmetic variants (grouped rows with only a different radius/color/font) were rejected without being counted as options.

## States

- Rows: default, pressed, focused, disabled; switch on/off; radio/segment selected; supporting text and value text.
- Profile dialog/sheet: editing, validation error for empty name and email lacking `@`, Save updates account and shows confirmation, Cancel discards; focus trapped/restored.
- Appearance: System/Light/Dark selection updates theme; Dynamic color ON/OFF with fallback when unsupported; Font size 100/125/150 updates typography preview immediately.
- Data & privacy: Clear cache confirmation dialog → value becomes `0 MB` + `snackbar` "Cache cleared"; Export data shows `snackbar` "Export started".
- Save: enabled/pressed, menu open/expanded with Save as copy and Export JSON; feedback `snackbar` "Settings saved"; both branches tested independently.

## Motion

- **Spatial:** split-button menu trigger spin/shape change and menu reveal (fast spatial); dialog/sheet expand/collapse (default spatial); selected control shape morph where available.
- **Effects:** switch/selection tint, error color, snackbar fade (fast effects — no bounce on color/alpha).
- **Reduced motion:** dialogs/sheets open without transition; menu open/close and saved/cleared states remain visible statically; focus is preserved/restored for dialogs, sheets, and menus. Long labels must not clip during transitions at 200% text scale.

## Verification and measurement criteria

- **Dual-branch evidence:** two independent verification runs/tests (or separate source set/configs) prove expressive Save (`SplitButton`) executes Save/Save as copy/Export JSON and baseline Save (`Button` + `DropdownMenu`) executes the same actions; tests fail if both tiers return the same component set.
- **Switch validity:** semantics tree shows role/state for all three switches; audit reports no Switch flag; lookup returns `switch` on all tiers.
- **Form validation:** Profile dialog rejects empty name/email without `@` with inline errors; Save updates displayed account; Cancel discards.
- **Clear cache:** requires confirmation, updates value to `0 MB`, shows Snackbar.
- **Theme/dynamic color:** switching System/Light/Dark and dynamic color ON/OFF renders readable roles; contrast checks pass (≥4.5:1 small text, ≥3:1 large/graphics).
- **200% text:** compact dark test confirms switch/trailing controls and labels wrap without clipping; targets ≥48dp.
- **Wide layout:** 1280×800 shows two-pane or constrained width (measure content width ≤720dp or pane bounds); no full-width switch rows.
- **Reduced motion:** menus/dialogs/state changes remain usable with animator duration scale 0 and focus restoration verified.
- **Rubric:** ≥85/100, no blocking failures, and layout fingerprint differs from Music/Clock/File/Weather.
