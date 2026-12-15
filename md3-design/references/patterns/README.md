# Domain Patterns Index

These patterns are **task-specific starters**, not a universal template. Load **only the one file** matching the current product domain. Each file provides two genuinely different layout approaches (different hierarchy or interaction model), anti-patterns, valid catalog component IDs, states, and motion guidance.

| Domain | File | Typical role | Recommended expressive level |
|---|---|---|---|
| Music / media playback | [music.md](music.md) | Playback control, queue/library browsing | L3–L4 hero; L1–L2 lists |
| Clock / timer / alarm | [clock.md](clock.md) | Glanceable time, timers, stopwatch, alarms | L2–L3 |
| File manager | [file.md](file.md) | Dense file browsing, selection, actions | L1–L2 |
| Weather | [weather.md](weather.md) | Current conditions, forecasts, saved cities | L3–L4 hero; L1–L2 lists |
| Settings | [settings.md](settings.md) | Grouped preferences, forms, toggles | L1–L2 |
| Gallery / media collection | [gallery.md](gallery.md) | Photo/media grid, albums, selection | L2–L4 |
| Dashboard / analytics | [dashboard.md](dashboard.md) | KPIs, charts, drill-down lists | L2–L3 |
| Productivity | [productivity.md](productivity.md) | Tasks, notes, calendar, capture | L2 |
| Communication | [communication.md](communication.md) | Inbox, conversations, messaging | L1–L3 |
| Onboarding | [onboarding.md](onboarding.md) | First-run setup, permissions, walkthrough | L2–L3 |

## How to use a pattern file

1. Read [design-workflow.md](../creativity/design-workflow.md) and [expressive-levels.md](../creativity/expressive-levels.md) first for a new/redesigned primary screen; skip them for small fixes.
2. Load **one** pattern file and pick or adapt one of its two approaches. Do not combine every pattern or load all files.
3. Verify each component ID with `python scripts/lookup_component.py --id <ids> --tier <tier>` and check version branches in [api-compatibility.md](../platforms/api-compatibility.md) before writing Kotlin.
4. Treat the pattern's component lists as candidates; load only the 3–5 components the chosen layout actually needs via [selection-guide.md](../components/selection-guide.md).
5. Apply the level's measurable parameters and the motion rules from [expressive-levels.md](../creativity/expressive-levels.md). Use [motion.md](../foundations/motion.md) and [adaptive.md](../foundations/adaptive.md) only when needed.

## Pattern rules

- **Two approaches per domain are structurally different.** Approach A and B must not be interchangeable by changing color, font, or corner radius.
- **Component IDs are catalog IDs** from [catalog.json](../components/catalog.json). Version-specific alternatives are called out as fallbacks.
- **Dense information stays calm.** Settings, files, and data lists stay at L1–L2 even when the app also has an expressive hero elsewhere.
- **No Essentials defaults.** Grouped cards, pitch-black surfaces, floating pill toolbars, and global font swaps are Essentials product choices; use them only for an explicitly requested Essentials-style task (see [sameerasw-essentials.md](../inspiration/sameerasw-essentials.md)).
- **States and motion are part of the pattern.** Verify non-color cues and reduced-motion behavior for every approach.
