---
name: md3-design
description: Design, redesign, audit, or fix Material 3 (M3 Expressive) Android Jetpack Compose UI. Use for new screens/apps, UI redesigns, component or UI audits, targeted small fixes such as a Switch or row control, and explicitly requested Essentials-style utility UIs. Routes to minimal references per task for English and Vietnamese prompts. Not for Flutter, web, iOS, or Material Views/XML UI.
when_to_use: "Use when designing, redesigning, auditing, or fixing Material 3 / M3 Expressive Android Jetpack Compose UI, including single-component fixes and explicitly requested Essentials-style patterns."
category: design
keywords: [material-3, m3-expressive, jetpack-compose, android, ui-design, ui-audit]
argument-hint: "<new-screen|redesign|audit|fix> [brief, path, or component]"
compatibility: "Target apps: Android Jetpack Compose Material3 1.3+ (baseline) or 1.5+ (Expressive). Scripts: Python 3.9+ standard library on Windows, macOS, Linux."
license: MIT
metadata:
  version: "1.0.0"
---

# MD3 Design (Material 3 + M3 Expressive)

Design task-appropriate Material 3 UI for Android Jetpack Compose. Select components from the catalog, respect the project's Material3 version, and verify with text evidence. This skill is tuned for text-only models: load small references on demand, never dump the full catalog or all domain patterns.

## Core rules

1. **Route before reading.** Identify the task type in Step 1, then read only the 1–2 reference files listed for it. Never read `catalog.json` directly; use the lookup script.
2. **Tier before code.** Run the project inspector before choosing version-dependent components. Never assume Expressive APIs exist on `baseline_only` or `unknown` projects.
3. **Design from the task.** Each product domain has a distinct composition. Reject solutions that only swap colors, fonts, or corner radii (see [design-workflow.md](references/creativity/design-workflow.md) and [expressive-levels.md](references/creativity/expressive-levels.md)).
4. **No forced kit.** Never force `SampleScreen`, `EssentialsAppShell`, or Essentials styling on a request. Use Essentials patterns **only** when the user explicitly asks for Essentials or clearly selects a matching utility pattern (grouped settings, floating pill toolbar, adaptive list-detail), after reading [sameerasw-essentials.md](references/inspiration/sameerasw-essentials.md).
5. **Small fixes stay small.** When the request names one control or region (for example "fix the Switch"), inspect and edit only that component. Do not touch the app shell, navigation, theme, or other screens unless the component itself requires it.
6. **Text-verifiable checks.** State changes, labels, semantics, and layout constraints must be checkable from build logs, UI tests, accessibility dumps, and measurements — not only screenshots.
7. **Answer in the user's language.** Prompts may be English or Vietnamese; match intent, not exact keywords.

Run the steps in order; each step uses the output of the previous one.

## Step 1 — Route the request

| Request type | Typical signals | Load ONLY these | Scripts to run |
|---|---|---|---|
| New screen / app | "new screen", "design an app", "build a screen" | [creativity/README.md](references/creativity/README.md), [design-workflow.md](references/creativity/design-workflow.md), [expressive-levels.md](references/creativity/expressive-levels.md), **one** file from [patterns/README.md](references/patterns/README.md), [selection-guide.md](references/components/selection-guide.md) | `inspect_project.py`, `lookup_component.py` |
| Redesign | "redesign", "revamp", "modernize" | [design-workflow.md](references/creativity/design-workflow.md), [expressive-levels.md](references/creativity/expressive-levels.md), one matching pattern file, [selection-guide.md](references/components/selection-guide.md), [api-compatibility.md](references/platforms/api-compatibility.md) | `inspect_project.py`, `audit_components.py`, `lookup_component.py` |
| UI / component audit | "audit", "review M3", "check components" | [selection-guide.md](references/components/selection-guide.md), [api-compatibility.md](references/platforms/api-compatibility.md), [rubric.md](references/evaluation/rubric.md), one foundation file if a specific topic is questioned | `inspect_project.py`, `audit_components.py` |
| Small component fix | one named control/row, e.g. "fix the Switch" | [selection-guide.md](references/components/selection-guide.md) row for that control; [api-compatibility.md](references/platforms/api-compatibility.md) only if version-branching; lookup the one component | `inspect_project.py` only when tier matters, `lookup_component.py` |
| Essentials-style request | explicit "Essentials", "giống Essentials", user picks a matching utility pattern | [sameerasw-essentials.md](references/inspiration/sameerasw-essentials.md), one relevant pattern file | `inspect_project.py`, `lookup_component.py` |

