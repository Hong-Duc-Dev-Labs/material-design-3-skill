# Material Design 3 Skill workspace

Workspace for **md3-design**, an agent skill for designing, redesigning, auditing, and fixing Material 3 / M3 Expressive Android Jetpack Compose UI. The installable skill package is in [`md3-design/`](md3-design/); the rest of the workspace evaluates it and records the evidence behind that evaluation.

<img src="md3-design/assets/preview/glow-hero.png" alt="Glow now playing — Material 3 Expressive preview built with md3-design">

*Preview screen built by running the skill's own design workflow — see [`md3-design/README.md`](md3-design/README.md) and [`evidence/preview/README.md`](evidence/preview/README.md).*

## Who works here

- **Skill maintainers and AI collaborators** edit the package, rerun affected evaluations, and keep living docs aligned with executable owners.
- **Android engineers and agents** consume the packaged skill; start at [`md3-design/README.md`](md3-design/README.md) and [`md3-design/SKILL.md`](md3-design/SKILL.md).

## Repository map

| Path | Role | Ships with skill? |
|---|---|---|
| [`md3-design/`](md3-design/) | Shipped skill package: task router (`SKILL.md`), references, executable scripts, optional assets, license and notices. | Yes |
| [`evals/`](evals/) | Evaluation fixtures and harnesses: frozen briefs, selection walkthroughs, reference app, preview app, regression/evidence tooling, routing trace. | No |
| [`evidence/`](evidence/) | Stateful records: run outputs, captures, logs, score sheets, packaging and install results. | No |
| `plans/` | Historical planning journal, phase plans, reviews. Local only (ignored by git); not part of the tracked documentation route. | No |
| [`docs/`](docs/) | Living workspace documentation that routes to owners instead of duplicating them. | No |

The shipped skill is self-contained for use: routed references, scripts, and assets live inside `md3-design/` and do not require `evals/`, `evidence/`, or `plans/` at runtime. `evals/` consumes the package; `evidence/` records runs; provenance notes in package docs or catalog metadata may cite workspace-only paths for audit trail. See [`docs/architecture.md`](docs/architecture.md).

## Documentation

Start at [`docs/README.md`](docs/README.md) for the docs index and authority map.

- [`docs/project-overview.md`](docs/project-overview.md) — intent, users, scope, terminology, key decisions.
- [`docs/architecture.md`](docs/architecture.md) — boundaries, variation seams, invariants.
- [`docs/development.md`](docs/development.md) — maintainer workflow, validation entry points, rerun policy.
- [`docs/evaluation.md`](docs/evaluation.md) — acceptance contract, evidence chain, provenance.

## Verify and package

Commands live with their executable owners, not here:

- Skill package checks and smoke runs: [`md3-design/README.md`](md3-design/README.md) (*Verify this skill*).
- Reference app and clean-session acceptance harness: [`evals/regression/README.md`](evals/regression/README.md), with the reference app's build/test record in [`evidence/phase-04/phase-04-evidence.md`](evidence/phase-04/phase-04-evidence.md).
- Routing trace tooling: [`evals/routing/README.md`](evals/routing/README.md).
- Packaging and install/rollback acceptance: [`evals/regression/README.md`](evals/regression/README.md) and current records in [`evidence/results/README.md`](evidence/results/README.md).

## Evergreen vs stateful

`docs/`, this README, and the package documentation describe current intent and contracts. `evidence/` and `plans/` are dated snapshots and work logs: they can contain superseded numbers, targets, or findings and are not the source of current rules. When they disagree, trust the living owner named in [`docs/README.md`](docs/README.md) and report the stale record rather than copying its values forward.

## License and attribution

The shipped skill package is MIT-licensed — see [`md3-design/LICENSE`](md3-design/LICENSE). Third-party attribution and source notes are in [`md3-design/NOTICE.md`](md3-design/NOTICE.md); the optional Essentials helpers carry their own attribution in [`md3-design/assets/essentials/NOTICE.md`](md3-design/assets/essentials/NOTICE.md).
