# Workspace documentation

Living documentation for the `md3-design` workspace. These pages own **why** things are shaped this way and **where** the authoritative owner lives; they do not restate commands, schemas, procedures, or run results.

## Docs route

| Document | Answers |
|---|---|
| [`project-overview.md`](project-overview.md) | Product intent, users, scope/non-goals, terminology, key decisions. |
| [`architecture.md`](architecture.md) | Repository boundaries, dependency direction, variation seams and invariants. |
| [`development.md`](development.md) | How to change the package or harness, which checks to run, rerun/archive policy, docs rules. |
| [`evaluation.md`](evaluation.md) | Acceptance contract, required evidence classes, evidence chain, provenance, limits. |
| [`../README.md`](../README.md) | Workspace front door and repository map. |

## Authority map

Each concern has one owner. Link to the owner; do not copy its rules or values here.

| Concern | Owner | Kind |
|---|---|---|
| Skill task routing, core rules, done checklist | [`md3-design/SKILL.md`](../md3-design/SKILL.md) | Living |
| Package install, requirements, layout, verification commands, verified baseline | [`md3-design/README.md`](../md3-design/README.md) | Living |
| Material3 version tiers, API status, opt-ins, deprecated APIs, dual-branch and motion fallback rules | [`md3-design/references/platforms/api-compatibility.md`](../md3-design/references/platforms/api-compatibility.md) | Living |
| Compose setup, source-set branching, text-verifiable tests | [`md3-design/references/platforms/android-compose.md`](../md3-design/references/platforms/android-compose.md) | Living |
| Capability detection, lookup, audit, catalog validation and reference updates | [`md3-design/scripts/inspect_project.py`](../md3-design/scripts/inspect_project.py), [`lookup_component.py`](../md3-design/scripts/lookup_component.py), [`audit_components.py`](../md3-design/scripts/audit_components.py), [`validate_catalog.py`](../md3-design/scripts/validate_catalog.py), [`update_references.py`](../md3-design/scripts/update_references.py) with tests in [`scripts/tests/`](../md3-design/scripts/tests/) | Living (executable) |
| Component catalog and selection rows | [`md3-design/references/components/catalog.json`](../md3-design/references/components/catalog.json), [`selection-guide.md`](../md3-design/references/components/selection-guide.md) | Living (data) |
| Foundations: motion, adaptive, accessibility, color, typography, shape, spacing, elevation | [`md3-design/references/foundations/README.md`](../md3-design/references/foundations/README.md) | Living |
| Creativity workflow, expressive levels, domain pattern index | [`md3-design/references/creativity/README.md`](../md3-design/references/creativity/README.md), [`patterns/README.md`](../md3-design/references/patterns/README.md) | Living |
| Inspiration sources and third-party boundaries | [`md3-design/references/inspiration/README.md`](../md3-design/references/inspiration/README.md), [`md3-design/NOTICE.md`](../md3-design/NOTICE.md) | Living |
| Optional Essentials helpers, opt-in rule, installer safety, migration | [`md3-design/assets/essentials/README.md`](../md3-design/assets/essentials/README.md), [`manifest.json`](../md3-design/assets/essentials/manifest.json), [`install_essentials.py`](../md3-design/scripts/install_essentials.py) | Living |
| Compose component examples | [`md3-design/assets/component-examples/README.md`](../md3-design/assets/component-examples/README.md) | Living |
| Scoring rubric, blockers, evidence-chain rules, compliance audit report format | [`md3-design/references/evaluation/rubric.md`](../md3-design/references/evaluation/rubric.md), [`audit-report.md`](../md3-design/references/evaluation/audit-report.md) | Living |
| Frozen briefs, target/model configs, scoring manifest, required evidence | [`evals/briefs/README.md`](../evals/briefs/README.md), [`evals/briefs/manifest.json`](../evals/briefs/manifest.json) | Living contract |
| Selection decision walkthroughs and anti-template proof | [`evals/selection/README.md`](../evals/selection/README.md) | Living contract |
| Clean-session acceptance harness, commands, environment notes | [`evals/regression/README.md`](../evals/regression/README.md) and its scripts | Living (executable) |
| Blinded installed-catalog routing trace | [`evals/routing/README.md`](../evals/routing/README.md), `build_prompt.py`, `grade_trace.py`, `cases.json`, `catalog-snapshot.json` | Living method, stateful runs |
| Author-built reference app | [`evals/compose/`](../evals/compose/); records in [`evidence/phase-04/phase-04-evidence.md`](../evidence/phase-04/phase-04-evidence.md), [`evidence/results/phase4-sample-app.md`](../evidence/results/phase4-sample-app.md) | Living fixture, stateful records |
| README preview app | [`evals/preview/now-playing/DESIGN.md`](../evals/preview/now-playing/DESIGN.md); provenance in [`evidence/preview/README.md`](../evidence/preview/README.md) | Illustration, stateful provenance |
| Acceptance results, iteration log, limits, skill provenance | [`evidence/results/README.md`](../evidence/results/README.md), [`evidence/results/skill-provenance.json`](../evidence/results/skill-provenance.json) | Stateful |
| Packaging and install/rollback acceptance records | [`evidence/results/README.md`](../evidence/results/README.md), `evidence/results/dist/`, [`evidence/results/install-acceptance.json`](../evidence/results/install-acceptance.json) | Stateful |
| Baseline inventory and environment checks | [`evidence/baseline/`](../evidence/baseline/) | Stateful |
| Phase plans, journals, reviews | `plans/` (local-only, gitignored; not required for using or maintaining the tracked workspace) | Stateful (local, ignored by git) |
| License and third-party attribution | [`md3-design/LICENSE`](../md3-design/LICENSE), [`md3-design/NOTICE.md`](../md3-design/NOTICE.md), [`md3-design/assets/essentials/NOTICE.md`](../md3-design/assets/essentials/NOTICE.md) | Living |

## Maintenance rules for these docs

- Add a living authority beside its executable owner, then add a row here rather than copying its content.
- Keep stateful records dated and scoped under `evidence/` or `plans/`; never move their values into a living doc by copy.
- Update commands in their owning README or script; link from here.
