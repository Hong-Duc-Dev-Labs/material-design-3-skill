# MD3 Compliance Audit Report Template

Use for an explicit "audit / review M3 / check compliance" request (see [rubric.md](rubric.md) for evidence rules). Inspect the actual source and, when available, run the app; do not score from memory.

## Procedure

1. Identify the target: file paths or module (source audit) or a running screen/APK (visual + accessibility audit). Record the Compose Material3 version via `scripts/inspect_project.py`.
2. Run `python scripts/audit_components.py <paths> --tier <tier>` for deterministic deprecated/alpha-only/version-branch findings; treat its output as evidence, not the whole review.
3. Score each category 0–10:
   - **9–10**: fully compliant, correct tokens/patterns and evidence.
   - **7–8**: mostly compliant, minor issues (pass).
   - **4–6**: partial compliance, significant gaps (warn).
   - **1–3**: major violations or mostly non-M3/MD2 patterns (fail).
   - **0**: absent or not applicable.
4. Status thresholds: pass ≥7, warn 4–6, fail ≤3. Overall = average × 10 (out of 100), but list blockers separately: they fail acceptance regardless of average.

## Categories and Compose checks

| Category | Check |
|---|---|
| Color tokens | `MaterialTheme.colorScheme` roles only; intended `on*` pairs; no arbitrary `Color(0x...)` surfaces; light/dark + dynamic ON/OFF checked |
| Typography | `MaterialTheme.typography` roles (display/headline/title/body/label); emphasized styles where appropriate; no raw `sp` styles for body unless justified |
| Shape | `MaterialTheme.shapes` tokens; outer − padding = inner radius; MaterialShapes opt-in only |
| Elevation | Tonal surface roles first; shadows only for floating/protected separation |
| Components | M3 composables and correct version branch (`Switch` stays; `SplitButtonLayout` on expressive, `Button`+`DropdownMenu` on baseline; alpha-only APIs flagged) |
| Layout & adaptive | Window size classes/adaptive APIs, rail/two-pane/constrained width; no phone column stretched to 1280dp; 200% font reflow; 48dp targets |
| Navigation | Bar compact / rail expanded; no drawer+tabs conflicts; back/predictive-back behavior; state survives resize |
| Motion | `MaterialTheme.motionScheme`/`MaterialExpressiveTheme`; spatial vs effects; interruptible springs; reduced-motion static state |
| Accessibility | Labels/content descriptions/state semantics, focus order/restoration, 48dp targets, error/state announcements; accessibility tree dump checked |
| Theming | `MaterialTheme` + light/dark/dynamic fallback; no theme overrides inside screens; 1–2 seeded schemes under a single owner |

## Report format

```markdown
# MD3 Compliance Audit Report

Target: <paths or screen/APK>
Date: <date>
Material3 tier: <expressive_supported | baseline_only | unknown> (from inspect_project.py)
Overall Score: <X>/100

## Scores by Category
| Category | Score | Status | Evidence |
|---|---|---|---|
| Color tokens | X/10 | pass/warn/fail | file:line or screen/test evidence |
| Typography | X/10 | ... | |
| Shape | X/10 | ... | |
| Elevation | X/10 | ... | |
| Components | X/10 | ... | |
| Layout & adaptive | X/10 | ... | |
| Navigation | X/10 | ... | |
| Motion | X/10 | ... | |
| Accessibility | X/10 | ... | |
| Theming | X/10 | ... | |

## Blockers
[List build failure, missing primary action, obscured content, serious accessibility failure, identical generic screens — each with evidence.]

## Critical Issues (0–3)
[Specific file:line / screen and concrete fix.]

## Warnings (4–6)
[Concrete fix.]

## Passing (7–10)
[What is done well.]

## Recommended Fixes (Priority Order)
1. ...
```

## Compose quick checks

```bash
# Hardcoded colors in Kotlin
grep -rn "Color(0x" --include='*.kt' <paths>
# Deprecated / alpha-only / and version-branch rules
python scripts/audit_components.py <paths> --tier <tier>
# Material2 imports left in a Compose M3 project
grep -rn "androidx.compose.material\." --include='*.kt' <paths>
```

Report partial state and unavailable verification (e.g. no emulator for screenshots) explicitly; an unverified category cannot claim full credit.
