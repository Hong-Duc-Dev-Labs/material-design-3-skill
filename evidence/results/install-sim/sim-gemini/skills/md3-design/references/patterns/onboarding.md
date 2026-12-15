# Onboarding Patterns

Default role: explain value, collect minimal setup/permissions, and lead to the first meaningful action. Friction must be low; every step needs clear progress and an escape hatch. Recommended expressive level: **L2–L3** (hero illustration/value proposition may use L3; forms/checklists stay L1–L2).

## Approach A — Guided carousel walkthrough (L3)

- **Hierarchy:** step content (illustration/value headline + body copy) → progress indicator → Next/Back controls → Skip action.
- **Interaction:** `carousel`/pager advances through 3–4 short steps; `buttons` provide Next/Back; `progress-indicators` show step progress; optional account/permission step uses `text-fields` or `dialogs`/`bottom-sheets` rationale; final step offers the primary completion action.
- **Compact:** one step per viewport, content scrolls if copy is long; controls stay in the thumb zone above insets; Skip is always visible and does not require completing every step.
- **Wide:** constrained centered content column (≤720dp) with optional side illustration/benefit pane; do not stretch a phone pager across the full 1280dp window.
- **Components:** `carousel`, `buttons`, `icon-buttons`, `progress-indicators`, `wavy-progress-indicators`, `text-fields`, `cards`, `dialogs`, `bottom-sheets`, `snackbar`.
- **Fit:** consumer apps introducing 2–4 core value points before first use.

## Approach B — Setup checklist dashboard (L2)

- **Hierarchy:** welcome header `cards` → checklist of setup steps as `lists` rows with status/checkbox → primary Continue/Finish action → help/explanation content.
- **Interaction:** each checklist row opens its setup flow (profile via `text-fields`, permissions via `dialogs`/`bottom-sheets` with rationale); completed rows show check + status; primary action becomes enabled when required steps are done; optional skip for non-essential steps.
- **Compact:** checklist scrolls; sticky bottom/primary action respects insets; explains why permissions are needed before requesting.
- **Wide:** constrained setup column (≤720dp) + optional contextual help pane/card; use two-pane only if it clarifies steps without duplicating them.
- **Components:** `cards`, `lists`, `checkbox`, `buttons`, `extended-fab`, `text-fields`, `dialogs`, `bottom-sheets`, `snackbar`, `progress-indicators`, `icon-buttons`, `divider`.
- **Fit:** utilities and professional apps with multiple setup tasks (account, permissions, sync).

## Component notes

- **Navigation/controls:** `buttons` with clear labels; `icon-buttons` for back/skip with `contentDescription`; never rely on gesture-only advancement.
- **Progress:** `progress-indicators` (linear/step) on all tiers; `wavy-progress-indicators` only on Expressive for styling; use explicit step text ("Step 2 of 4") alongside visuals.
- **Permissions:** explain benefit before the system request; use `dialogs` or `bottom-sheets` with clear Allow/Not now choices.
- **Input:** `text-fields` with labels and inline validation; keep keyboard/insets from covering Next/Save.
- **Feedback:** `snackbar` for recoverable errors; `cards` for explanatory content without wrapping every line.
- **Version branches:** `loading-indicator` Expressive short waits vs `progress-indicators` baseline; `button-groups` vs `segmented-buttons` if step type selection is used.

## Anti-patterns

- A blocking carousel with no Skip or Back.
- Autoplay/infinite decorative hero animation that cannot be paused.
- Hiding permission rationale or requesting permissions without context.
- Applying L4 full-screen hero proportions to every step (especially forms).
- Page-dot-only progress with no step label or accessible progress semantics.
- Stretching pager content across a wide window or placing controls behind insets.
- Missing accessibility labels on illustrations/controls.

## States

- Steps: first, middle, final; completed, skipped, back.
- Form: empty, focused, validation error, saved.
- Permission: not requested, rationale shown, granted/denied with recovery.
- Checklist: pending, in progress, complete; primary action enabled/disabled.

## Motion

- **Spatial:** step transitions via shared axis/container transform and progress/control press feedback (default/fast spatial); sheet/dialog expand (default spatial).
- **Effects:** progress color, validation/error tint, illustration fade (fast/default effects, no bounce).
- **Guardrails:** no autoplaying essential content; under reduced motion, swap steps immediately and show static progress/state. Focus must move to the new step heading/primary control and be restored on back. Long copy, 200% text scale, and Vietnamese/other longer translations must scroll/wrap without covering Next/Skip.

## Verification

- [ ] Next/Back/Skip work; step progress text and semantics present.
- [ ] Permission rationale appears before request; denial has a recovery path.
- [ ] Form steps validate and preserve input across steps.
- [ ] 200% text scale keeps copy/controls readable and reachable; no inset overlap.
- [ ] Wide layout uses constrained column or helpful two-pane; not a stretched pager.
- [ ] Reduced-motion pass completes onboarding with immediate step changes.
- [ ] Composition is distinct from a settings form; not a generic card carousel clone.
