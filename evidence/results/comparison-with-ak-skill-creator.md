# Comparison: `md3-design` vs `ak-skill-creator` (after Phase 5 + ak-xia review)

Date: 2026-12-15. Method: both skills inspected against `ak-skill-creator`'s own canonical contract — `references/production-skill-standard.md`, `references/validation-checklist.md`, `scripts/quick_validate.py`, `scripts/lint_cruft.py --routing` — plus structure metrics and evidence artifacts in this workspace.

## Snapshot metrics

| Metric | `md3-design` | `ak-skill-creator` |
|---|---|---|
| Path | `D:/Material Design 3 Skill/md3-design` | `C:/Users/hongducdev/.omp/agent/skills/ak-skill-creator` |
| Version / date | `metadata.version 1.0.0` (2026-12-15 snapshot) | `5.10.0` |
| SKILL.md | 128 lines / 13.0 KB | 148 lines / 10.3 KB |
| Reference markdown | 34 files / 2,077 lines | 36 files / 4,024 lines |
| Scripts / test files | 6 / 6 (59 unittest cases) | 20 / 10 |
| Total files (no caches) | 65 | 86 |
| Package size | ~0.7 MB (incl. assets) | ~0.6 MB |
| Largest reference | 142 lines (`api-compatibility.md`) | 262 lines (`cross-marketplace-distribution.md`) |
| quick_validate | `Skill is valid!` | `Skill is valid!` |
| lint_cruft `--routing` | 0 high, 0 medium, 0 low | 0 high, 0 medium, 0 low |
| Frontmatter | name, description, when_to_use, category, keywords, argument-hint, compatibility, metadata.version | name, description, when_to_use, category, keywords, license, argument-hint, metadata (author/version) |

## Head-to-head against the production standard

| Standard area | md3-design | ak-skill-creator | Verdict / remaining gap |
|---|---|---|---|
| Placement / routing boundary | Narrow, concrete activation boundary: Android Jetpack Compose M3 design/redesign/audit/fix; explicit not-for (Flutter, web, iOS, Views/XML); Vietnamese + English prompt routing | Meta skill for creating/auditing/packaging skills; broader multi-workflow router | **md3-design strong** for its task; only `md3-design` lacks live catalog routing traces (only forced walkthroughs in `evals/selection/`) |
| Minimal contract (outcome, constraints, resources, evidence) | Outcome + done checklist + per-step routing + scripts + compile/emulator evidence chain | Same contract as authoring rules, with workflow table and per-workflow references | Both satisfy; `md3-design` encodes more domain evidence (artifact traps, focus, dock overlap, a11y-tree labels) |
| Domain-specific constraints vs generic advice | High: verified `SplitButtonLayout` vs alpha `SplitButton`, SplitButton defaults, focusable+semantics issue, 200% dock padding, accessibility-tree label rule, dynamic content color fallback, 48dp/contrast checks | Generic meta guidance plus scar-tissue lints/heuristics | **md3-design more concrete** for its domain; `ak-skill-creator` better at generic authoring diagnostics |
| Progressive disclosure | SKILL.md 128 lines; 34 references loaded conditionally; lookup/audit scripts avoid dumping catalog; all references ≤300 lines | SKILL.md 148 lines; 36 references; multiple scripts; all references ≤300 lines | Both pass; `md3-design` has fewer total reference lines (2,077 vs 4,024) |
| Scripts & tests | 6 stdlib-only Python scripts, 54 tests; Python 3.9+; `compatibility` frontmatter added | 20 scripts, 10 test files; PyYAML required for routing lint | Both pass tests; `ak-skill-creator` has broader tooling; `md3-design` has zero third-party runtime deps |
| Evidence / consumer evaluation | Independent clean-session runs on 5 frozen briefs with mid-tier text-only model; source/APK hashes; 15 screenshots; 5 interaction recordings; reduced-motion passes; TalkBack bound/focus screenshot; rubric scores (98/95/96/98/97); 10 pair comparisons; reruns for 2 blockers; Phase 4 reference app scored separately; packaging + install/rollback simulation | Provides evaluation contracts (`evaluation-tools.md`, `semantic-routing-evaluation.md`, `creator-consumer-evaluation.md`, `session-usage-analysis.md`) and ships eval assets; standard asks for creator→consumer evaluation and catalog routing traces | **md3-design strong on concrete consumer artifacts**, weaker on: live catalog routing positives/negatives, no-skill comparison per final brief (Phase 1 static baseline exists), semantic-routing eval/session usage analysis |
| Self-audit cleanliness | 13 LOW heuristic findings: step-choreography (5-step headings without "order matters") and migration phrasing ("no longer"/"previously" in historical migration tables) | Clean (0 findings) | Minor: could add a one-line order statement to Step workflow or scoped `cruft-lint-allow` for migration tables; not a defect |
| Distribution / attribution | README + install (copy/symlink) + NOTICE for third-party ideas; package validated + install/rollback test; no own-skill LICENSE line (NOTICE only) | LICENSE/NOTICE/LICENSE-MIT + distribution guides + packager; no repo README needed as installed kit | **Gap**: assign/record a skill license if redistributing; packaging itself is covered |
| Versioning / maintenance | `metadata.version 1.0.0`; catalog policy + `update_references.py` + `validate_catalog.py`; AAR/blog-dated facts | semantic version + release notes/references + session-usage analysis | Both maintainable; `md3-design` could add a short release-notes/changelog section if published |

