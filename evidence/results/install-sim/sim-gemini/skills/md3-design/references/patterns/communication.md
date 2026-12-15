# Communication Patterns

Default role: scan conversations or messages, read a thread, compose/send, and triage with lightweight actions. Unread/status must be obvious without color alone. Recommended expressive level: **L1–L2 for inbox/conversation lists**, optional **L2–L3 for thread header/composer focus**; avoid hero treatment on dense message lists.

## Approach A — Conversation list + thread detail (L2)

- **Hierarchy:** top `app-bars` title + search/compose actions → `tabs` (All, Unread) → conversation `lists` with name/snippet/time and `badges` for unread count → thread view with message `lists` and composer.
- **Interaction:** selecting a conversation opens thread; wide shows list + thread in two panes; compose uses `text-fields` with send `icon-buttons`; attachments/secondary actions open `bottom-sheets`; errors/undo use `snackbar`.
- **Compact:** `navigation-bar` for top-level destinations; conversation rows dense with readable snippets; composer remains above the navigation bar/insets and is not covered.
- **Wide:** `navigation-rail` + conversation list pane + thread pane; empty-state guidance when no conversation is selected.
- **Components:** `app-bars`, `lists`, `tabs`, `badges`, `search`, `text-fields`, `icon-buttons`, `bottom-sheets`, `snackbar`, `dialogs`, `menus`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.
- **Fit:** messaging and email-style inbox apps.

## Approach B — Inbox triage with filters and contextual actions (L1/L2)

- **Hierarchy:** filter row (`chips` or `tabs`) → dense message `lists` with leading avatar/icon and unread indicator → contextual selection actions.
- **Interaction:** multi-select enters with `checkbox` or long-press; contextual `toolbar-docked`/`toolbar-floating` (Expressive) or `bottom-app-bar` (baseline) shows count + archive/delete; mark-read/archive actions update with `snackbar` undo; destructive deletes confirm in `dialogs`; swipe gestures (if used) must have an accessible menu alternative.
- **Compact:** high-density list with clear unread/badge cues; filter chips scroll horizontally; contextual toolbar replaces normal actions without hiding list context entirely.
- **Wide:** `navigation-rail` + dense list pane + reading/detail pane; keep line length constrained.
- **Components:** `app-bars`, `lists`, `chips`, `tabs`, `checkbox`, `badges`, `search`, `toolbar-docked`, `toolbar-floating`, `bottom-app-bar`, `dialogs`, `snackbar`, `menus`, `bottom-sheets`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.
- **Fit:** high-volume inbox triage, notifications, or team feeds.

## Component notes

- **Conversation rows:** use dense `lists`, not giant `cards`; unread state uses weight/icon/badge plus semantics, not color alone.
- **Unread counts:** `badges` with short values (max 4 characters including `+`).
- **Composer:** `text-fields` with label and validation; send as `icon-buttons` with `contentDescription`; keep composer above insets and navigation bar.
- **Selection/actions:** `checkbox` semantics for selection mode; contextual toolbar shows selected count and disables actions appropriately.
- **Overlays:** `bottom-sheets` for attachments/details; `dialogs` for destructive confirmations; `snackbar` for undo/error.
- **Version branches:** `toolbar-docked`/`toolbar-floating` Expressive vs `bottom-app-bar` baseline; `navigation-rail` Expressive vs `navigation-drawer` baseline; `loading-indicator` Expressive short waits vs `progress-indicators` baseline.
- **Accessibility/long text:** avatars are decorative or labeled; long names/snippets wrap/ellipsis; timestamps don't push names off-screen at 200% text.

## Anti-patterns

- Styling a chat/inbox as a settings list of toggles or identical cards.
- Tiny avatars/touch targets below 48dp.
- Unread or online status conveyed only by color or a badge with no semantics.
- Composer hidden behind the navigation bar or keyboard/insets.
- Swipe-only actions with no accessible alternative.
- Infinite typing dots or pulsing badges without a reduced-motion stop.
- L4 hero compositions inside dense message lists.

## States

- Inbox: default, unread, selected/multi-selected, empty, loading, error.
- Thread: message list, sending, failed (retry), typing/presence (non-essential).
- Composer: focused, empty, invalid/error, attached item.
- Selection toolbar: count visible, disabled actions, confirm/undo.

## Motion

- **Spatial:** new message slide/fade and composer/sheet expand (default/fast spatial); selection toolbar reveal; badge/count changes stay subtle.
- **Effects:** read/unread tint, send-button state, snackbar fade (fast effects, no bounce).
- **Guardrails:** unread/playing/status must be clear in static frames under reduced motion; stop typing/presence loops and disable slide transitions. Avoid scroll-jank animation on long lists. Long/localized text must wrap without hiding the composer or action controls.

## Verification

- [ ] Open conversation, send message, and return with focus/selection preserved.
- [ ] Unread state and selection have semantics/non-color cues; badges are short.
- [ ] Multi-select actions work with contextual toolbar; swipe alternatives exist if gestures used.
- [ ] 200% text scale keeps snippets/names readable and composer reachable.
- [ ] Wide layout uses rail + list/detail or constrained panes.
- [ ] Reduced-motion pass stops typing/presence loops and keeps send/unread usable.
- [ ] Composition is distinct from settings and file-browser layouts.
