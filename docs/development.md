# Development

How maintainers change the package or its evaluation loop without letting docs, examples, and evidence drift apart.

## Change map

| Changing | Edit owners | Then check |
|---|---|---|
| Skill routing, core rules, done checklist | [`md3-design/SKILL.md`](../md3-design/SKILL.md) and the references it links | Package checks in [`md3-design/README.md`](../md3-design/README.md) (*Verify this skill*) |
| Component data or selection rows | [`references/components/catalog.json`](../md3-design/references/components/catalog.json), [`selection-guide.md`](../md3-design/references/components/selection-guide.md); use [`update_references.py`](../md3-design/scripts/update_references.py) where references derive from the catalog | `validate_catalog.py` and script tests (see package README) |
| Material3 version/API facts | [`references/platforms/api-compatibility.md`](../md3-design/references/platforms/api-compatibility.md) from verified release artifacts, not memory | Reference-app builds on both flavors; current evidence record is [`evidence/phase-04/phase-04-evidence.md`](../evidence/phase-04/phase-04-evidence.md) |
| Compose examples | [`assets/component-examples/`](../md3-design/assets/component-examples/README.md); keep them compile-verified on the supported flavors | Reference-app compile check and connected tests |
| Optional Essentials helpers or installer | [`assets/essentials/`](../md3-design/assets/essentials/README.md), its `manifest.json`, [`install_essentials.py`](../md3-design/scripts/install_essentials.py); keep `.gitattributes` LF rules aligned with hashed files | Installer tests and package checks |
| Scripts | [`md3-design/scripts/`](../md3-design/scripts/) with tests in [`scripts/tests/`](../md3-design/scripts/tests/) | Python 3.9+ standard-library constraint and script tests |
| Briefs, configs, scoring rules | [`evals/briefs/`](../evals/briefs/README.md); briefs are frozen and need a dated revision in `evidence/` if changed | Selection walkthroughs and rubric stay consistent |
| Acceptance harness | [`evals/regression/`](../evals/regression/README.md) and its scripts | Rerun the affected harness step; update records |
| Routing trace method/cases | [`evals/routing/`](../evals/routing/README.md) and its scripts | Rerun the trace and keep raw runs |
| Results, iteration log, limits | [`evidence/results/README.md`](../evidence/results/README.md) and its artifacts | Keep records dated and scoped; never promote them into living docs |
| Workspace docs | [`docs/README.md`](README.md), this route, root README | Verify links and authority ownership |

## Validation entry points

Commands are owned by these files; do not copy them into other docs.

- **Skill package** — catalog validation, script tests, and smoke runs: [`md3-design/README.md`](../md3-design/README.md) (*Verify this skill*).
- **Reference app (Compose integration)** — build flavors, unit tests, and connected instrumented tests; current logs and environment notes: [`evidence/phase-04/phase-04-evidence.md`](../evidence/phase-04/phase-04-evidence.md).
- **Clean-session acceptance harness** — clean-session builds, captures, interaction recordings, evidence-chain verification, packaging and install/rollback acceptance: [`evals/regression/README.md`](../evals/regression/README.md). Current records: [`evidence/results/README.md`](../evidence/results/README.md).
- **Routing trace** — prompt building, diagnostic run, and grading: [`evals/routing/README.md`](../evals/routing/README.md).
- **Preview** — build, contrast check, and capture provenance: [`evals/preview/now-playing/DESIGN.md`](../evals/preview/now-playing/DESIGN.md) and [`evidence/preview/README.md`](../evidence/preview/README.md).

## Rerun and archive policy

- **Reference app:** rerun when Material3 versions, catalog/example templates, or shared reference screens change; it verifies compile and instrumented behavior, not skill output.
- **Clean-session briefs:** rerun affected briefs in a fresh clean session after a skill fix that resolves a blocker or changes a contract the brief exercises. Archive superseded runs under `evidence/results/attempts/` rather than overwriting them, and record the iteration in [`evidence/results/README.md`](../evidence/results/README.md). Keep the skill provenance snapshot aligned with the skill tree used for the run.
- **Evidence handling:** captures and score sheets must trace to the APK built by the clean session; do not reuse reference-app artifacts as clean-session evidence. Missing or mismatched hashes fail the chain check.
- **Instrumented-test environment:** the reference app's connected suite assumes a single compact phone emulator attached; an additional tablet emulator breaks compact-specific assertions (recorded in the Phase 4 evidence). Keep emulator runs sequential unless proven safe.
- **Packaging:** after package edits, re-package and rerun install/rollback acceptance using the flow in [`evals/regression/README.md`](../evals/regression/README.md); current artifacts and results live under `evidence/results/`.

## Test principles

- Test application-owned behavior and invariants: tier detection, catalog validity, audit rules, reference updates, and installer safety are covered in [`scripts/tests/`](../md3-design/scripts/tests/); device and harness behavior is exercised by running the owning scripts.
- Prefer the lowest reliable layer: static/catalog checks and unit tests before device tests; expensive emulator checks are reserved for the properties they uniquely prove (semantics, focus, layout at font scale, wide layout, reduced motion).
- Do not weaken assertions to get green; update tests together with intentional behavior changes. Platform-skipped symlink creation on Windows without Developer Mode is expected, but junction/hard-link coverage still runs.

## Docs maintenance

- Living docs stay in English and cover WHY/WHERE only: no dates, hashes, counts, inventories, command lists, or run results. Point to executable owners.
- Record new living authorities in [`docs/README.md`](README.md); leave dated snapshots in `evidence/` and `plans/`.
- Remove stale guidance rather than keeping compatibility prose.
- Do not add ADRs, changelog collections, generators, bots, or docs-only CI gates unless the repository contract explicitly requires them.
