# Gallery / Media Collection Patterns

Default role: browse visual media, find items by album/time, inspect a single item, and select/act on media. Visual content leads, but controls and metadata must remain readable and accessible. Recommended expressive level: **L3–L4 for media hero/immersion regions**, **L1–L2 for albums, lists, and selection toolbars**.

## Approach A — Visual-first grid with highlight carousel (L3/L4)

- **Hierarchy:** recent/featured `carousel` (L3 hero) → filters (`tabs` or `chips`) → adaptive media grid of tiles → item detail.
- **Interaction:** tap a tile opens item detail via container transform; long-press enters multi-select; contextual `toolbar-docked` or `toolbar-floating` (Expressive) or `bottom-app-bar` (baseline) shows count + share/delete; item actions open a `bottom-sheets`; delete confirmation `dialogs` + `snackbar` undo.
- **Compact:** 2–3 column media grid with clear touch targets (≥48dp); carousel scrolls horizontally with visible labels/teasers; top `app-bars` has title and select/search action.
- **Wide:** `navigation-rail` + larger grid or grid + detail pane; constrain caption width; do not stretch tiles into huge single-column cards.
- **Components:** `carousel`, `tabs`, `chips`, `cards`, `lists`, `app-bars`, `search`, `bottom-sheets`, `dialogs`, `snackbar`, `checkbox`, `toolbar-docked`, `toolbar-floating`, `bottom-app-bar`, `navigation-bar`, `navigation-rail`, `navigation-drawer`, `icon-buttons`.
- **Fit:** photo galleries, media libraries, and visual-first collections.

## Approach B — Album-first collection browser (L2)

- **Hierarchy:** albums/folders list with cover thumbnails → album detail grid/list → individual item view.
- **Interaction:** browse collections first with dense `lists`; opening an album shows a grid/carousel of its items; `tabs` switch Favorites/Recents/Albums; `search` finds items; selection uses `checkbox` and contextual actions; share/delete via `bottom-sheets`/`menus` and `dialogs`.
- **Compact:** list rows show cover, album name, item count/date; album detail grid scrolls; create/import action as `floating-action-button` or `extended-fab` only when relevant.
- **Wide:** `navigation-rail` + album pane + item pane (list-detail) with constrained captions.
- **Components:** `lists`, `cards`, `carousel`, `tabs`, `chips`, `search`, `app-bars`, `checkbox`, `bottom-sheets`, `menus`, `dialogs`, `snackbar`, `floating-action-button`, `extended-fab`, `toolbar-docked`, `toolbar-floating`, `bottom-app-bar`, `navigation-bar`, `navigation-rail`, `navigation-drawer`, `icon-buttons`.
- **Fit:** media managers organized primarily by albums, folders, or events.

## Component notes

- **Media tiles:** build tiles with `cards` or surfaces that keep images/content clipped to a documented shape; pair selection with a visible check/badge, not color alone.
- **Highlight carousel:** use `carousel` (multi-browse/uncontained stable in Material3 1.5.0; experimental parallax requires opt-in); keep off-screen items accessible and labeled.
- **Filters/search:** `tabs` or `chips` for categories; `search` for text queries.
- **Selection actions:** `toolbar-docked`/`toolbar-floating` on Expressive vs `bottom-app-bar` baseline; `bottom-sheets` for share/album actions; `dialogs` for destructive confirm; `snackbar` for undo.
- **Item detail:** large media with metadata below; use container transform from tile to detail but keep a static fallback.
- **Version branches:** `navigation-rail` vs `navigation-drawer`; `toolbar-docked`/`toolbar-floating` vs `bottom-app-bar`; `button-groups` vs `segmented-buttons` for view/sort segments.
- **Wide:** multi-column grid or list-detail; keep captions readable.

## Anti-patterns

- Overlaying dense metadata on every grid tile so names become unreadable.
- Using the same card size/radius for every item and section (no hierarchy).
- Touch targets below 48dp to fit more thumbnails.
- Selection or favorite indicated only by color.
- Full-bleed hero/carousel hiding navigation or insets.
- Applying L4 hero treatment to album lists or selection toolbars.
- Grid cells without accessibility labels (image content description or item title).

## States

- Grid/list: default, focused, selected, multi-selected, loading, empty, error.
- Carousel: idle, dragging, focused/selected item.
- Detail: media loaded, metadata collapsed/expanded, share sheet open.
- Selection toolbar: visible with count, disabled, destructive action confirmation, undo.

## Motion

- **Spatial:** tile→detail container transform, carousel fling/settle, selection check/shape change (default/fast spatial).
- **Effects:** favorite/selection tint, overlay/scrim alpha, loading fade (fast/default effects, no bounce).
- **Guardrails:** never rely on shared-element animation to reveal content; under reduced motion, open detail immediately and show selection statically. Carousel parallax must be opt-in and disabled with reduced motion. Captions/long localized titles must not clip during transforms; verify 200% text scale on detail metadata.

## Verification

- [ ] Grid/album navigation and item detail open/close with focus restoration.
- [ ] Multi-select shows count and semantics; share/delete confirm/undo works.
- [ ] Carousel and grid items have labels and ≥48dp targets; selection is not color-only.
- [ ] 200% text scale keeps captions/navigation readable without clipping.
- [ ] Wide layout uses rail + multi-column grid or list-detail.
- [ ] Reduced-motion pass opens detail without container-transform dependency.
- [ ] Visual-first composition is distinct from settings and file-browser templates.
