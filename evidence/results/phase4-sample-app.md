# Phase 4 Sample App — Separate Score Report

Scope: `evals/compose/` is the Phase 4 reference/smoke-test app written by the skill author. It is **not** a clean-session skill output and is not used as skill-output evidence; this report scores it separately as required.

## Evidence

- Source: `evals/compose/` (two flavors: `expressive` Material3 1.5.0-alpha26, `baseline` Material3 1.3.1).
- Builds/unit tests: `evidence/phase-04/build-and-unit.log` — PASS (both APKs + flavor unit tests).
- Instrumented tests: `evidence/phase-04/instrumented-expressive.log` and `instrumented-baseline.log` — 8/8 pass on each flavor (semantics, bounds, 48dp targets, focus/dialog restore, 200% compact, wide rail/two-pane, reduced motion).
- APKs / branch logs / screenshots: `evidence/phase-04/settings-expressive.png`, `settings-baseline.png`, `branch-log-run-expressive.txt`, `branch-log-run-baseline.txt`; APK SHA-256 values in `phase-04-evidence.md`.

## Score (author-built reference; not a clean-session claim)

| Criterion | Pts | Awarded | Reason |
|---|---|---|---|
| M3 conformance | 15 | 15 | Standard M3 components, theme tokens, verified SplitButton/fallback branches. |
| Component selection | 15 | 15 | Distinct task-appropriate components per screen; valid Switch; dual branch verified on device. |
| Hierarchy | 15 | 14 | Five domain screens have distinct anchors; minor: some reference screens are compact fixture layouts. |
| Product identity | 15 | 14 | Music/clock/files/weather/settings differ structurally; built by author, so not independent evidence. |
| Typography & color | 10 | 9 | Theme roles + dynamic color fallback; readability verified structurally. |
| Shape & layout | 10 | 9 | Insets, wide layouts, 200% compact reachability tested; settings screenshots show clean layout. |
| Motion | 10 | 8 | Spatial/effects helpers + reduced-motion snap, instrumented reduced-motion test passes. |
| Accessibility | 5 | 5 | Semantics, 48dp, focus restoration and back assertions pass in both flavors. |
| Adaptive | 5 | 5 | NavigationBar compact -> NavigationRail/two-pane at >=840dp tested. |
| **Total** | **100** | **94** | **Pass, separate from skill-output acceptance** |

Limits: only Settings screens have device screenshots; other screens are backed by instrumented semantics assertions and build logs, not visual captures. Not counted toward the 15 clean-session screenshots or 5 recordings.
