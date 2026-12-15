# Official M3 Components & AndroidX Compose Material 3 Snapshot

Read date: **2026-12-15**
Method: headless Chromium (JS-capable) crawl of `https://m3.material.io/components` and each component overview page; `https://developer.android.com/jetpack/androidx/releases/compose-material3` via its markdown alternate (`.md.txt`).
Raw evidence:
- `evidence/baseline/raw/m3-components-pages.json` (36 component pages, full rendered main text)
- `evidence/baseline/raw/androidx-compose-material3.md.txt` (release notes snapshot, 3310 lines)

## 1. Catalog overview (m3.material.io/components)

The components landing page groups **36 component overview pages** into: Buttons, Date & time pickers, Loading & progress, Navigation, Sheets, and All other components (App bars, Badges, Cards, Carousel, Checkbox, Chips, Dialogs, Divider, Lists, Menus, Radio button, Search, Sliders, Snackbar, Switch, Tabs, Text fields, Toolbars, Tooltips).

Read date and source URL for every row: `2026-12-15`, `https://m3.material.io/components/<slug>/overview` (exception: `split-button` at `https://m3.material.io/components/split-button`).

### Status key
- **Compose** / **Compose Expressive** = as printed in the page's “Availability & resources” table.
- `Expressive only` = page lists `Jetpack Compose: Expressive` available but no baseline Compose row.
- `not listed` = no row in that availability table.
- `unverified (table empty)` = page's availability section rendered without a table; do not infer from silence.

### Inventory table

| Component slug | Variants / at-a-glance (summary) | Compose | Compose Expressive | Expressive update / status |
|---|---|---|---|---|
| button-groups | standard, connected; shape morph on press/select; replaces segmented button; sizes XS–XL; single/multi/selection-required | Expressive only | Available | May 2025 — shape, motion, width changes; connected replaces segmented |
| buttons | default, toggle; elevated/filled/tonal/outlined/text; 5 sizes XS–XL; round/square shapes | Available | Available | May 2025 — more shapes/sizes, toggle, shape morph on press/select |
| extended-fab | small, medium, large; label needed to explain action | Available | Available | May 2025 — three sizes; baseline extended FAB no longer recommended |
| fab-menu | opens from FAB with 2–6 actions; one size; not with extended FAB; primary/secondary/tertiary | Expressive only | Available | May 2025 — replaces speed dial/stacked small FABs |
| floating-action-button | FAB, medium FAB, large FAB; most important action | Available | Available | May 2025 — new sizes and colors; small FAB no longer recommended |
| icon-buttons | default, toggle; color/size/width/shape configurations | Available | Available | May 2025 — wider shapes/sizes, shape changes when selected, group interaction |
| segmented-buttons | single-select, multi-select; 2–5 items | Available | not listed | May 2025 — **no longer recommended**; use connected button group |
| split-button | primary action + menu trigger; XS–XL; elevated/filled/tonal/outlined | Expressive only | Available | May 2025 — new component; menu button spins and changes shape |
| date-pickers | docked, modal, modal input | Available | not listed | No Expressive update section on overview |
| time-pickers | scroll, dial, input; 12/24h; horizontal/vertical | unverified (table empty) | unverified | Oct 2026 — added scroll time picker, expressive styling (Compose calls Expressive “vibrant”) |
| loading-indicator | loading indicator, contained loading indicator; indeterminate replacement; pull-to-refresh | Expressive only | Available | May 2025 — for waits under ~5s; replaces most indeterminate circular indicators |
| progress-indicators | linear, circular; optional wavy active track | Available | Available | Expressive wave/height configs (no dated Expressive update block captured) |
| navigation-bar | 3–5 equal destinations; compact/medium breakpoints | Available | Available | May 2025 — new flexible navigation bar, shorter, horizontal items in medium windows |
| navigation-drawer | standard, modal | Available | not listed | May 2025 — **no longer recommended**; use expanded navigation rail |
| navigation-rail | 3–7 destinations + optional FAB; medium–extra-large; collapsed/expanded | Available | Available | May 2025 — collapsed/expanded rail; expanded rail replaces drawer |
| bottom-sheets | standard, modal; secondary content | Available | not listed | No Expressive update section on overview |
| side-sheets | standard, modal; optional content | Unavailable | not listed | No Expressive update section on overview |
| app-bars | search app bar, small, medium flexible, large flexible; 1–2 actions | Available | Available | May 2025 — new search app bar |
| badges | small, large; max 4 chars incl. `+` | Available | not listed | No Expressive update section on overview |
| cards | elevated, filled, outlined | Available | not listed | No Expressive update section on overview |
| carousel | multi-browse, uncontained, uncontained multi-aspect, hero, center-aligned hero, full-screen | Available | not listed | No Expressive update section on overview |
| checkbox | multi-select from list; indeterminate state | Available | not listed | No Expressive update section on overview |
| chips | expressive: filter, input; baseline: filter, input, assist, suggestion | Available | not listed (page lists Compose Expressive “Filter chip” / “Input chip” variants) | Expressive update changed filter/input shape/color; assist/suggestion migrate to XS buttons; Compose calls Expressive “vibrant” |
| dialogs | basic, full-screen | Available | not listed | No Expressive update section on overview |
| divider | grouping separator | Available | not listed | No Expressive update section on overview |
| lists | standard/segmented styles; expressive list added | unverified (table empty) | unverified | Dec 2025 — segmented visual style, selection treatment, slots; baseline list still available |
| menus | vertical menus; gaps, dividers, submenus; vibrant colors | Available | Available | Nov 2025 — new shapes, color styles, selection states, refined submenu motion |
| radio-button | single selection from list | Available | not listed | No Expressive update section on overview |
| search | search bar, search view; contained/divided styles; suggestions | unverified (table empty) | unverified | Feb 2025 — new visual style, motion, flexible trailing icons; contained recommended |
| sliders | standard, centered, range; 5 sizes; horizontal/vertical; optional inset icon | unverified (table empty) | unverified | May 2025 — orientation, shape sizes, inset icon; Expressive shapes/motion |
| snackbar | short process updates; auto-dismiss or persistent | Available | not listed | No Expressive update section on overview |
| switch | independent on/off toggle | Available | not listed | No Expressive update section on overview |
| tabs | primary, secondary; horizontally scrollable | Available | not listed | No Expressive update section on overview |
| text-fields | filled, outlined | Available | not listed | No Expressive update section on overview |
| toolbars | docked toolbar, floating toolbar (expressive); bottom app bar (baseline) | Bottom app bar: Available | Docked + Floating: Available | Bottom app bar **no longer recommended**; docked/floating toolbars are the expressive variants; don't show toolbar and navigation bar together |
| tooltips | plain, rich | Available | not listed | No Expressive update section on overview |

