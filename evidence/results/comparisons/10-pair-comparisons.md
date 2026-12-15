# 10 Pairwise Comparisons (Clean-Session Outputs)

Compared artifacts: compact-light and wide screenshots in `evidence/results/screens/` for the five clean-session briefs. Each pair checks first impression, layout/interaction model, and task path; a shared skeleton would block acceptance.

## Pair 1 — Music vs Clock
- **First impression:** Music opens on album-artwork hero + thumb-zone transport dock; Clock opens on readable time/date + primaryContainer timer card.
- **Layout/interaction:** Music is media-first with a persistent bottom transport and queue navigation; Clock is a multi-section utility dashboard whose primary action is inside the timer card.
- **Task path:** Play/Pause or seek in one tap from dock vs Pause/Start inside active-timer card; different controls and reading order.
- **Shared skeleton?** No. **Verdict:** distinct.

## Pair 2 — Music vs Files
- **First impression:** Music is a L3 hero screen with artwork; Files is an L1 dense text list with breadcrumb/storage row.
- **Layout/interaction:** Music uses a bottomBar transport + queue pane; Files uses checkbox rows, contextual selection top bar, extended FAB, and rail+list+details on wide.
- **Task path:** Play/pause + seek vs open folder/select/delete/undo/sort/create folder.
- **Shared skeleton?** No. **Verdict:** distinct.

## Pair 3 — Music vs Weather
- **First impression:** Music anchors on square album artwork; Weather anchors on a temperature/condition hero with metrics.
- **Layout/interaction:** Music transport dock + queue list; Weather hourly horizontal strip + daily list + cities sheet/rail.
- **Task path:** Transport/queue selection vs city switch/refresh/day detail/city management.
- **Shared skeleton?** No. **Verdict:** distinct.

## Pair 4 — Music vs Settings
- **First impression:** Music is media hero with transport; Settings is a grouped form with a pinned split Save bar.
- **Layout/interaction:** Music two-pane on wide (now playing + queue); Settings rail + single-section detail; compact Settings scrolls grouped rows, Music scrolls hero above a dock.
- **Task path:** Playback controls vs preferences, dialogs, save menu.
- **Shared skeleton?** No. **Verdict:** distinct.

## Pair 5 — Clock vs Files
- **First impression:** Clock leads with large time numerals and a colored timer hero; Files leads with path/breadcrumb and a dense file table.
- **Layout/interaction:** Clock card sections + bottom sheet; Files multi-select rows + contextual bar + confirmation dialog + undo snackbar.
- **Task path:** Timer/alarm/stopwatch controls vs navigation/selection/sort/create-folder.
- **Shared skeleton?** No. **Verdict:** distinct.

## Pair 6 — Clock vs Weather
- **First impression:** Both have a hero-like top but content differs: time + timer card vs temperature + condition + metrics.
- **Layout/interaction:** Clock uses two-column/two-pane utility sections (timer/stopwatch/alarms); Weather uses a horizontal hourly strip and daily forecast list with city sheet.
- **Task path:** Start/pause timer, alarm switches, stopwatch laps vs switch city, refresh, day detail, manage cities.
- **Shared skeleton?** No. **Verdict:** distinct.

## Pair 7 — Clock vs Settings
- **First impression:** Clock is a hero timer dashboard; Settings is a compact grouped list with pinned Save.
- **Layout/interaction:** Clock wide uses two content panes; Settings wide uses a section `NavigationRail` + single-section detail constrained to 720dp.
- **Task path:** Timer/alarm/stopwatch actions vs preference toggles/radio/form dialogs/Save split button.
- **Shared skeleton?** No. **Verdict:** distinct.

## Pair 8 — Files vs Weather
- **First impression:** Files is information-dense utilitarian list; Weather is an expressive color hero with forecast strips.
- **Layout/interaction:** Files rail + list + details pane with contextual selection; Weather city rail + forecast column with bottom-sheet cities and day dialog.
- **Task path:** Browse/select/delete/undo/create vs switch city/refresh/add/remove/day detail.
- **Shared skeleton?** No. **Verdict:** distinct.

## Pair 9 — Files vs Settings
- **First impression:** Files is a dense browser with checkboxes/FAB; Settings is a grouped preference form with large primary Save split button.
- **Layout/interaction:** Files uses top contextual selection bar and details pane; Settings uses section navigation/rail, dialogs, switches/radio rows, pinned bottom Save bar.
- **Task path:** File operations and multi-select vs preferences and Save/menu actions.
- **Shared skeleton?** No. **Verdict:** distinct.

## Pair 10 — Weather vs Settings
- **First impression:** Weather leads with a large condition/temperature hero; Settings leads with grouped sections and a pinned Save action.
- **Layout/interaction:** Weather hourly strip/daily list/city rail; Settings form rows/radio/switch, dialogs, section rail.
- **Task path:** Forecast/city actions vs preference edit/save/clear-cache/profile.
- **Shared skeleton?** No. **Verdict:** distinct.

## Cross-brief conclusion

All 10 pairs differ in top-level hierarchy and primary interaction model; no pair shares a template that differs only by color/font/radius. Navigation reuse is legitimate: Weather and Settings both use a wide rail, but Settings uses rail as section navigation with a single detail pane while Weather pairs a saved-city rail with a forecast feed; Files uses rail + list + details (three-pane). No `five_generic_identical_screens` blocker.