Do not load creativity files for audits or small fixes. Do not load more than one domain pattern file.

## Step 2 — Inspect the project tier

Run from this skill package directory:

```bash
python scripts/inspect_project.py /path/to/android-project
```

- `expressive_supported` (Material3 1.5.0+ stable): Expressive branch is available. Use `MaterialTheme.motionScheme` and stable Expressive components.
- `baseline_only` (Material3 < 1.5.0): use baseline components, catalog `fallback` mappings, and explicit `spring(dampingRatio, stiffness)` values. Keep `Switch`, `Checkbox`, `RadioButton`, `Button`, `IconButton`, and `FloatingActionButton`.
- `unknown`: resolve with `dependencyInsight` on a trusted project, then re-run with `--resolved`; do not claim Expressive support or emit `SplitButtonLayout` yet.

If declarations conflict, report the conflict and the resolve command from [api-compatibility.md](references/platforms/api-compatibility.md). Never upgrade dependencies automatically.

## Step 3 — Design decision (primary screens only)

For a new or redesigned primary screen, follow [design-workflow.md](references/creativity/design-workflow.md):

1. Write the target user, primary action, priority content, and constraints.
2. Sketch **3 genuinely distinct layouts** that differ in hierarchy or interaction model. Reject variations that only change color, font, or corner radius.
3. Pick 1 option and record why the other 2 were rejected.
4. Choose one of the 4 measurable expressive levels in [expressive-levels.md](references/creativity/expressive-levels.md) (L1 Utilitarian to L4 Hero Expressive) and apply its structural parameters.

For a small fix, skip this step and record only the affected component's state, tier, and verification.

## Step 4 — Select components

Use the compact lookup script instead of reading the catalog:

```bash
python scripts/lookup_component.py --task "Save with options" --tier expressive_supported
python scripts/lookup_component.py --id switch --tier baseline_only
python scripts/lookup_component.py --intent "confirm destructive action" --tier baseline_only --limit 4
```

- Load only 3–5 components for the current screen.
- Follow [selection-guide.md](references/components/selection-guide.md) task rows.
- **Save with options (dual branch):** `expressive_supported` (1.5.0 stable+) → `split-button` (`SplitButtonLayout` + `SplitButtonDefaults.LeadingButton/TrailingButton`; never the alpha-only `SplitButton` wrapper); `baseline_only` → `buttons` + `menus` (`Button` + `DropdownMenu`). Never collapse both branches into the fallback.
- **Toggle notifications:** `switch` (`Switch`) on every tier; never flag it as legacy or replace it with a button.
- **Single-choice segments:** `button-groups` on `expressive_supported`; keep `segmented-buttons` on `baseline_only`.
- **Short loading (<~5 s):** `loading-indicator` only on `expressive_supported` (experimental opt-in); otherwise `progress-indicators`.
- **Wide navigation:** `navigation-rail` on `expressive_supported`; `navigation-drawer` remains valid on `baseline_only`.
- Check exact imports, opt-ins, snippets, motion, and fallbacks only through the lookup output and [api-compatibility.md](references/platforms/api-compatibility.md).
- Reusable state-hoisted Compose examples live in `assets/component-examples/`; copy only the file you need. Compose setup, source-set branching, and text-verifiable tests are in [android-compose.md](references/platforms/android-compose.md).

## Step 5 — Implement and verify