### Important Expressive status notes
- **No longer recommended in M3 Expressive:** segmented buttons (use connected button group), navigation drawer (use expanded navigation rail), baseline extended FAB, bottom app bar (use docked/floating toolbar), small FAB, assist/suggestion chips (use XS buttons).
- **Expressive-only components with no baseline equivalent on the page:** button groups, FAB menu, split button, loading indicator, docked/floating toolbars.
- **Not verified from the M3 page:** availability tables for `time-pickers`, `lists`, `search`, `sliders` rendered empty in the headless crawl. Their existence/expressive APIs in Compose were checked against AndroidX 1.5.0 notes below; treat per-component status as *unverified on M3 page* until read again in a future phase.

## 2. AndroidX Compose Material 3 cross-reference

Source: `https://developer.android.com/jetpack/androidx/releases/compose-material3` (read 2026-12-15).

| Field | Value |
|---|---|
| Latest update on page | December 02, 2026 |
| Stable release | **1.5.0** |
| Release candidate | none listed |
| Beta release | none listed |
| Alpha release | **1.6.0-alpha02** (December 02, 2026) |
| Declared stable dependency | `androidx.compose.material3:material3:1.5.0` (plus `material3-window-size-class:1.5.0`; `material3-adaptive-navigation-suite:1.6.0-alpha02`) |

