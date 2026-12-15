# Selection Decision Walkthroughs (Phase 3)

These records show how a model using the md3-design skill should move from a frozen brief to concrete decisions: task routing, capability tier, component IDs, fallback branch, layout options, expressive level, states, motion, and verification. They are also used to prove that the five evaluation briefs do **not** collapse into one generic template.

## Files

| Record | Brief | Focus |
|---|---|---|
| [music-player.md](music-player.md) | [B1 Music Player](../briefs/music-player.md) | Artwork hero + transport anchor, queue/list, baseline fallback |
| [settings.md](settings.md) | [B5 Settings](../briefs/settings.md) | Dual-branch Save with options, valid `Switch`, grouped preferences |
| [clock-timer.md](clock-timer.md) | [B2 Clock & Timer](../briefs/clock-timer.md) | Time-first dashboard vs mode tools, timer controls, alarm switches |
| [file-manager.md](file-manager.md) | [B3 File Manager](../briefs/file-manager.md) | Dense browser, contextual selection actions, delete/undo |
| [weather.md](weather.md) | [B4 Weather](../briefs/weather.md) | Current-conditions hero, hourly strip, saved-city switching |
| [routing-checks.md](routing-checks.md) | — | English/Vietnamese prompts, small-fix `Switch`, explicit Essentials request |

## Required fields in every decision brief

Each record below includes:

1. **Product role** and primary action from the brief.
2. **Capability tier** handling and **fallback branch** (never collapse dual branches).
3. **Component IDs** — every ID must exist in `md3-design/references/components/catalog.json`.
4. **3 layout options** that differ in hierarchy or interaction model, with explicit rejection reasons for the 2 not selected. Cosmetic variants (color/font/radius only) are rejected and not counted as options.
5. **Expressive level** (L1–L4) with measurable parameters from `md3-design/references/creativity/expressive-levels.md`.
6. **States** and non-color cues.
7. **Motion** using spatial vs effects springs, plus reduced-motion behavior.
8. **Verification / measurement criteria** (text-checkable commands, UI tests, semantics dumps, layout measurements, rubric blockers).

## Anti-template proof across the five briefs

| Brief | Distinct layout anchor (hierarchy/interaction) | Expressive level |
|---|---|---|
| Music | Artwork-led Now Playing; transport anchored in thumb zone; queue in sheet/side pane | L3 hero; L1–L2 queue |
| Clock | Live time header → active timer card → alarms list; tabbed or mode-focused tools | L2–L3 |
| File | Breadcrumb path → dense rows with metadata; multi-select contextual action bar + dialog/undo | L1–L2 |
| Weather | Current-conditions hero with metrics → hourly horizontal strip → daily list → city sheet/pane | L3 hero; L1–L2 lists |
| Settings | Grouped preference rows with section headers; primary dual-branch Save action | L1–L2 |

No two briefs share the same top-level structure or primary interaction. A result that changes only colors, fonts, or corner radii between briefs is a blocking failure (`five_generic_identical_screens` in `evals/briefs/manifest.json`).

## Verification commands used for these records

```bash
cd md3-design
python scripts/validate_catalog.py
python -m unittest discover -s scripts/tests -v
python scripts/lookup_component.py --id <comma-separated IDs> --tier <tier>
```

Component IDs referenced in `md3-design/references/patterns/` and `evals/selection/` are additionally checked against `catalog.json` with a Python script.
