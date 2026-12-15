# Design Workflow (Primary Screens)

Use this workflow for a new screen/app or a redesign of a primary screen. For a named small fix, skip to "Small-fix scope" at the end.

Run the steps in order; each step uses the output of the previous one.

## Step 1 — Write the brief facts

Before sketching layouts, write these four lines explicitly:

| Field | Required content |
|---|---|
| **Target user** | Who uses the screen and in what context (one-handed on phone, glanceable timer, scanning files on tablet, etc.) |
| **Primary action** | The single action the screen exists to support; it must remain prominent and reachable |
| **Priority content** | What the user must see first, second, and third (usually 3 levels) |
| **Constraints** | Capability tier, target configs (compact light, compact dark with 200% text, wide), mock data limits, localization/long-text risk, reduced-motion requirement |

If data is missing, state the assumption; do not invent product requirements silently.

## Step 2 — Sketch 3 genuinely distinct layouts

Write three options (A, B, C). Each option must state:

1. **Hierarchy order** — what is visually first, second, third (for example: "timer numerals → Start/Pause → presets → alarms").
2. **Interaction model** — how the primary action is reached (direct button, docked transport bar, list-first with detail expansion, two-pane master-detail, etc.).
3. **Compact layout** — regions from top to bottom and what scrolls.
4. **Wide layout** — what is revealed, divided into panes, resized, repositioned, or swapped (not just stretched).
5. **Component family** — 3–6 catalog component IDs that carry the layout.

### Distinctness test

Remove color, font, and corner-radius labels from the descriptions. The three options must still differ in **visual hierarchy or interaction model**. Reject any option that is only:

- the same structure with different colors or tinted surfaces,
- the same layout with a different typeface or type size,
- the same layout with rounder or squarer corners,
- the same layout with a different icon set or decorative illustration.

If two options fail this test, replace one with a different hierarchy or interaction model before continuing.

## Step 3 — Select one and record rejections

Choose one option and write:

- **Selected:** option name.
- **Why:** tie it to the target user, primary action, and constraints.
- **Rejected A/B:** one concrete reason each (not "less pretty"). Reasons may be reachability, scan density, hierarchy conflict, 200% text clipping risk, wide-layout weakness, motion interference, or mismatch with the primary action.

## Step 4 — Choose an expressive level

Select one level from [expressive-levels.md](expressive-levels.md) (L1 Utilitarian/Calm → L4 High-Impact/Hero Expressive) using the product role and the hero proportion rules. Record the level and its parameters:

- hero area proportion (measured as % of compact viewport height),
- information density (rows/sections visible, base spacing),
- shape contrast (range of M3 corner tokens),
- typography scale jump (hero style vs body style ratio),
- elevation/tonal separation (surface container roles and shadow use),
- motion tier (Standard vs Expressive; spatial vs effects specs).

Do not pick a high level just to look expressive; dense settings, files, and dashboards stay at L1–L2.

## Step 5 — Record states, motion, and verification

List every state the screen/component can show (default, focused, selected, pressed, disabled, loading, error, empty, playing/paused, etc.), note non-color cues, then define motion and verification:

- **Motion:** spatial vs effects specs, transition pattern if any, and reduced-motion fallback.
- **Verification:** primary action test, state visibility test, 200% text pass, wide layout check, reduced-motion pass, contrast and 48dp target checks, and any domain-specific check.

## Decision record template

```text
Brief: <target user> | <primary action> | <priority content> | <constraints>
Option A: <hierarchy + interaction + compact/wide + components>
Option B: ...
Option C: ...
Distinctness check: <confirms differences in hierarchy/interaction, not styling>
Selected: <A/B/C> because <reason tied to brief>
Rejected: <A/B/C> because <concrete reason>
Expressive level: <L1-L4> | hero <%> | density <rows/spacing> | shape <range> | type jump <ratio> | surfaces <roles> | motion <tier>
States: <list + non-color cues>
Motion: <spatial/effects specs + transition + reduced motion>
Verification: <commands/tests/measurements>
```

## Small-fix scope

When the request names one control or region (for example a Switch, a single row, or a slider label):

1. Do **not** run the three-option screen workflow.
2. Read only the relevant component row in [selection-guide.md](../components/selection-guide.md) and look up that component with `lookup_component.py`.
3. Record the affected component, its current state, its capability-tier branch (if any), and the exact fix.
4. Touch only the affected composable/region; leave app shell, navigation, theme, and unrelated screens unchanged.
5. Verify the named defect, semantics, 48dp target, and 200% text behavior for that region.

## Anti-patterns

- Proposing three options that are all the same template with different color schemes.
- Skipping the target user/primary action and jumping straight to cards.
- Choosing L4 for a settings form or dense file list.
- Treating a 2-pane wide layout as "the phone column with bigger margins".
- Writing verification as "looks good" without a command, test, semantics dump, or measurement.
- Rebuilding the app shell to fix one component.