### 1.5.0 (stable; release notes section dated Nov 18, 2026)
Expressive components graduated to stable (except list below):
- Expressive buttons: `ToggleButton`, `ElevatedToggleButton`, `FilledTonalToggleButton`, `OutlinedToggleButton` (shape morph, `ButtonSize`, icon slots), `SplitButton` (replaces `SplitButtonLayout`), `ButtonGroup` (adaptive width squish, overflow indicators).
- Expressive text fields: `TextFieldDefaults.roundedShape`, `tonalColors()`, `TextFieldLabelPosition.Inside / Cutout`.
- Expressive chips: `FilterChip`, `ElevatedFilterChip`, `InputChip` with shape-morphing selection and padding/arrangement options.
- Expressive menus: `SelectableDropdownMenuItem`, `CheckableDropdownMenuItem`, `DropdownMenuPopupPositionProvider`; submenus.
- Expressive time pickers: `VibrantTimePickerDialog`, scrollable `TimePicker`, `ScrollField`.
- Wavy progress: `WavyLinearProgressIndicator`, `WavyCircularProgressIndicator`.
- Toolbars & list items: `FloatingToolbar` / `HorizontalFloatingToolbar`; Expressive and Segmented `ListItem`; `InteractiveListItem`.
- Search: `AppBarWithSearch` (experimental), `ExpandedDockedSearchBarWithGap`, `ExpandedFullScreenContainedSearchBar`.
- Theming: `MaterialTheme.expressiveLightColorScheme`, `MaterialTheme.materialExpressTheme`; single theme composition local; `MaterialTheme.motionScheme` replaces deprecated `LocalMotionScheme`.
- Also stabilized: `BottomAppBar`, `TopAppBar` variants (`MediumFlexibleTopAppBar`, `LargeTopAppBar`, `LargeFlexibleTopAppBar`, `TwoRowsTopAppBar`), slot-based `SearchBar`, core `Slider`/`RangeSlider`, multi-browse/uncontained `Carousel`, `LocalRippleThemeConfiguration`, `BasicAlertDialog`.
- New dedicated `material3-ripple` artifact (inset focus rings).

**Remaining experimental APIs in 1.5.0:**
- `LoadingIndicator`, `ContainedLoadingIndicator`, `LoadingIndicatorDefaults`, `PullToRefreshDefaults.LoadingIndicator`
- `MaterialShapes`, `toShape`, `toPath`
- `AppBarWithSearch` / colors
- `Modifier.carouselParallaxScrollEffect`
- Standalone static `BottomSheet`

**Behavior / source-breaking changes relevant to this skill:**
- `Slider` / `RangeSlider`: stateless overloads deprecated in favor of `SliderState` / `RangeSliderState`; `onValueChange` required and moved in parameter list; `RangeSliderState.activeRangeStart/End` renamed `startValue/endValue`.
- `SecureTextField` defaults to `TextObfuscationMode.System`.
- `ModalBottomSheet` / `BottomSheetScaffold` no longer auto-remove `PartiallyExpanded`; anchors controlled via `rememberBottomSheetState`; sheets respect `MaterialTheme.motionScheme`.
- `TopAppBarDefaults` scroll behaviors now take `ScrollableState`; `isAtTop` renamed `isAtStart`.
- Compile SDK note: some A2UI/Compose libraries moved to compileSdk 37.1; workspace SDK currently has platforms 34–36 (see `environment-check.md`).

### 1.6.0-alpha02 (December 02, 2026)
- Added `Shapes.full`, `Shapes.none`, `ShapeDefaults.Full`, `ShapeDefaults.None`; fixed `Shapes.copy()` resetting size-increased tokens.
- `Typography` letterSpacing fixes to match M3 spec: `displayLarge -0.25sp`, `titleMedium 0.15sp`, `bodyMedium 0.25sp`, `displayLargeEmphasized -0.25sp`, `bodyLargeEmphasized 0.5sp`.
- Switch drag/animation improvements; expressive `ListItem`/`SegmentedListItem` performance; time picker a11y fixes.
- 1.6.0-alpha01: `HorizontalSharedAxisNavigationTransitions` / `FadeThroughNavigationTransitions` with predictive back; stateful TextField APIs promoted (stateless overloads deprecated); Material3 depends on `graphics-shapes:1.1.0`.

## 3. Gaps recorded as unverified
1. M3 availability tables for `time-pickers`, `lists`, `search`, `sliders` rendered without rows; do not claim page-level availability status for those four.
2. M3 pages with no “M3 Expressive update” block (date pickers, bottom/side sheets, badges, cards, carousel, checkbox, dialogs, divider, radio button, snackbar, switch, tabs, text fields, tooltips) are recorded as “no Expressive update section on overview” — not proof that no subtle token or spec update exists on their Specs pages.
3. Component **specs** pages (sizes, paddings, per-component tokens) were not crawled in Phase 1; only overview/variants/availability/expressive-status were in scope.
4. AndroidX release notes reflect the page at read time; library versions can change after 2026-12-15.