- Use `MaterialTheme` color, typography, shape, and motion tokens. Read a foundation file (under `references/foundations/`) only for the topic you need.
- **Motion:** use spatial springs (`*SpatialSpec`) for position, size, bounds, and shape morphing; use effects springs (`*EffectsSpec`) for color, alpha, and elevation. Never apply bounce to color or alpha. No decorative animation that blocks interaction. Static frame must show state when animations are disabled. Read [motion.md](references/foundations/motion.md) for details and [expressive-levels.md](references/creativity/expressive-levels.md) for level-to-motion tiers.
- **Adaptive:** design compact and wide layouts; use rail/two-pane/constrained width on wide windows. Read [adaptive.md](references/foundations/adaptive.md) when layout changes across breakpoints.
- **Access:** 48dp targets, labels/states on controls, 200% text scale without clipping, focus preservation, and reduced-motion behavior (`ANIMATOR_DURATION_SCALE == 0`). Read [accessibility.md](references/foundations/accessibility.md) if needed.
- **Verify on the code in question:** build/static checks, UI tests or accessibility dumps for primary actions and state, 200% font compact pass, wide layout pass, reduced-motion pass, and both branches when a dual-branch component is used.

## Small-fix fast path (Switch example)

1. Read only the relevant row in [selection-guide.md](references/components/selection-guide.md) and run `python scripts/lookup_component.py --id switch --tier <tier>`.
2. Locate the Switch composable/row. Change only its sizing, state, semantics, or surrounding row layout needed for the fix.
3. Keep `Switch` on all tiers. Do not replace it with a button, restyle the theme, or rewrite the screen shell.
4. Verify the named defect and its semantics/48dp target; report the exact files changed.

## Essentials-style path

Only when explicitly requested or clearly selected by the user:

1. Read [sameerasw-essentials.md](references/inspiration/sameerasw-essentials.md) and one matching domain pattern file from [patterns/README.md](references/patterns/README.md).
2. Reuse ideas (grouped settings containers, adaptive list-detail, optional floating toolbar) with MIT attribution where code is reused. Do not copy pitch-black surfaces, Google Sans Flex, or 24dp cards as global defaults.
3. Re-verify against official M3 tokens and tier compatibility; never assume `SampleScreen` or `EssentialsAppShell` exists.
4. Optional state-hoisted helpers: list groups from `assets/essentials/README.md`, run `python scripts/install_essentials.py --module <module> --package <pkg> --dry-run`, then install without `--dry-run`. They are off by default and never overwrite user files without `--force`.

## Reference map

- Creativity and workflow: [README.md](references/creativity/README.md), [design-workflow.md](references/creativity/design-workflow.md), [expressive-levels.md](references/creativity/expressive-levels.md)
- Domain patterns: [patterns/README.md](references/patterns/README.md) (load one file)
- Components: [selection-guide.md](references/components/selection-guide.md), [catalog.json](references/components/catalog.json) (machine-readable; use the lookup script)
- Foundations: [README.md](references/foundations/README.md)
- Platform/version rules: [api-compatibility.md](references/platforms/api-compatibility.md)
- Compose integration: [android-compose.md](references/platforms/android-compose.md); examples in `assets/component-examples/`; optional Essentials patterns in `assets/essentials/README.md`
- Evaluation rubric and evidence chain: [rubric.md](references/evaluation/rubric.md)
- Inspiration: [README.md](references/inspiration/README.md)

## Done checklist

- [ ] Task routed and only the minimal references/scripts were used.
- [ ] Capability tier recorded from `inspect_project.py` (or explicitly not needed for a tier-independent small fix).
- [ ] Component IDs come from the catalog lookup; version branches are correct and `Switch` stays valid.
- [ ] Primary-screen designs record 3 distinct options, a selected option, rejection reasons, and an expressive level.
- [ ] Motion uses spatial vs effects springs correctly and works with reduced motion.
- [ ] Compact light, compact dark at 200% text scale, wide window, and primary actions were checked with text evidence.
- [ ] Fixed bottom docks/bars reserve space so content is not covered at 200% text, and primary actions/FABs expose labels in the accessibility tree (uiautomator/TalkBack dump), not only visually.
- [ ] No unrequested app-shell rewrite and no forced Essentials styling.
