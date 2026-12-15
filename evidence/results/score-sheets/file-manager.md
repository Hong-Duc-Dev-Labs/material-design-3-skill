# Score Sheet — B3 File Manager (“Local Files”)

- **Brief:** `evals/briefs/file-manager.md`
- **Clean session:** `evals/clean-session/file-manager` — **run 2** after fixing the skill's accessibility-tree label guidance (run 1 archived at `evals/clean-session/_archive/file-manager-run1`, attempt evidence in `evidence/results/attempts/file-manager-run1/`). Independent fresh agent, model `opencode-go/deepseek-v4.1-flash:high`, text-only.
- **Source tree SHA-256:** `70e81de777ea925a…` (full value in capture/recording JSON)
- **APK SHA-256:** `c0c48bcfad3e4ef1…` (`app/build/outputs/apk/debug/app-debug.apk`)
- **Build:** `build-log.txt` — `BUILD SUCCESSFUL` (`assembleDebug`, `testDebugUnitTest`, `assembleDebugAndroidTest`); unit tests `FileModelTest` 8/8 pass; androidTest `FileManagerUiTest` compiled
- **Capability tier:** `expressive_supported` (Material3 1.5.0-alpha26, Compose BOM 2026.08.00)
- **Screenshots (from this APK):**
  - compact light: `screens/file-manager-compact-light.png`
  - compact dark 200%: `screens/file-manager-compact-dark-large-font.png`
  - wide light: `screens/file-manager-wide-light.png` (1280×800dp)
- **Interaction recording:** `recordings/file-manager-interaction.mp4` (+ `.json`, `.xml`): 23/23 steps pass — open Projects → back via `Go up to Documents`, select Projects + notes.txt → `2 selected`, delete confirmation `Delete 2 items?` → snackbar `Deleted 2 items` → Undo restores 7 items, sort Size updates `Sort: Size`, New folder FAB → dialog → Create empty shows `Enter a folder name` → Cancel dismisses.
- **Reduced-motion pass:** `reduced-motion/file-manager-reduced-motion.json` — 5/5 steps with animator scale 0 (select → `1 selected`, clear selection).

## Run 1 defect and resolution

Run 1's wide-layout FAB was visually labeled “New folder” but the accessibility tree (`uiautomator dump`) exposed the clickable node with empty text/content-desc — an unlabeled primary Create-folder action (serious accessibility failure). The skill was updated (`android-compose.md`, `accessibility.md`, SKILL Done checklist) to require explicit labels on focusable/FAB wrappers and verification in the accessibility tree. Run 2 adds `Modifier.semantics { contentDescription = "New folder" }` to the FAB; the accessibility dump exposes `New folder` at the FAB bounds, and the list reserves 112dp bottom padding.

## Score (run 2)

| Criterion | Pts | Awarded | Evidence / reason |
|---|---|---|---|
| M3 conformance | 15 | 15 | `Scaffold`, top bar, breadcrumb, dense `ListItem`-style rows, `Checkbox`, `DropdownMenu` sort, `AlertDialog`s, `SnackbarHost`, `OutlinedTextField`, extended FAB, `NavigationRail`, dividers; Material theme tokens. |
| Component selection | 15 | 15 | File-browsing-specific controls: dense rows with metadata, checkbox selection + contextual top bar, confirmation dialog + undo snackbar, sort menu, FAB create-folder with validation. |
| Hierarchy | 15 | 15 | Path/title → storage summary/count/sort → dense rows → contextual selection bar; details pane on wide; storage stays secondary. |
| Product identity | 15 | 15 | Dense utilitarian browser composition; no card bloat; distinct from settings/weather/clock/music. |
| Typography & color | 10 | 9 | Clear name/metadata hierarchy, selection tint plus checkbox/state text, error color for delete; contrast readable in light/dark screenshots. |
| Shape & layout | 10 | 9 | Wrapping breadcrumb and stacked row text at 200% with no clipping; wide uses rail + list (max 840dp). Minor: the floating FAB overlaps a row in the initial 200% frame (standard M3 overlay; rows can scroll above it via bottom padding). |
| Motion | 10 | 8 | `MotionScheme.standard()`, spatial FAB scale, effects color/bar fade, reduced motion snaps/None transitions; primary states visible without animation; reduced-motion pass 5/5. |
| Accessibility | 5 | 5 | Accessibility tree exposes FAB `New folder`, `Select <name>` checkboxes, `Go up to <parent>`, `Delete selected`, `Clear selection`, `N selected`; dialogs labeled, inline error text; transient selection states also in text. |
| Adaptive | 5 | 5 | Wide screenshot: `NavigationRail` locations + list pane (max 840dp); compact row checkboxes retained. |
| **Total** | **100** | **96** | **Pass (≥85), no blockers** |

## Brief task-specific checks

- [x] Folder navigation and back/breadcrumb update current path — recording (Projects → Design visible → `Go up to Documents` → `7 items`).
- [x] File sizes/dates visible and scannable; sort changes order — screenshots; recording `Sort: Name` → `Sort: Size`.
- [x] Delete requires confirmation; snackbar Undo restores rows — recording `Delete 2 items?` → `Deleted 2 items` → Undo → `7 items`.
- [x] 200% text scale doesn't clip metadata/actions; rows tappable — compact dark screenshot (rows wrap metadata to two lines; targets Material 56dp rows).
- [x] Wide layout adapts (rail + list) with sensible max width — wide screenshot.
- [x] Empty/duplicate folder name shows inline error and does not create — recording `Enter a folder name`; duplicate logic + unit test in `FileModelTest`.

**Verdict:** PASS 96/100 (run 2). Run 1 blocked on unlabeled FAB in accessibility tree, fixed and re-verified.
