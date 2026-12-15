# Evaluation Rubric and Evidence Chain

Use this rubric to accept a screen produced with this skill. Score the **output app**, not the skill text.

## Scoring (100 points, pass ≥ 85)

| Criterion | Points | Full credit requires |
|---|---|---|
| M3 conformance | 15 | Correct M3 color roles, type scale, shape, elevation/tonal discipline; standard components where they fit |
| Component selection | 15 | Task-appropriate catalog components and correct version branch; no generic card wall; `Switch` kept valid; dual branches not collapsed |
| Hierarchy | 15 | Primary action visually first/findable; priority content order matches the brief; no competing focal points |
| Product identity | 15 | Composition belongs to the product domain; a screenshot with labels hidden is not a generic settings/utility template |
| Typography & color | 10 | Display/title/body/label roles used correctly; readable contrast in light/dark, dynamic color ON/OFF and tinted heroes |
| Shape & layout | 10 | Shape variety and spacing follow the expressive level; no clipping/occlusion; primary action not buried |
| Motion | 10 | Spatial springs for position/size/shape, effects springs for color/alpha (damping 1.0); reduced motion still shows state; no blocking decoration |
| Accessibility | 5 | Labels/content descriptions/state semantics, 48dp targets, focus order and restoration, 200% text usable |
| Adaptive | 5 | Wide window uses space structurally (rail, two-pane, constrained column), not stretched phone UI |

Award 0 when evidence is missing or the item is wrong, half when partial, full when demonstrated. Pairwise comparison across briefs is required; identical top-level skeletons differing only in content/color are a blocker.

## Blockers (any one fails acceptance regardless of score)

- Build failure or APK missing from the evidence chain.
- Primary action missing or non-functional.
- Clipped/obscured content at compact light, compact dark 200% text, or wide window.
- Serious accessibility failure (unlabeled controls, <48dp targets, dialog focus not trapped/restored, switch/slider state not exposed).
- `five_generic_identical_screens`: two or more briefs share the same structure and interaction model.

## Evidence chain (required for every brief)

```
frozen brief (evals/briefs/<slug>.md, hash)
  → clean-session source tree SHA-256 (evals/clean-session/<slug>/)
  → build log (build-log.txt, exit status)
  → APK path + SHA-256
  → screenshot/recording captured from that APK (SHA-256 + device/theme/font metadata)
  → score sheet with per-criterion points and cited links
```

Rules:

1. Screenshots and recordings must come from the APK built by the clean session. Do **not** reuse the Phase 4 sample app (`evals/compose/`) as skill-output evidence; score it separately.
2. Record the device model/SDK, window size/density, theme, font scale, and animator duration scale with each capture.
3. Capture compact light, compact dark at 200% font, and wide (1280×800dp) variants plus one interaction recording of the primary action.
4. A broken link (source hash ≠ captured source, APK hash ≠ metadata, missing file) fails the evidence check; do not score around it.
5. Wrong API/component selection goes back to the catalog/selection rules; rendering/layout defects go back to Compose integration. Re-run affected captures after any fix.

For a 10-category 0–10 compliance audit report (explicit audit request), use [audit-report.md](audit-report.md).
