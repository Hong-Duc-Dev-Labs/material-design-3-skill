# Expressive Clock (dev778g-me)

- Repo: https://github.com/dev778g-me/expressive-clock
- Audited commit: `b37741010c132428602c18cc91d26f9683251e73` (2026-12-01, v0.1.6)
- License: **MIT** for project code (Copyright 2026 Rayane Bouafia); bundled fonts under **OFL 1.1** (`THIRD-PARTY-NOTICES.md`, `licenses/OFL-1.1.txt`). Attribution required.

## What it is

An Android clock app with alarms, timers, stopwatch, world clock, and home-screen widgets, built with Kotlin/Jetpack Compose and M3 Expressive. Good domain reference for the **clock/timer** and **settings** briefs and for adaptive layout.

Key files at the audited commit:

- `app/src/main/java/com/dev/expressiveclock/ui/ClockApp.kt` — shell, tabs, transitions, floating toolbar + FAB.
- `ui/theme/Theme.kt`, `ui/theme/Type.kt`, `ui/theme/Palettes.kt` — expressive theme, typography, palettes.
- `ui/responsive/AppWindowSizeInfo.kt`, `ui/responsive/TwoPaneLayout.kt` — two-pane behavior.
- `ui/screens/timers/TimersScreen.kt` + `TimersComponents.kt`, `ui/screens/stopwatch/StopwatchScreen.kt`, `ui/screens/alarms/`, `ui/screens/settings/SettingsScreen.kt`, `ui/screens/WorldClockScreen.kt`.
- `ui/sheets/PillDial.kt` — custom dial picker.

## Observed design decisions

- **Theme:** `MaterialExpressiveTheme` with `MotionScheme.expressive()`; dynamic color on API 31+, seed-based scheme fallback via materialkolor (palette style, contrast level, color spec); optional AMOLED black override with tonal elevation disabled; edge-to-edge transparent system bars.
- **Typography:** Google Sans Flex variable font with optical size (`opsz`) per style and weights 400/500/700; full baseline + emphasized type scale.
- **Navigation/actions:** bottom `HorizontalFloatingToolbar` with vibrant colors beside a 56dp vibrant FAB; `LookaheadScope` animates the FAB width/alpha/scale with motion-scheme specs; connected `ButtonGroup` for segmented choices.
- **Time screens:** large stacked digits/clock faces; dialogs and bottom sheets for creating alarms/timers; custom pill dial for time picking; world clock list with custom accessibility action to remove a city.
- **Adaptive:** switches to two panes when width and height are both >= 600dp, with 24dp pane gap; uses `LocalConfiguration` rather than adaptive window size classes.

## Limitations / cautions

- Only two size classes (compact/expanded) at 600dp; current M3 has five breakpoints (compact/medium/expanded/large/extra-large). Do not copy its breakpoint logic blindly.
- Mixes `MaterialTheme.motionScheme` with hardcoded springs in dock/timer/stopwatch/top-bar animations.
- No reduced-motion handling (`areAnimatorsEnabled`/duration scale) found.
- Feature-heavy app with services, permissions, widgets; not a generic UI kit.

## Takeaway for the skill

Use as a reference for time-based product hierarchy and expressive theming, not as a template. See [`../foundations/adaptive.md`](../foundations/adaptive.md) and [`../foundations/motion.md`](../foundations/motion.md) for the official rules.
