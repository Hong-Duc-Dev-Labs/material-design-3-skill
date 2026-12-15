# Weather Patterns

Default role: current conditions for a saved city plus hourly and multi-day forecasts; city switching is the primary action. Content must stay readable over expressive color treatments. Recommended expressive level: **L3–L4 for the current-conditions hero**, **L1–L2 for hourly/daily lists**.

## Approach A — Hero current conditions + forecast feed (L3/L4)

- **Hierarchy:** current temperature (display style) + condition text + hero surface → key metrics (feels like, humidity, wind, precipitation) → hourly horizontal strip → daily forecast list.
- **Interaction:** city switcher in the top bar or a `chips`/sheet trigger; refresh is an `icon-buttons` action; tapping an hourly/daily item opens a `bottom-sheets` or `dialogs` detail; cities management opens a `bottom-sheets` on compact or `side-sheets`/pane on wide.
- **Compact:** hero takes 30–40% of the first viewport with safe insets; hourly strip scrolls horizontally with text labels; daily list scrolls below; no content hidden behind system bars.
- **Wide:** saved-city `navigation-rail`/list column + forecast column constrained to a readable width (≤720dp); do not stretch the hourly strip into tiny centered blocks.
- **Components:** `cards`, `lists`, `carousel`, `chips`, `app-bars`, `icon-buttons`, `bottom-sheets`, `side-sheets`, `dialogs`, `snackbar`, `buttons`, `divider`, `loading-indicator`, `progress-indicators`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.
- **Fit:** weather apps centered on one selected city with rich current conditions.

## Approach B — Saved-cities dashboard (L2/L3)

- **Hierarchy:** saved-city summaries first (`cards`/`lists` with city, temperature, condition) → selected city detail below or on a second pane → hourly/daily forecasts.
- **Interaction:** tapping a city updates all sections in place; add/remove city uses `bottom-sheets`/`dialogs` with fixed list and undo; refresh updates the timestamp; day detail opens in a sheet.
- **Compact:** vertical city cards + expanded selected city; forecasts remain text-labeled and scrollable.
- **Wide:** two-pane saved-city list pane + forecast detail pane; the selected city state is clear on both panes.
- **Components:** `cards`, `lists`, `carousel`, `chips`, `app-bars`, `icon-buttons`, `bottom-sheets`, `side-sheets`, `dialogs`, `snackbar`, `buttons`, `divider`, `loading-indicator`, `progress-indicators`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.
- **Fit:** multi-city weather utilities or dashboards where city comparison is frequent.

## Component notes

- **Weather icons:** always pair condition icon with a text label; never icon/color alone.
- **Hero surface:** use M3 color roles (`primaryContainer`/`tertiaryContainer` or a content-tinted container) rather than unchecked gradients; verify text contrast ≥4.5:1 body / ≥3:1 large text & graphics in light, dark, and dynamic color OFF.
- **Hourly strip:** use `carousel` or a horizontal `lists` strip with per-item time/temperature/condition; avoid unlabeled custom canvases.
- **Daily forecast:** scannable `lists`; tap opens a `dialogs` or `bottom-sheets` day detail showing high/low and condition.
- **City management:** `bottom-sheets`/`side-sheets` + `lists`; remove requires confirmation or `snackbar` undo; add from fixed list.
- **Version branches:** `loading-indicator` only on Expressive (experimental opt-in) vs `progress-indicators` baseline for refresh; `navigation-rail` Expressive vs `navigation-drawer` baseline; if filters use segments, `button-groups` vs `segmented-buttons`.
- **Wide:** split cities and forecast; constrain readable column width.

## Anti-patterns

- Icon-only condition labels or color-only alert/rain indications.
- White text on an arbitrary gradient/photo without contrast verification.
- Stretching the hourly strip or metric cards across the full 1280dp width.
- Hiding the city switch behind an unlabeled icon or deep menu.
- Applying L4 hero proportions to every forecast row.
- Forgetting insets so the hero or sheet obscures system bars/content.

## States

- Selected city: default, switching/loading, updated timestamp, refresh in progress.
- Forecast: hourly item selected/focused, day selected, empty/error state.
- Cities: selected, add, remove-undo, confirmation.
- Hero: light, dark, dynamic color ON/OFF, high contrast.

## Motion

- **Spatial:** city switch hero scale/container transform and refresh indicator settle (default/fast spatial); sheet/side-sheet expand (default spatial).
- **Effects:** content crossfade/alpha on city switch, metric color changes, refresh tint (fast/default effects, no bounce).
- **Guardrails:** content updates must be visible in the static frame when reduced motion is on; no autoplay/animated weather backgrounds that block reading or loop indefinitely. Long city names and temperatures must not clip or reflow metrics during transitions.

## Verification

- [ ] Current temperature/condition, hourly, and daily are visible and scrollable without occlusion.
- [ ] City switch updates all sections; selected city state is clear.
- [ ] Add/remove city works with confirmation/undo; day detail opens/closes with focus restoration.
- [ ] 200% text scale keeps temperature/metrics readable and strip accessible.
- [ ] Contrast verified on hero surfaces in light/dark and dynamic ON/OFF.
- [ ] Wide layout uses city pane + forecast pane or constrained column.
- [ ] Reduced-motion pass updates content/content timestamp without animation dependency.
