# Installed-catalog routing trace (md3-design)

Date: 2026-12-15. Purpose: record positives, near-miss negatives and no-skill prompts (English + Vietnamese) routed over the **installed** skill catalog, as recommended in `evidence/results/comparison-with-ak-skill-creator.md`.

## Method (blinded)

1. `catalog-snapshot.json` captures frontmatter metadata (name, description, when_to_use, keywords) from the local runtime skill folder (`~/.claude/skills`, 111 skills). `build_prompt.py` reads that recorded snapshot (it only regenerates it with explicit `--refresh-snapshot <dir>`) and builds a prompt whose **request section contains only opaque case ids (`r01`–`r18`) and prompt text** (the prompt also includes the catalog metadata and routing instructions). Expected labels and class names stay in `cases.json` and never enter the request.
   - Provenance: `source-derived-composition`, `complete: true` for the skill-folder listing.
   - Native `ak skills route` (AgentKit CLI 3.2.0-beta.7) was also probed: it routed kit-managed `ak-*` skills but returned `route.not_found` for native skills installed in `~/.claude/skills` (including `md3-design`). Recorded as a CLI limitation, not used for the trace.
2. `cases.json`: 18 natural prompts — 10 md3-design positives (5 English / 5 Vietnamese across new screen, redesign, audit, small fix, explicit Essentials; classes positive/indirect), 5 near-miss negatives (Flutter, web HTML/CSS, SwiftUI/iOS, Android XML Views, Compose performance profiling), 3 no-skill prompts.
3. Diagnostic model call over catalog metadata + blinded cases (not runtime activation): `omp -p --no-session --no-tools --model opencode-go/deepseek-v4.1-flash`. Raw prompt/response are saved under `runs/2026-12-15-omp-deepseek/`.
4. `grade_trace.py` grades separately against `cases.json`, rejects incomplete or invalid responses (missing case id, null/empty `selected`, or a skill not in the catalog/NONE, exit 2), records hashes and writes `summary.json`. The metric is md3-design activation precision/recall: positives must select `md3-design`; near-miss/no-skill prompts must not.

## Reproduce

```bash
python evals/routing/build_prompt.py \
  --catalog evals/routing/catalog-snapshot.json \
  --cases evals/routing/cases.json \
  --out-prompt evals/routing/runs/2026-12-15-omp-deepseek/prompt.txt

omp -p --no-session --no-tools --model opencode-go/deepseek-v4.1-flash \
  < evals/routing/runs/2026-12-15-omp-deepseek/prompt.txt \
  > evals/routing/runs/2026-12-15-omp-deepseek/response.txt

python evals/routing/grade_trace.py \
  --catalog evals/routing/catalog-snapshot.json --cases evals/routing/cases.json \
  --prompt evals/routing/runs/2026-12-15-omp-deepseek/prompt.txt \
  --response evals/routing/runs/2026-12-15-omp-deepseek/response.txt \
  --decisions evals/routing/runs/2026-12-15-omp-deepseek/decisions.json \
  --out evals/routing/runs/2026-12-15-omp-deepseek/summary.json \
  --runner "omp -p --no-session --no-tools" --model opencode-go/deepseek-v4.1-flash
```

## Result (blinded)

| Class | Cases | md3-design decision correct |
|---|---|---|
| Positive (`expect: md3-design`) | 10 | 10/10 selected `md3-design` |
| Near-miss (`expect: not-md3-design`) | 5 | 5/5 not `md3-design` (all `NONE`) |
| No-skill (`expect: not-md3-design`) | 3 | 3/3 not `md3-design` (`NONE`, `ak-fix`, `ak-copywriting`) |
| **Total** | **18** | **18/18 (accuracy 1.0; TP 10, FP 0, FN 0, TN 8)** |

This is a blinded diagnostic metadata-routing trace, not proof of runtime activation; an unforced runtime session evaluation remains optional follow-up work. Reproducing the recorded run uses the recorded `catalog-snapshot.json` as-is; regenerating the snapshot on another machine requires `--refresh-snapshot ~/.claude/skills` and may legitimately differ if installed skills differ.
