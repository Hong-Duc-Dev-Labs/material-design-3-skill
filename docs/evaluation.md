# Evaluation and acceptance

This page explains the acceptance contract and why its evidence classes are separated. The canonical rules — briefs, target/model configurations, rubric weights, pass threshold, blockers, required artifacts, commands — live in the owners linked below; this page does not restate them.

## What is being evaluated

Acceptance scores the **output app** produced with the skill, not the skill text itself. The scoring rubric, blockers, evidence-chain rules, and compliance audit reporting format are owned by [`md3-design/references/evaluation/rubric.md`](../md3-design/references/evaluation/rubric.md) and [`audit-report.md`](../md3-design/references/evaluation/audit-report.md).

## Frozen briefs and harness

- **Frozen briefs and manifest:** task briefs, target viewport/theme/font/reduced-motion configurations, model configurations and tool permissions, rubric weights, and blocker IDs are owned by [`evals/briefs/README.md`](../evals/briefs/README.md) and [`evals/briefs/manifest.json`](../evals/briefs/manifest.json). Briefs are frozen; changes require a dated revision in `evidence/`.
- **Primary gate model:** the gate is a text-only, mid-tier model in the same harness with the same tool permissions as the comparison model; acceptance must not depend on vision or extra design hints. Model roles and self-check rules are owned by the briefs README.
- **Selection walkthroughs:** expected task routing, capability tier, component IDs, fallback branch, layout options, expressive level, motion, and verification fields are demonstrated in [`evals/selection/README.md`](../evals/selection/README.md), along with the anti-template proof across briefs.

## Evidence classes

Required evidence per run is owned by the briefs README and the rubric. The classes and their distinct roles:

1. **Clean-session build artifacts** — source tree, dependency versions, build log, and APK produced by a fresh session using only the skill router and its routed references/scripts plus the frozen brief. This is the only acceptance source for skill output.
2. **Visual captures** — screenshots across target configurations and the reduced-motion pass, captured by harness tooling for human/evaluator review; metadata ties each capture to source and APK hashes.
3. **Model-written text checks** — UI/instrumented tests or accessibility dumps produced/executed by the model to prove primary actions, text resize, and reduced-motion usability. These are what the skill requires the model to rely on instead of vision.
4. **Version-branch evidence** — where a brief defines a dual-branch action, both the Expressive-supported and baseline branches must be evidenced separately; collapsing them is rejected.
5. **Color/theme evidence** — dynamic color and its static fallback, per the briefs README.
6. **Decision notes and score sheets** — chosen components/tokens with rationale, remaining differences or unverified items, per-criterion points, blockers, and cited evidence links.

## Evidence chain and provenance

The chain runs from frozen brief to clean-session source hash, build log, APK hash, captures/recordings with device metadata, and score sheet. The harness in [`evals/regression/`](../evals/regression/README.md) owns capture and chain verification; [`rubric.md`](../md3-design/references/evaluation/rubric.md) owns the rules. A broken link (source hash mismatch, APK mismatch, missing artifact) fails the evidence check and is not scored around.

Provenance records identify the skill tree used for a run (`evidence/results/skill-provenance.json`) and the packaged skill archive plus simulated install/reinstall/rollback results under `evidence/results/`.

## Reference and preview artifacts

- **Reference app (`evals/compose/`):** author-built; proves compile and instrumented behavior of examples, branching, and shared screens. It is scored separately and its results never count as clean-session acceptance evidence.
- **Preview app (`evals/preview/now-playing/`):** built by running the skill's workflow for README illustration; also not clean-session evidence.
- **Selection walkthroughs (`evals/selection/`):** authored decision records demonstrating required fields and anti-template distinctness; not substitute run output.

Owners: [`rubric.md`](../md3-design/references/evaluation/rubric.md), [`evals/preview/now-playing/DESIGN.md`](../evals/preview/now-playing/DESIGN.md), [`evidence/results/phase4-sample-app.md`](../evidence/results/phase4-sample-app.md), [`evidence/preview/README.md`](../evidence/preview/README.md).

## Iteration, rerun, and archive

Maintainer rerun triggers, archive rules, and provenance upkeep live in [`development.md`](development.md#rerun-and-archive-policy). The iteration log and per-brief run history are stateful records owned by [`evidence/results/README.md`](../evidence/results/README.md).

## Routing trace

The blinded installed-catalog routing trace in [`evals/routing/`](../evals/routing/README.md) tests activation routing over recorded catalog metadata with opaque case ids and separate labels. It is diagnostic only: it does not prove runtime activation in a live assistant session, and its method records its own limitations.

## Limits and not-claimed scope

Current limits, unverified items, and what the results do not claim are maintained with the results in [`evidence/results/README.md`](../evidence/results/README.md) (*Limits / not claimed*) and in the reference-app evidence ([`evidence/phase-04/phase-04-evidence.md`](../evidence/phase-04/phase-04-evidence.md)). Those records are dated snapshots of observed results; durable rules live in the living owners linked above.
