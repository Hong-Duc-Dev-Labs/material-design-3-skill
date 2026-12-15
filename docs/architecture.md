# Architecture

## Boundaries and dependency direction

```text
md3-design/  (shipped skill package)
    ▲ consumed by
evals/       (briefs, walkthroughs, harness, reference/preview apps, routing trace)
    ▲ produces
evidence/    (dated run outputs, captures, score sheets, packaging records)

plans/       (local historical plans, journals, reviews — not imported by anything)
```

- **`md3-design/`** is the only shipped surface. Routed references, scripts, and assets resolve from the package directory; scripts read only their inputs, the target project/module, or package-owned files. `validate_catalog.py` optionally cross-checks a workspace snapshot when present and falls back to catalog metadata when the package is standalone. Provenance notes in package docs and catalog metadata may cite workspace-only paths for audit trail. See [`md3-design/README.md`](../md3-design/README.md) for install and layout.
- **`evals/`** consumes the package: frozen briefs and selection walkthroughs constrain its behavior, harness scripts drive clean-session outputs through capture and verification, the reference app exercises compile/test behavior of examples and assets, the preview app runs its workflow, and the routing trace inspects recorded catalog metadata.
- **`evidence/`** records what runs produced. The shipped package has no runtime dependency on it; records age and are explicitly historical.
- **`plans/`** holds local planning history (ignored by git). It provides intent context only.

Ownership split: the package owns WHAT and HOW (router rules, catalog, scripts, examples, API facts); workspace docs own WHY and WHERE; harness and records own observed evidence.

## Variation seams and invariants

### Capability tiers

The skill must serve projects on different Material3 versions. The seam sits at target inspection ([`scripts/inspect_project.py`](../md3-design/scripts/inspect_project.py)) and per-entry catalog fallbacks, with the rules owned by [`api-compatibility.md`](../md3-design/references/platforms/api-compatibility.md).

Invariants code alone cannot express:

- Expressive symbols are assumed only on the Expressive-capable tier; baseline and unknown tiers use baseline components and fallback mappings.
- Prerelease versions classify as unknown because their API surface can differ from stable.
- A dual-branch action resolves to exactly one branch per tier; collapsing both branches into the fallback is rejected.
- Dependencies are never auto-upgraded; conflicting declarations are reported and resolved on a trusted project.
- Components validated across all tiers (such as the switch) stay valid and must not be flagged as deprecated.

Rejected alternatives: assume the newest Material3 API everywhere, or always emit baseline fallbacks. Accepted trade-off: more catalog and example maintenance, re-verified on both branches when versions change.

### Acceptance evidence vs author-built artifacts

The seam separates clean-session outputs from author-built artifacts:

- `evals/compose/` is the author-built reference app for compile and instrumented verification of examples, branching, and shared behavior.
- `evals/preview/now-playing/` is a README illustration built by running the workflow.
- `evals/clean-session/` holds outputs built by fresh agents from frozen briefs; only these feed the acceptance evidence chain.

Invariant: the reference app and preview are never counted as clean-session evidence; the reference app is scored separately. Owners: [`rubric.md`](../md3-design/references/evaluation/rubric.md), [`evals/preview/now-playing/DESIGN.md`](../evals/preview/now-playing/DESIGN.md), [`evidence/results/README.md`](../evidence/results/README.md).

Why the seam sits here: the author knows the intended solution and can compile against both tiers, so author-built code proves API compatibility but cannot test whether the skill alone yields a task-appropriate app.

### Optional Essentials layer

The Essentials layer is an opt-in seam under [`assets/essentials/`](../md3-design/assets/essentials/README.md), separate from the default Material 3 guidance. Invariants:

- Helpers are installed only when the user explicitly asks for Essentials or selects a matching utility pattern; the default skill never forces a shell, theme, font, or haptics.
- The installer validates the manifest (sources, hashes, safe target paths) before writing, skips existing user files unless forced, swaps atomically under `--force`, and rejects links/non-regular destinations.
- Copied files keep their MIT attribution header, and the package notice must stay with them.

Rejected alternative: installing a full app shell/theme kit (retired with migration notes in the Essentials README). The installer owns this behavior; [`scripts/install_essentials.py`](../md3-design/scripts/install_essentials.py) and its tests are the executable owners.

### Executable owners and generated consistency

The component catalog is machine-readable data; lookup, audit, validation, and reference-update scripts own the consistency between catalog entries, reference markdown, and links. The scripts under [`md3-design/scripts/`](../md3-design/scripts/) and their tests own these invariants; docs point to them instead of restating rules or inventories.

### Evidence chain

The acceptance chain, provenance rules, and failure behavior are owned by [`evaluation.md`](evaluation.md), [`rubric.md`](../md3-design/references/evaluation/rubric.md), and the harness in [`evals/regression/`](../evals/regression/README.md).