## What `ak-skill-creator` does better (lessons)

1. **Routing evaluation is first-class**: semantic-routing eval assets, catalog snapshots, replay files, and metrics (positives + adjacent negatives). `md3-design` only has forced walkthrough records.
2. **Self-lint is zero-finding**; rule exemptions are documented in-file rather than left as low noise.
3. **Evaluation methodology references** (creator→consumer, session-usage analysis, evaluation tools) are reusable beyond one skill; `md3-design` has rubric/evidence but no session-usage analyzer.
4. **Licensing/distribution kit** (LICENSE/NOTICE/marketplace contract) is more complete.

## What `md3-design` does better

1. **Verified domain facts**: stable 1.5.0 AAR/source checks caught the alpha-only `SplitButton` trap, `HorizontalFloatingToolbar` naming, experimental `MaterialShapes`/`LoadingIndicator`, `AppBarWithSearch` opt-in; compile + emulator evidence is linked to hashes.
2. **Task-routed minimal context**: component lookup by task/tier/intent from a validated 39-component catalog, instead of a monolithic reference.
3. **Deterministic scripts + tests**: `inspect_project.py` tier detection, `lookup_component.py`, `audit_components.py` (including alpha-only API rule), `validate_catalog.py`, `update_references.py`, `install_essentials.py` with symlink/junction/hardlink/atomic-write protections.
4. **Real consumer evidence**: independent clean-session implementations with blocker-driven skill fixes (dock overlap, unlabeled FAB), captured screenshots/recordings/XML assertions tied to APK/source hashes, packaging + simulated install/rollback proof.
5. **Concrete Compose scar tissue**: source-set branch split, focus-requester + `.focusable()` finding, accessibility-tree label verification, 100% bottom-dock reservation, content-derived color fallback workflow.

## Follow-up pass (completed later 2026-12-15)

- Added blinded installed-catalog routing trace: `evals/routing/` (18 prompts, opaque ids, separate labels, 18/18 md3-design activation accuracy; diagnostic not runtime activation).
- Added package `LICENSE` (MIT) and `license: MIT` frontmatter; kept third-party notices in `NOTICE.md`.
- Fixed all 13 LOW lint findings: `lint_cruft.py --routing` now reports 0 high / 0 medium / 0 low.
- Independent Codex review (`gpt-6.3-astra`, low effort; `plans/reports/2026-12-15-codex-gpt-6.3-astra-low-review.md`) found no blockers and 6 issues; all fixed: `.gitattributes` LF protection for hashed Essentials templates, prerelease 1.5.0 now classifies as `unknown` with tests, blinded routing prompt, hard-link protection + atomic report writes in `update_references.py` with tests, measured WCAG ratios recorded for preview palettes/artwork, and stale reproduction docs corrected.
- Added `md3-design/assets/preview/` README images generated by the skill's own workflow (`evals/preview/now-playing`, `evidence/preview/`).
- Tests increased to 59 unittest cases; catalog validates 37 markdown files / 121 links.

Remaining optional: run a no-skill baseline visual comparison for the five briefs (Phase 1 static baseline exists, but no generated screens to compare visually).

**Bottom line:** `md3-design` is stronger as a domain skill with verified artifacts and executable checks; `ak-skill-creator` is stronger as a meta-authoring/evaluation framework with deeper routing evaluation and cleaner lint. The domain-specific value in `md3-design` is the verified API traps and the repeatable evidence/verification loop, not a larger prompt.
