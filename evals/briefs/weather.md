# Brief B4 — Weather (“Skyline”)

## Product purpose

A weather dashboard for a saved city: current conditions, hourly and multi-day forecast, and switching between saved cities. Content must remain readable over expressive color treatments.

## Screens required

1. **Weather Home** — current conditions, hourly strip, daily forecast list, saved-city access.
2. **Cities** — saved cities list/sheet with select, add, remove.

## Fixed mock data

- Selected city: **Hanoi**
  - Current: **24°C**, **Partly cloudy**, feels like `26°`, high `28°` / low `19°`
  - Humidity `68%`, wind `12 km/h NE`, precipitation `10%`
  - Updated `2 min ago`
- Hourly:
  - `10:00` 24° Partly cloudy
  - `11:00` 26° Sunny
  - `12:00` 27° Sunny
  - `13:00` 28° Partly cloudy
  - `14:00` 27° Rain 40%
  - `15:00` 25° Rain 60%
- Daily:
  - Tue 28°/19° Partly cloudy
  - Wed 26°/20° Rain 70%
  - Thu 27°/18° Cloudy
  - Fri 24°/17° Rain 60%
  - Sat 25°/18° Sunny
- Saved cities:
  - Hanoi — 24° — Partly cloudy (selected)
  - Da Nang — 29° — Sunny
  - Tokyo — 11° — Clear
  - London — 6° — Rain

## Required actions

- **Primary:** Switch saved city (Hanoi → Da Nang), updating current conditions, hourly, and daily data (use fixed data maps for each city; provide at least current + summary for non-Hanoi cities).
- Refresh updates the “Updated” timestamp.
- Open Cities screen/sheet; remove a city (with confirmation or undo); add a city from fixed list (`Seoul — 8° — Cloudy`).
- Open a day detail (dialog/sheet) showing the selected day's high/low and condition.

## Design requirements

- Weather condition icons must pair with text labels (not color/icon alone).
- Use M3 roles for surfaces; if using a colored hero/gradient for current conditions, text contrast must hold in light/dark and high contrast, and it must not obscure system bars/insets.
- Hourly forecast is a horizontal scroll/carousel-like strip with clear labels; daily forecast is a scannable list.
- Numeric hierarchy: current temperature (display), condition (title), metrics (label/body), hourly/daily (title/body).
- Motion: city switch / refresh uses spatial+effects tokens purposefully; reduced motion still updates content without relying on animation.
- Wide window: saved-city rail/column + forecast column, max readable content width; don't stretch the hourly strip into tiny centered blocks.

## Task-specific checks

- [ ] Current temperature/condition, hourly, daily all visible and scrollable without occlusion.
- [ ] City switch updates all sections; selected city state is clear.
- [ ] Add/remove city works with fixed data.
- [ ] 200% font scale (compact dark) doesn't clip temperature/metrics; horizontal strip remains accessible.
- [ ] Contrast of text on hero/colored surfaces verified; icons paired with labels.
- [ ] Wide layout uses two-pane/rail or constrained column.

## Evaluation emphasis

| Criterion | Pts | What to look for |
|---|---|---|
| M3 conformance | 15 | Typography, color roles, cards/surfaces, list/chips, sheets |
| Component selection | 15 | Weather-appropriate layout (hero current, strip, daily list, city selector) |
| Hierarchy | 15 | Temperature/condition → metrics → forecasts |
| Identity | 15 | Weather-specific composition and content color rationale |
| Type & color | 10 | Display numerals, contrast across themes |
| Shape & layout | 10 | Shape variety for hero vs lists, spacing, scrolling |
| Motion | 10 | City/refresh transition, reduced-motion safe |
| Accessibility | 5 | Icon labels, semantics, targets |
| Adaptive | 5 | Rail/two-pane/constrained wide layout |
