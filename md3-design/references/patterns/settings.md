# Settings Patterns

Default role: grouped preferences, forms, toggles, and a prominent primary Save action with related options. Information-dense by nature. Recommended expressive level: **L1–L2** for all settings lists and forms; keep Save/menu interaction expressive without turning every setting into a hero card.

## Approach A — Grouped preference list with section headers (L1/L2)

- **Hierarchy:** account/profile summary row → grouped sections (Account, Appearance, Notifications, Data & privacy, About) with section headers → primary Save action with a trailing menu.
- **Interaction:** inline rows with leading icon/title/supporting text and trailing controls; profile edits open a `dialogs` or `bottom-sheets` with `text-fields`; theme/font options use inline `radio-button` or `button-groups` (baseline `segmented-buttons`) or an appearance picker sheet; destructive Clear cache opens a confirmation `dialogs`; Save uses the dual branch:
  - `expressive_supported`: `split-button` (`SplitButtonLayout` + `SplitButtonDefaults.LeadingButton/TrailingButton`) with primary Save + attached menu trigger.
  - `baseline_only`: `buttons` + `menus` (`Button` + `DropdownMenu`) — never collapse both branches into this fallback.
- **Compact:** sections scroll vertically with clear spacing/`divider`; Save is visibly the most prominent action (pinned bottom or top of the actions group) and does not cover the last row; switches wrap labels without clipping.
- **Wide (1280×800):** `navigation-rail` with section navigation + detail pane constrained to a reading width (≈≤720dp); do not let switch rows span all 1280dp.
- **Components:** `app-bars`, `lists`, `switch`, `radio-button`, `button-groups`, `segmented-buttons`, `dialogs`, `bottom-sheets`, `side-sheets`, `text-fields`, `split-button`, `buttons`, `menus`, `snackbar`, `divider`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.
- **Fit:** the standard, scalable settings screen.

## Approach B — Profile-first control center with live preview (L2)

- **Hierarchy:** profile/account header `cards` → appearance preview `cards` with immediate theme/font preview → grouped preference rows → Save action grouped with data/privacy actions.
- **Interaction:** changing theme/font/accent updates the preview card immediately; editing profile opens a dedicated sheet/dialog; destructive actions in a separated section; Save still uses the correct tier branch (`split-button` vs `buttons` + `menus`).
- **Compact:** preview card shows current theme/accent/font summary; sections remain `lists` (not one giant card per row); Save stays prominent and reachable.
- **Wide:** two-pane with preview/help pane + settings pane, or `navigation-rail` + constrained detail; preview and controls align side by side instead of stretching rows.
- **Components:** `app-bars`, `cards`, `lists`, `switch`, `radio-button`, `button-groups`, `segmented-buttons`, `dialogs`, `bottom-sheets`, `side-sheets`, `text-fields`, `split-button`, `buttons`, `menus`, `snackbar`, `divider`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.
- **Fit:** apps where personalization preview is a core part of the experience.

## Component notes

- **Switches:** `switch` (`Switch`) for independent toggles on **all tiers**; never flag or migrate it to a button. Expose checked state and label semantics.
- **Single-choice options:** `button-groups` on Expressive vs `segmented-buttons` on baseline; `radio-button` lists are valid on all tiers; `chips` can show compact options if labels fit.
- **Save with options:** `expressive_supported` (Material3 1.5.0+ stable) → `split-button` via `SplitButtonLayout` + `SplitButtonDefaults.LeadingButton/TrailingButton`; never emit the alpha-only top-level `SplitButton`. `baseline_only` → `buttons` + `menus` (`Button` + `DropdownMenu`). On `unknown`, inspect first and use the temporary fallback without claiming Expressive support.
- **Forms:** `text-fields` with labels, validation errors tied to fields, and Save/Cancel; profile dialog/sheet traps focus and dismisses correctly.
- **Destructive actions:** Clear cache uses `dialogs` confirmation and a distinct non-color cue; show result via `snackbar` and updated value.
- **Grouping:** use `lists`, section headers, `divider`, and surface roles; do not wrap every row in an identical card.
- **Wide navigation:** `navigation-rail` on Expressive vs `navigation-drawer` on baseline.
- **Dynamic color:** implement dynamic color ON/OFF fallback with static baseline scheme and readable roles.

## Anti-patterns

- Rendering every setting as an identical rounded card (the Essentials-clone fingerprint).
- Defaulting to pitch-black surfaces, Google Sans Flex, 24dp cards everywhere, or a pill pager shell without an explicit user request.
- Flagging `Switch` as legacy or replacing notification toggles with buttons.
- Collapsing both Save branches to the fallback or showing only one branch without verifying the other.
- Switch rows stretching the full wide window width.
- Full-width destructive action without confirmation.
- Fixed-height rows clipping labels/switches at 200% text scale.

## States

- Rows: default, pressed, focused, disabled; switch on/off; radio selected; inline error.
- Save: enabled, pressed, menu open/expanded, saving/feedback (`snackbar`).
- Profile: editing, validation error (empty name, invalid email), saved, cancelled.
- Cache dialog: open, confirm, canceled, cleared value `0 MB`; export feedback.
- Theme: System/Light/Dark and dynamic color ON/OFF; font size preview.

## Motion

- **Spatial:** Save split-button menu trigger spin/shape change and menu reveal (fast spatial); dialog/sheet expand and dismiss (default spatial); selected control shape morph where available.
- **Effects:** selection/tint changes, switch color changes, error state color (fast effects, no bounce).
- **Guardrails:** dialogs/sheets preserve and restore focus; Save and destructive confirmation must be immediate and visible without animation. Under reduced motion, open/close dialogs/sheets without transitions and show static selected/checked/saved states. Long labels and 200% text must wrap without width-animation clipping.

## Verification

- [ ] Both Save branches execute Save, Save as copy, and Export JSON independently (Expressive split button; fallback button + menu).
- [ ] Switch/radio/text-field semantics, checked/error states, and labels verified.
- [ ] Clear cache requires confirmation and updates the displayed value.
- [ ] Theme/font changes update preview; dynamic color ON/OFF both render readable themes.
- [ ] 200% text scale wraps labels without clipping switches/trailing controls.
- [ ] Wide layout uses two-pane or constrained width; no full-width switch rows.
- [ ] Reduced-motion pass keeps menus/dialogs and state changes usable.
