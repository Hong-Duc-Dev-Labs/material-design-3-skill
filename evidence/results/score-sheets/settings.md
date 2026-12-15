# Score Sheet — B5 Settings (“Studio Settings”)

- **Brief:** `evals/briefs/settings.md`
- **Clean session:** `evals/clean-session/settings` — **run 2** after the Material3 **1.5.0 stable** update and the stable split-button correction. Run 1 (Material3 1.5.0-alpha26, top-level `SplitButton`) is archived at `evals/clean-session/_archive/settings-run1` with attempt evidence in `evidence/results/attempts/settings-run1/`. Independent fresh agent, model `opencode-go/deepseek-v4.1-flash:high`, text-only.
- **Source tree SHA-256:** `81d2c3b026c1ec5e…` (full value in capture/recording JSON)
- **APK SHA-256:** `54e1a93063089823…` (`app/build/outputs/apk/debug/app-debug.apk`)
- **Build:** `build-log.txt` — `BUILD SUCCESSFUL` (`assembleDebug`, `testDebugUnitTest`, `assembleDebugAndroidTest`); unit tests `SettingsLogicTest` 6/6 pass; androidTest `SaveWithOptionsBranchTest` compiled
- **Capability tier:** `expressive_supported` — Material3 **1.5.0 stable** + Compose BOM `2026.08.00`
- **Screenshots (from this APK):**
  - compact light: `screens/settings-compact-light.png`
  - compact dark 200%: `screens/settings-compact-dark-large-font.png`
  - wide light: `screens/settings-wide-light.png` (1280×800dp)
- **Interaction recording:** `recordings/settings-interaction.mp4` (+ `.json`, `.xml`): 18/18 steps pass — Save → `Settings saved`; menu trigger → `Save as copy` + `Export JSON`; Save as copy → `Saved a copy`; Export JSON → `Settings JSON exported`; Edit profile dialog → Cancel dismisses; rail jump `Style` → select `Light` → preview summary `Light · Dynamic color · 100%`.
- **Reduced-motion pass:** `reduced-motion/settings-reduced-motion.json` — 5/5 steps with animator scale 0 (Save + menu open).

## Run history

- **Run 1** (archived): passed on `1.5.0-alpha26` using the top-level `SplitButton` wrapper. After the ak-xia/M3-blog review and AAR/source verification proved top-level `SplitButton` was removed before 1.5.0 stable and `SplitButtonLayout + SplitButtonDefaults` is the stable API, the template and skill were updated to stable 1.5.0 and this brief was re-run (per Phase 5 rule: re-run affected cases after a fix).
- **Run 2** (this sheet): built with `material3:1.5.0` stable and `SplitButtonLayout`; no alpha-only API.

## Score (run 2)

| Criterion | Pts | Awarded | Evidence / reason |
|---|---|---|---|
| M3 conformance | 15 | 15 | `MaterialExpressiveTheme` + `MotionScheme.expressive()`, grouped tonal section containers with inset dividers, `FilterChip`/radio rows, valid `Switch` (`onCheckedChange = null` + row toggle), `OutlinedTextField` errors, `AlertDialog`, `SnackbarHost`, `NavigationRail`, stable `SplitButtonLayout`; roles read from `MaterialTheme`. |
| Component selection | 15 | 15 | Stable Expressive split button (`SplitButtonLayout` + `SplitButtonDefaults.LeadingButton/TrailingButton` + sibling `DropdownMenu`); compiled fallback `Button` + `IconButton` + `DropdownMenu` selected via `StudioSettingsApp(saveBranch = Fallback)` and covered by compiled UI tests; `Switch` kept; radio rows valid at all tiers. |
| Hierarchy | 15 | 14 | Identity header + live appearance preview + grouped Account/Appearance/Alerts/Privacy/About sections; primary Save pinned bottom. Minor: preview card plus section cards is slightly dense at top on compact. |
| Product identity | 15 | 14 | Settings-specific composition (profile header, live preview, section rail on wide); no old Essentials clone (no pitch-black, no 24dp card wall, no font swap, no pager shell). |
| Typography & color | 10 | 9 | Clear title/section/label hierarchy; dynamic color + static accent schemes; light/dark 200% screenshots readable. Minor: email wraps mid-domain (`hongduc@example` / `.com`) at 200% beside avatar. |
| Shape & layout | 10 | 9 | 12dp section containers + pill primary button, 720dp max width on wide, Save bar in `Scaffold(bottomBar)` with nav-bar padding (content not permanently covered). |
| Motion | 10 | 8 | `MotionScheme.expressive()`, menu chevron spatial spec, built-in M3 dialog/menu/switch motion; reduced-motion device pass 5/5 with `snap()`/static chevron; state visible without motion. |
| Accessibility | 5 | 5 | `toggleable(role = Switch)`, `selectable(role = RadioButton)` + `selectableGroup`, text-field error semantics, 48dp targets, heading semantics, `More save options` contentDescription + Expanded/Collapsed stateDescription; recording confirms dialog open/cancel and all menu actions. |
| Adaptive | 5 | 5 | Wide screenshot: `NavigationRail` (Account/Style/Alerts/Privacy/About) with section jump + detail constrained to 720dp; compact scrolls with pinned Save bar. |
| **Total** | **100** | **94** | **Pass (≥85), no blockers** |

## Brief task-specific checks

- [x] Both Save branches execute Save / Save as copy / Export JSON independently — Expressive branch executed in the recorded APK with stable `SplitButtonLayout`; fallback branch compiled and covered by compiled androidTest; Phase 4 baseline sample verifies the fallback runtime separately (not reused as clean-session evidence).
- [x] Switch/radio/text-field semantics and error states — source semantics + unit validation tests + accessibility tree labels (`Edit profile`, `Display name` dialog recorded).
- [x] 200% font scale wraps labels without clipping switches/trailing controls — compact dark screenshot.
- [x] Dynamic color ON/OFF readable themes; theme/font updates preview — preview summary change proven in recording (`Light · Dynamic color · 100%`); static accent schemes in `Theme.kt`.
- [x] Clear cache requires confirmation and updates value — source dialog + unit logic (`Cache cleaned`/`0 MB`).
- [x] Wide layout uses two-pane/constrained width — wide screenshot.

**Verdict:** PASS 94/100 (run 2 on Material3 1.5.0 stable). Run 1 passed on alpha26 but used the removed `SplitButton` wrapper; re-run replaces that evidence.
