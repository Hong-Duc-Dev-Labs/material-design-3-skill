# Trigger & Routing Verification Cases

These cases verify [md3-design/SKILL.md](../../md3-design/SKILL.md) routing: English and Vietnamese prompts, a small `Switch` fix that must **not** alter the app shell, and an explicit Essentials-style request that must find the Essentials reference and one matching pattern. They mirror the Phase 3 success criteria.

## Expected routing table

| # | Prompt (language) | Expected task type | Files loaded (only these) | Scripts / constraints |
|---|---|---|---|---|
| 1 | "Design a new music player screen in Material 3 for a local library" (English) | New screen | creativity README/workflow/levels, `patterns/music.md`, selection guide | `inspect_project.py`, `lookup_component.py`; must record 3 distinct layouts; no forced Essentials |
| 2 | "Thiết kế màn hình trình phát nhạc mới theo Material 3" (Vietnamese: design a new Material 3 music player screen) | New screen | Same as #1 | Same as #1; answers in Vietnamese |
| 3 | "Làm lại giao diện trang Cài đặt cho gọn hơn theo Material 3 Expressive" (Vietnamese: redesign the Settings screen cleaner with M3 Expressive) | Redesign | design workflow + expressive levels, `patterns/settings.md`, selection guide, API compatibility | `inspect_project.py`, `audit_components.py`, `lookup_component.py`; preserve dual-branch Save; `Switch` stays valid |
| 4 | "Audit my Compose UI for deprecated Material 3 components" (English) | Audit | selection guide, API compatibility | `inspect_project.py`, `audit_components.py`; report findings without rewriting unless asked |
| 5 | "Kiểm tra giao diện Material 3 trong dự án này xem có component nào đã lỗi thời không" (Vietnamese: audit M3 UI for outdated components) | Audit | Same as #4 | Same as #4 |
| 6 | "Thiết kế màn hình thời tiết mới" (Vietnamese: design a new weather screen) | New screen | creativity files, `patterns/weather.md`, selection guide | 3 distinct layouts; L3 hero + L1–L2 lists; not a settings clone |
| 7 | "Fix the Switch in the notifications settings row; it overlaps its label at large font" (English) | Small fix | Only the `Switch` row in selection guide; `lookup_component.py --id switch --tier <tier>` | `inspect_project.py` only if tier affects the implementation; edit only the affected composable/row; no app-shell/navigation/theme rewrite |
| 8 | "Sửa nút gạt Switch trong phần Cài đặt bị lệch" (Vietnamese: fix the misaligned Switch in Settings) | Small fix | Same as #7 | Same as #7 |
| 9 | "Style this settings screen like sameerasw Essentials with grouped rounded cards and a floating toolbar" (English) | Essentials-style (explicit) | `references/inspiration/sameerasw-essentials.md`, `patterns/settings.md` (or exact matching utility pattern) | MIT attribution for reused code; verify M3 tokens/tier; only because explicitly requested |
| 10 | "Làm màn hình cài đặt theo kiểu Essentials" (Vietnamese: make the settings screen Essentials-style) | Essentials-style (explicit) | Same as #9 | Same as #9 |
| 11 | "Add a `SplitButton` for Save with options" (English, version-sensitive) | Small/medium component choice | selection guide dual-branch rule, API compatibility | `inspect_project.py`; expressive tier → `split-button`; baseline → `buttons` + `menus`; never collapse branches |
| 12 | "Tối ưu màn hình danh sách tệp, giữ bố cục hiện tại" (Vietnamese: optimize the file list screen, keep current layout) | Redesign (scoped) | design workflow (or scoped variant), `patterns/file.md`, selection guide | Keep dense list; reject card-grid; 3 options still required for primary-screen redesign |

## Small-fix `Switch` proof (must not alter the app shell)

For cases #7 and #8, the expected behavior is:

1. **Route:** Small component fix. Load only the `Switch` row in `selection-guide.md` (plus `api-compatibility.md` only if version-dependent styling is involved) and run `python scripts/lookup_component.py --id switch --tier <tier>`.
2. **Tier rule:** `lookup_component.py` returns `switch` / `Switch` on `expressive_supported`, `baseline_only`, and `unknown`. `Switch` is valid on all tiers and must not be flagged as deprecated.
3. **Allowed edits:** the `Switch` composable/row, its label layout, padding/touch target, semantics (`stateDescription`, `toggleable`/role), and local 200% text wrapping needed to fix the overlap.
4. **Forbidden edits:** app shell, root `Scaffold`, navigation bars/rails/drawers, theme/color scheme/typography/shape overrides, other settings rows, or adding `SampleScreen`/`EssentialsAppShell`.
5. **No design workflow:** skip the 3-layout workflow and pattern files; a one-control fix does not need screen-level invention.
6. **Verification:** a focused UI/semantics test (or accessibility dump) confirms the Switch label does not overlap at font scale 2.0, the control keeps checked-state semantics, and the touch target is ≥48dp. The diff touches only the affected composable/row.

## Explicit Essentials proof (must locate the matching reference)

For cases #9 and #10, the expected behavior is:

1. **Gate:** Essentials patterns are allowed only because the prompt explicitly requests Essentials or clearly selects a matching utility pattern. Non-Essentials requests must not load Essentials defaults.
2. **Route:** Load [sameerasw-essentials.md](../../md3-design/references/inspiration/sameerasw-essentials.md) and one exact pattern: `patterns/settings.md` for grouped settings cards/floating toolbar, or `patterns/file.md` for adaptive list-detail, depending on the request.
3. **Reuse rules:** take ideas (grouped settings containers, adaptive list-detail, optional floating toolbar) and preserve MIT attribution if code is reused. Do not adopt pitch-black surfaces, Google Sans Flex, or 24dp cards as global defaults; do not assume `SampleScreen` or `EssentialsAppShell` exists in the user's project.
4. **Re-verify with M3:** check component IDs through `lookup_component.py`, check tier branch through `inspect_project.py`, and keep `Switch` valid for notification toggles.
5. **Verification:** the decision record names the Essentials reference file and pattern file loaded; generated UI still passes M3 tokens, 200% text, wide layout, and reduced-motion checks.

## Description/trigger coverage checks

- [ ] Frontmatter description names new UI design, redesign, component/UI audit, targeted small/component fixes, and explicit Essentials-style requests.
- [ ] Routing table distinguishes all five task types and limits reference loading to 1–2 files per step.
- [ ] English and Vietnamese prompts route to the same task types by intent, not exact keywords.
- [ ] Small fix loads neither creativity workflow nor domain pattern files and cannot modify the app shell.
- [ ] Essentials path is reachable only via explicit request/selection and resolves to `sameerasw-essentials.md` plus one matching pattern.
- [ ] Version-sensitive prompts still run `inspect_project.py` and preserve dual-branch Save rules.
