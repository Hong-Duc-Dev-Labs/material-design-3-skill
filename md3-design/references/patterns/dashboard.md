# Dashboard / Analytics Patterns

Default role: summarize key metrics, show trends, and support drill-down without overwhelming the user. Data accuracy and scannability outrank decoration. Recommended expressive level: **L2–L3** (single hero metric may use L3; tables and dense lists stay L1–L2).

## Approach A — KPI summary + drill-down list (L2)

- **Hierarchy:** screen title + refresh/export actions → 2–4 KPI `cards` with one visually emphasized primary metric → filter/range controls → detail `lists` or chart region.
- **Interaction:** time range uses `button-groups` (Expressive) or `segmented-buttons` (baseline); filters use `chips`; tapping a KPI opens a `bottom-sheets` or `side-sheets` breakdown; item selection opens detail; export uses `menus`; destructive actions confirm in `dialogs`.
- **Compact:** primary KPI visible first; secondary KPIs scroll horizontally or stack; one list/table scrolls below; refresh via `icon-buttons`.
- **Wide:** `navigation-rail` + main content pane; optional detail `side-sheets` or second pane; constrain chart/table width rather than stretching.
- **Components:** `app-bars`, `cards`, `lists`, `tabs`, `chips`, `button-groups`, `segmented-buttons`, `menus`, `icon-buttons`, `bottom-sheets`, `side-sheets`, `dialogs`, `snackbar`, `progress-indicators`, `wavy-progress-indicators`, `divider`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.
- **Fit:** operational dashboards, admin summaries, and metric-heavy apps.

## Approach B — Focus metric + comparison carousel (L3)

- **Hierarchy:** one hero metric card (L3 hero, 22–35% compact) with change context → `carousel` of secondary metrics → trend/chart section with text values → item list below.
- **Interaction:** swipe/scroll between metrics; tap a metric to expand an explanation or detail sheet; range selector stays pinned; refresh/export via `icon-buttons`/`menus`; time range as `tabs` or connected controls.
- **Compact:** hero metric fills the top region but leaves room for context and first list items; charts include numeric labels and summaries; no horizontal table clipping.
- **Wide:** `navigation-rail` + focus column + detail/comparison column; cap reading width; charts resize with the pane.
- **Components:** `app-bars`, `cards`, `carousel`, `lists`, `tabs`, `chips`, `button-groups`, `segmented-buttons`, `menus`, `icon-buttons`, `bottom-sheets`, `side-sheets`, `dialogs`, `snackbar`, `progress-indicators`, `wavy-progress-indicators`, `divider`, `navigation-rail`, `navigation-drawer`, `navigation-bar`.
- **Fit:** consumer analytics and dashboards centered on one headline number.

## Component notes

- **KPI cards:** use `cards` for summary metrics; give one card emphasis via size/type/surface role rather than a row of identical boxes.
- **Charts:** provide text summaries/value labels or accessible descriptions; do not rely on color alone for series/categories; avoid unlabeled custom canvas views.
- **Ranges/filters:** `button-groups` Expressive vs `segmented-buttons` baseline; `tabs` work on all tiers for time ranges if labels are short.
- **Progress:** `progress-indicators` for determinate progress; `wavy-progress-indicators` on Expressive for wave styling; `loading-indicator` only on Expressive short waits vs `progress-indicators` baseline.
- **Detail views:** `bottom-sheets` compact and `side-sheets`/pane wide; `dialogs` for destructive confirmation.
- **Wide navigation:** `navigation-rail` Expressive vs `navigation-drawer` baseline.

## Anti-patterns

- A grid of equal KPI cards with no primary metric or hierarchy.
- L4 hero typography on dense tables or long labels.
- Shadow/elevation stacking on every card.
- Charts that rely on color or hover alone, or custom canvas charts without accessibility labels.
- Stretching KPI cards/tables across the full wide window.
- Bouncing or looping animations on numbers that hurt reading.

## States

- Metrics: loading, loaded, stale/refreshing, error, empty.
- Range/filter: selected, focused, disabled, filtered-empty.
- Detail sheet/dialog: open, dismiss, focus restored.
- Values: updated timestamp, change positive/negative with non-color cue (arrow/label).

## Motion

- **Spatial:** metric card expand/detail sheet and carousel settle (default spatial); selection shape changes (fast spatial).
- **Effects:** value color/tone updates, chart series alpha/color, refresh tint (fast/default effects, no bounce on numbers/colors).
- **Guardrails:** numbers must be readable without animation; refresh and range changes update content statically under reduced motion. Avoid infinite progress decoration; determinate progress is preferred when progress is known. Long labels and large values must wrap/scale without clipping.

## Verification

- [ ] Primary metric is visibly dominant; ranges/filters update data and selected state.
- [ ] Detail sheet/pane opens with focus restoration; destructive actions confirm.
- [ ] Chart/table data has text values and non-color cues; screen reader semantics present.
- [ ] 200% text scale keeps KPI values/labels readable without clipping.
- [ ] Wide layout uses rail + constrained panes; no stretched cards.
- [ ] Reduced-motion pass updates values/refresh without animation dependency.
- [ ] Dashboard composition differs structurally from settings/file templates.
