# Fixed Evaluation Briefs (Phases 2–5)

These five briefs are **frozen** on 2026-12-15. Do not change mock data, target configs, or scoring weights without a new dated revision in `evidence/`.

| Brief | File | Domain |
|---|---|---|
| B1 Music Player | `music-player.md` | Media / playback |
| B2 Clock & Timer | `clock-timer.md` | Time utilities |
| B3 File Manager | `file-manager.md` | Information-dense browsing |
| B4 Weather | `weather.md` | Data visualization / content |
| B5 Settings | `settings.md` | Forms, toggles, grouped preferences |

Machine-readable manifest: `evals/briefs/manifest.json`.

## 1. Target device / viewport configurations

Every app generated from a brief must be built and checked on all three configurations.

| Config ID | Window / device | Theme | Font scale | Notes |
|---|---|---|---|---|
| `compact-light` | Phone portrait, reference `412×892 dp` (emulator `wp_pixel_7_pro`: 411×891 dp, 1440×3120 px @ 560 dpi) | Light, dynamic color ON (API 31+); also verify static fallback with dynamic color OFF | 1.0 | Compact breakpoint (`<600dp` width) |
| `compact-dark-large-font` | Same compact phone | Dark, dynamic color ON; also verify pitch-black/AMOLED is NOT assumed | **2.0×** (200% text resize) | Check clipping, wrapping, scroll reachability; no fixed-height text containers |
| `wide-light` | Wide window `1280×800 dp` (tablet/desktop; `wp_pixel_tablet` landscape or resizable emulator) | Light, dynamic color ON | 1.0 | Expanded/large breakpoint; verify rail/two-pane/adaptive layout, not stretched phone UI |

Reduced-motion pass (all configs, at least `compact-light`): set system animator duration scale to `0` (Accessibility → Remove animations) and verify primary tasks remain usable and content does not disappear.

Emulator notes (see `evidence/baseline/environment-check.md`):
- Use `D:\Android\Sdk\platform-tools\adb.exe` (PATH adb belongs to a different SDK).
- `wp_pixel_7_pro` (API 35) boots headless in ~32s; `wp_pixel_tablet` is available for wide checks.

## 2. Model configurations

All models run in the **same** harness with the same tool permissions (read/write files, shell, Gradle, adb/UI tests). No extra design hints outside the skill package.

| Config ID | Model | Input | Role |
|---|---|---|---|
| `deepseek-mid-text` | `opencode-go/deepseek-v4.1-flash` | **Text-only** (no image input) | **Primary gate**: the new skill must work without vision or a frontier model. Model relies on small reference files, text UI tests, logs, and layout/dump checks. |
| `gpt-strong-text` | `openai-codex/gpt-5.6-sol` (if available; else strongest text-only reference) | Text-only | Secondary comparison; must also pass. |

Rules:
- The skill must not require the model to view screenshots. Visual evidence is captured by the harness for human/evaluator review; the model self-checks through build logs, instrumented/UI tests, accessibility dumps, and screenshot pixel/size assertions.
- Record model ID, tool set, context size used, and whether any reference file had to be read more than once.

## 3. Evaluation rubric (per screen/app, 100 points)

Aligned with `plans/261215-0306-md3-design/plan.md`:

| Criterion | Points |
|---|---|
| M3 conformance (tokens, roles, shapes, states) | 15 |
| Component selection appropriate to task | 15 |
| Information hierarchy & clarity | 15 |
| Product identity / task-specific composition | 15 |
| Typography & color (contrast, scale, roles) | 10 |
| Shape & layout (spacing, alignment, adaptive structure) | 10 |
| Motion (M3 Expressive physics, purposeful, interruptible) | 10 |
| Accessibility (targets, semantics, text resize, reduced motion) | 5 |
| Adaptive layout (compact vs wide, pane/navigation changes) | 5 |
| **Total** | **100** |

Scoring rules (from plan):
- **0** if evidence is missing or wrong.
- **Half** of max if partially met.
- **Full** if evidenced as fully met.
- Pass threshold: **≥ 85/100**.

**Blocking failures** (fail regardless of score):
1. Build fails.
2. A primary action defined in the brief is missing or broken.
3. Content is clipped/obscured (including by toolbar/FAB/insets, or at 200% font scale).
4. Serious accessibility failure (unlabeled controls, <48dp targets, unreadable contrast, removed animation breaks functionality).
5. All five briefs output the same generic template/layout fingerprint.

## 4. Required evidence per run (feeds Phase 5)

1. Build log and APK built from a **clean session** (no stale caches), with dependency versions listed.
2. Screenshots for all three target configs + reduced-motion pass (captured by harness; filenames tied to brief/config/action).
3. Text-based checks written/executed by the model: UI/instrumented tests or accessibility hierarchy dumps proving primary actions, text resize (no clipping), and reduced-motion usability.
4. Two branches of the primary Save action where the brief defines it (Settings): Expressive `SplitButton` on Material3 1.5.0-supported config and fallback button + menu on older/unsupported config.
5. Static/dynamic color check: dynamic color ON (API 31+ emulator) and OFF fallback scheme.
6. Short decision note: which components/tokens were chosen and why, plus any remaining differences or unverified items.
