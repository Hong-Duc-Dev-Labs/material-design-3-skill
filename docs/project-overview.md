# Project overview

## Intent

`md3-design` is an agent skill for designing, redesigning, auditing, and fixing Material 3 / M3 Expressive UI in Android Jetpack Compose apps. It routes a request to the smallest reference set for the task, checks the target project's Material3 capability tier before giving version-dependent advice, selects components from a machine-readable catalog, and requires evidence checkable from text — build logs, UI/instrumented tests, accessibility dumps, measurements — not screenshots alone.

The approach combines the M3 standard, task-based component selection, and verifiable Compose examples (called Option C in the local planning archive). It must stay usable by mid-tier or text-only models: load references on demand, never dump the catalog, and keep checks text-verifiable. Current behavior is owned by [`md3-design/SKILL.md`](../md3-design/SKILL.md) and the package docs.

## Users and consumers

- **Skill users (agents):** design and coding agents in assistant skill directories, including text-only models without vision. Prompts may be English or Vietnamese; language matching is part of the routing rules owned by `SKILL.md`.
- **Target projects:** Android apps using Jetpack Compose Material3. Not Flutter, web, iOS, Material Views/XML UI, or Compose Material 2 — see `md3-design/SKILL.md` and [`api-compatibility.md`](../md3-design/references/platforms/api-compatibility.md).
- **Workspace maintainers:** humans and AI collaborators who change the package, keep evaluation fixtures and evidence honest, and update these docs.

## Scope and non-goals

Scope is the shipped skill package and the evaluation/evidence loop that validates it. Non-goals, as evidenced by package rules and the historical plan: multi-platform SDKs, a finished consumer app, CI or auto-update services, UI outside Android Compose (including watch/XR layouts the skill is not written for — see `api-compatibility.md`), and forcing a house UI kit onto target apps.

## Constraints

- **Version safety.** Detect the capability tier first; never assume Expressive APIs exist on `baseline_only` or `unknown` projects; never auto-upgrade dependencies. Stable vs prerelease API differences are settled in [`api-compatibility.md`](../md3-design/references/platforms/api-compatibility.md).
- **Text-first acceptance.** The skill must not require a model to view screenshots. Visual captures exist for human/evaluator review; models self-check through logs, tests, accessibility dumps, and measurements (see [`evals/briefs/README.md`](../evals/briefs/README.md)).
- **No forced kit, small fixes stay small.** Essentials patterns are opt-in and never a default shell; one-control requests touch only that control (see `SKILL.md` core rules and [`assets/essentials/README.md`](../md3-design/assets/essentials/README.md)).
- **Coupling cost.** Component mappings and examples must be kept in sync, and version changes require re-verifying both branches of dual-branch components (see [`api-compatibility.md`](../md3-design/references/platforms/api-compatibility.md) and [`architecture.md`](architecture.md)).
- **Package self-containment.** The shipped package resolves its routed references, scripts, and assets from the package directory and does not require `evals/`, `evidence/`, or `plans/` at runtime; workspace-only provenance notes may appear in package docs or catalog citations (see [`md3-design/README.md`](../md3-design/README.md) and [`architecture.md`](architecture.md)).

## Terminology

| Term | Meaning in this workspace | Owner |
|---|---|---|
| Capability tier | The target project's Material3 support class (`expressive_supported`, `baseline_only`, `unknown`) used to gate version-dependent guidance. | `api-compatibility.md`; `scripts/inspect_project.py` |
| Fallback mapping | The baseline component set a catalog entry offers when a version-dependent component is unavailable. | `references/components/catalog.json`; `api-compatibility.md` |
| Dual branch | Separate Expressive and baseline implementations of the same action/state; they must not be collapsed into one fallback. | `api-compatibility.md`; `SKILL.md` |
| Frozen brief | Fixed evaluation brief plus target/model configs and scoring manifest; changes require a dated revision in `evidence/`. | `evals/briefs/README.md`, `evals/briefs/manifest.json` |
| Clean session | A fresh agent session that reads only the skill router, its routed references/scripts, and the frozen brief to build a project from scratch. | `evals/briefs/README.md`; `evidence/results/README.md` |
| Reference app | The author-built app under `evals/compose/` used to prove compile/instrumented behavior; never accepted as clean-session evidence. | `evals/compose/`; `rubric.md` |
| Preview | A README illustration built by running the skill's workflow; not part of the clean-session evidence chain. | `evals/preview/now-playing/DESIGN.md`; `evidence/preview/README.md` |
| Evidence chain | Frozen brief → source hash → build log → APK hash → capture/recording metadata → score sheet. | `md3-design/references/evaluation/rubric.md`; `evals/regression/README.md` |
| Rubric / score sheet | Acceptance rubric, pass threshold, blockers, and per-brief scoring owned by the rubric and brief manifest. | `references/evaluation/rubric.md`; `evals/briefs/README.md` |
| Routing trace | Blinded diagnostic that routes prompts over recorded installed-catalog metadata; not proof of runtime activation. | `evals/routing/README.md` |
| Optional Essentials helpers | Opt-in grouped-settings, adaptive list-detail, and floating-toolbar helpers; no default shell/theme/font. | `assets/essentials/README.md`; `scripts/install_essentials.py` |
| Skill provenance | Recorded snapshot of the skill tree used for an acceptance run. | `evidence/results/skill-provenance.json` |

## Decisions and rejected alternatives

- **Task-routed skill, not a monolithic reference.** The router loads only the references for the request type, and scripts replace dumping the full catalog with filtered lookups. Rationale: keep context small for text-only/mid-tier models. Owners: `SKILL.md`, `scripts/lookup_component.py`.
- **No forced kit; full Essentials kit retired.** The old approach copied an app shell, sample screen, theme, fonts, and components into target apps. It was replaced by optional opt-in helper groups with MIT attribution and safe install semantics. Owners and migration notes: [`assets/essentials/README.md`](../md3-design/assets/essentials/README.md).
- **Stable APIs over alpha convenience.** The skill targets stable Material3 APIs and warns against alpha-only symbols; prerelease-only wrappers are rejected and reported by the audit script. Owner: `api-compatibility.md`.
- **Dual branches kept separate.** Emitting a single fallback everywhere is explicitly rejected because the Expressive branch must still be designed and verified on supported targets. Owner: `api-compatibility.md`.
- **Text-first, mid-tier model gate.** Acceptance requires the skill to work without vision or a frontier model, so screenshot-only self-checks are not accepted. Owner: `evals/briefs/README.md`.
- **Reference and preview evidence kept separate.** The author-built reference app is scored separately and the preview app is an illustration; neither substitutes for clean-session output. Owner: `md3-design/references/evaluation/rubric.md`.
- **Routing trace treated as a diagnostic.** The blinded metadata trace records limitations (including a CLI routing limitation) and does not claim runtime activation proof. Owner: `evals/routing/README.md`.

## Success bar

Rubric criteria, weights, pass threshold, blockers, target/model configurations, and required evidence are owned by [`md3-design/references/evaluation/rubric.md`](../md3-design/references/evaluation/rubric.md), [`evals/briefs/README.md`](../evals/briefs/README.md), and [`evals/briefs/manifest.json`](../evals/briefs/manifest.json). Anti-template expectations are walked through in [`evals/selection/README.md`](../evals/selection/README.md). Current acceptance results are stateful records in [`evidence/results/README.md`](../evidence/results/README.md).
