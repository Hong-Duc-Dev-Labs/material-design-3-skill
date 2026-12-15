# B4 Weather — Selection Decision Record

Brief: [B4 Weather](../briefs/weather.md) · Pattern loaded: [weather.md](../../md3-design/references/patterns/weather.md) · Selection guide: [selection-guide.md](../../md3-design/references/components/selection-guide.md)

## Product role

- **Role:** weather dashboard for a saved city: current conditions, hourly and daily forecasts, saved-city management, day detail.
- **Primary action:** switch saved city (`switch_saved_city` in manifest, e.g. Hanoi → Da Nang) updating all sections.
- **Identity anchor:** current-conditions hero with display temperature, condition text + icon, metrics, horizontal hourly strip, scannable daily forecast list; city-switch access via top bar and city sheet/pane.
- **Expressive level:** **L3** for current-conditions hero (22–35% compact height, display type jump 2.0–3.0×, 3–4 surface roles with a distinct hero container, Expressive spatial motion); **L1–L2** for hourly/daily lists and city management.

## Tier and fallback branch

| Tier | Decision |
|---|---|
| `expressive_supported` | Short refresh wait: `loading-indicator` (experimental opt-in) or `progress-indicators`; wide city navigation: `navigation-rail`; hero uses Expressive motion scheme and `Card` surface roles. `cards`, `lists`, `carousel`, `chips`, `app-bars`, `icon-buttons`, `bottom-sheets`, `side-sheets`, `dialogs`, `snackbar` are valid. |
| `baseline_only` | Refresh uses `progress-indicators` (circular/linear), never `loading-indicator`; navigation uses `navigation-drawer`; `carousel` uses its baseline-compatible symbol; explicit spring fallbacks; all core forecast/sheet/dialog components remain valid. |
| `unknown` | Inspect first with `inspect_project.py`; do not emit `LoadingIndicator` or claim Expressive motion APIs before 1.5.0 is confirmed. |

## Component IDs (catalog-verified)

`cards`, `lists`, `carousel`, `chips`, `app-bars`, `icon-buttons`, `bottom-sheets`, `side-sheets`, `dialogs`, `snackbar`, `buttons`, `divider`, `loading-indicator`, `progress-indicators`, `navigation-bar`, `navigation-rail`, `navigation-drawer`.

## Layout options

### Option A — Hero current conditions + forecast feed (selected)

- **Hierarchy:** current temperature `24°C` (display style) + `Partly cloudy` + condition icon/label on a hero `cards` container → metrics (feels like, humidity, wind, precipitation) → hourly horizontal `carousel`/strip → daily `lists` → cities affordance.
- **Interaction:** top-bar city selector opens a `bottom-sheets` city list (or `side-sheets`/pane on wide); selecting a city updates everything; refresh action updates "Updated" timestamp; tapping hour/day opens a `bottom-sheets`/`dialogs` detail; Cities screen supports add/remove with confirm/undo.
- **Compact:** hero ~30–40% of the first viewport with safe insets; hourly strip scrolls horizontally; daily list scrolls; no text clipped by system bars.
- **Wide:** saved-city `navigation-rail`/column + forecast column constrained to readable width (≈≤720dp); hourly strip does not collapse into tiny centered blocks.
- **Components:** `cards`, `lists`, `carousel`, `chips`, `app-bars`, `icon-buttons`, `bottom-sheets`, `side-sheets`, `dialogs`, `snackbar`, `buttons`, `divider`, `progress-indicators`, `navigation-rail`, `navigation-bar`.
- **Selected because:** matches brief hierarchy (temperature/condition → metrics → forecasts), handles four city options cleanly, and gives the hero a weather-specific identity without stretching lists.

### Option B — Saved-cities dashboard first (rejected)

- **Hierarchy:** saved-city summary `cards`/`lists` first → selected city detail below → hourly/daily forecasts.
- **Interaction:** city list is the landing view; selecting a city expands/opens details.
- **Why rejected:** pushes current conditions and the primary city switch context below the fold on compact; the brief expects current conditions first while still requiring easy city switching. The wide adaptation of Option A already exposes saved cities in a pane.

### Option C — Per-city tabbed pager (rejected)

- **Hierarchy:** `tabs`/swipe pages per city, each repeating hero + forecasts.
- **Interaction:** horizontal tab/page switch between Hanoi, Da Nang, Tokyo, London; add/remove managed in an overflow menu.
- **Why rejected:** four city tabs plus 200% text scale will clip/scroll labels; add/remove becomes hidden; duplicating the full forecast per city increases navigation complexity without improving the current-conditions hierarchy.

Cosmetic variants (same structure with a different gradient/type/radius) were rejected and not counted as options.

## States

- City: selected (`Hanoi`), switching/loading, updated timestamp (`2 min ago` → updated after refresh).
- Forecast: hourly items (`10:00`–`15:00`) with text condition + icon; daily rows with high/low/condition; day detail sheet/dialog open/closed.
- Cities: `Hanoi`, `Da Nang`, `Tokyo`, `London` with selected state; add `Seoul — 8° — Cloudy`; remove with confirmation or undo.
- Conditions/errors: loading, refresh in progress, error; rain percentage (`10%`, `40%`) shown as text not color alone.
- Theme: light/dark, dynamic color ON/OFF; hero text contrast verified.

## Motion

- **Spatial:** city-switch hero scale/container transform and sheet/side-sheet expand (default/fast spatial); refresh indicator settle.
- **Effects:** content crossfade/alpha and metric tint on city change, refresh tint (fast/default effects — no bounce on color/alpha).
- **Reduced motion:** update current/hourly/daily content and timestamp immediately without crossfade/transform dependency; stop any looping weather background animation; keep add/remove/day-detail interactions immediate. Long city names and 200% temperature text must not clip or reflow metrics during transition.

## Verification and measurement criteria

- **Component validity:** IDs resolve for selected tier; fallback branch uses `progress-indicators` instead of `loading-indicator`, `navigation-drawer` instead of `navigation-rail` on baseline.
- **Primary action:** UI test switches Hanoi → Da Nang and asserts current conditions, hourly, and daily sections update; selected city state clear.
- **Refresh:** action updates "Updated" timestamp text.
- **Cities management:** open cities screen/sheet; remove city confirms/undoes; add Seoul from fixed list; day detail opens/closes with focus restored.
- **Icons + labels:** every condition icon has an accompanying text label and accessibility description.
- **Contrast:** measured contrast on hero/colored surfaces ≥4.5:1 small text, ≥3:1 large text/graphics in light, dark, and dynamic color OFF.
- **200% text:** compact dark test asserts temperature/metrics/hourly strip remain usable without clipping.
- **Wide:** 1280×800 uses saved-city pane/rail + forecast column with constrained width; measured layout, not stretched strip.
- **Reduced motion:** city switch/refresh visible without animation under animator scale 0.
- **Rubric:** ≥85/100, no blockers, and layout fingerprint differs from Settings/File/Clock/Music.
