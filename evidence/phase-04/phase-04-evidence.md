# Phase 4 Evidence — Jetpack Compose Integration

Date: 2026-12-15. Host: Windows 10.0.26300 x64. All checks local.

## Environment

- `ANDROID_HOME=D:\Android\Sdk`, adb from `D:\Android\Sdk\platform-tools\adb.exe`.
- JDK: Temurin `17.0.21.1+8`; Gradle wrapper `9.3.1`; AGP `9.1.0`; Kotlin `2.3.10`.
- Emulator: `emulator-5554` (`wp_pixel_7_pro`, API 35, `sdk_gphone64_x86_64`), boot log in `emulator-boot.log`.
- Screen kept awake for instrumented focus tests (`svc power stayon true`, `screen_off_timeout 1800000`).

## Reference project (`evals/compose/`)

Two product flavors compile the same `main` source set against different Material3 artifacts and supply tier-specific entry points (`PlatformExpressive.kt` / `PlatformBaseline.kt`):

| Flavor | Material3 | Compose BOM (UI) | activity-compose |
|---|---|---|---|
| `expressive` | `1.5.0` stable (updated 2026-12-15 after M3 blog + Maven AAR/source check) | `2026.08.00` (UI 1.12.0) | `1.12.4` |
| `baseline` | `1.3.1` | `2024.12.01` (UI 1.7.6) | `1.9.3` |

### Commands and results

| Command (from `evals/compose/`) | Log | Result |
|---|---|---|
| `gradlew.bat :app:assembleExpressiveDebug :app:assembleBaselineDebug :app:testExpressiveDebugUnitTest :app:testBaselineDebugUnitTest` | `build-and-unit.log` | PASS on Material3 1.5.0 stable + 1.3.1 (both APKs built, unit tests pass) |
| `gradlew.bat :app:connectedExpressiveDebugAndroidTest` | `instrumented-expressive.log` | PASS 8/8 tests |
| `gradlew.bat :app:connectedBaselineDebugAndroidTest` | `instrumented-baseline.log` | PASS 8/8 tests |
| Same build including temporary copies of `assets/component-examples/*.kt` and the three rendered `assets/essentials/kotlin/*.kt` | `build-and-unit-with-examples.log` | PASS — all asset templates compile on both flavors |

Instrumented tests (`ReferenceScreensTest.kt`) cover: Save branch (primary Save, menu items, menu back dismiss, profile dialog initial focus, dialog back dismiss, focus restoration), music transport/seek/queue/semantics, clock timer/stopwatch/alarm presets, file multi-select/delete/undo/create/sort, weather city switch/refresh/day detail, compact 200% font reachability, wide window rail/two-pane/constrained width, reduced-motion immediate settle.

### Branch execution proof

APK SHA-256 and device-side branch log (fresh process launches with `--es screen settings`):

| Flavor | APK SHA-256 | Branch log |
|---|---|---|
| expressive | `ba59e5d7aa380fd8f667b8743601313b77367293b86cbf7460e443c7d2f5dcbb` | `branch-log-run-expressive.txt`: `save_branch=expressive_supported symbols=SplitButton componentSet=split-button motion=MaterialTheme.motionScheme` |
| baseline | `286290799e222678432fe867fe234f778d3aa2d601664c327fec190599dc5c8c` | `branch-log-run-baseline.txt`: `save_branch=baseline_only symbols=Button+DropdownMenu componentSet=buttons+menus motion=explicit spring(dampingRatio, stiffness)` |

Screenshots of the running builds: `settings-expressive.png` (SplitButton) and `settings-baseline.png` (Button + menu trigger). Both flavors were also verified on device by the instrumented tests (expressive asserts `split_button` exists; baseline asserts it does not exist, and both exercise the menu actions).

### Discovered API facts

- `material3-android:1.5.0` stable AAR + sources (rechecked from Google Maven, 2026-12-15): `SplitButtonKt` contains `SplitButtonLayout` only; top-level `SplitButton` existed only in `1.5.0-alpha26` and was removed before stable. Stable `SplitButtonLayout` + `SplitButtonDefaults.LeadingButton/TrailingButton` are not deprecated and need no opt-in. The expressive flavor now pins `1.5.0` stable (pairing with Compose UI 1.12.0 from BOM 2026.08.00); `PlatformExpressive.kt` uses `SplitButtonLayout`.
- Stable signature verified from the 1.5.0 sources jar: `SplitButtonLayout(leadingButton, trailingButton, modifier = Modifier, spacing = SplitButtonDefaults.Spacing)` with `SplitButtonDefaults.LeadingButton/TrailingButton` and a sibling `DropdownMenu` in a wrapping `Box`; no top-level `SplitButton` in stable. Catalog, examples, docs, and clean-session template were updated; the Settings clean session was re-run on stable 1.5.0.
- Compose UI 1.12 delegates `Modifier.clickable`'s focus target into a child `FocusableNode`, so `Modifier.focusRequester(fr)` alone on a Material `Button`/`TextButton` did **not** take focus in the instrumented test (`Focused=false`, `LocalWindowInfo.isWindowFocused=true`). Adding an explicit `.focusable()` after `.focusRequester(fr)` produced `Focused=true` and the focus-restoration test passes on both flavors. The reference app and `android-compose.md` record this.
- A focused text field can consume the first injected back press (IME hide); the instrumented helper sends back again when the dialog is still present. Back dismissal and focus restoration are verified text-first in the instrumented tests.

## Optional Essentials installer (`scripts/install_essentials.py`, `assets/essentials/`)

- Manifest `assets/essentials/manifest.json` lists three groups (`grouped-settings`, `adaptive-list-detail`, `floating-toolbar`) with source paths and SHA-256 hashes; `NOTICE.md` carries the MIT attribution for the `sameerasw/essentials` inspiration. No fonts, pitch-black theme, or app shell are bundled.
- Pre-flight validates every selected manifest source (exists + hash + target path) before writing; a missing source fails with exit 2 and no files written.
- Existing user files are skipped unless `--force`; `--force` writes a same-directory temp file + `fsync` + `os.replace()`.
- Symlinks/junctions in destination paths are rejected; non-regular destinations are rejected; a multiply-linked destination is replaced at its path only, leaving the other hard link's bytes unchanged.
- Unit tests (`scripts/tests/test_install_essentials.py`): 14 tests, all pass; 2 symlink-creation tests skipped on this host because `os.symlink` needs Windows Developer Mode/elevation. The junction test (`mklink /J`) and hard-link test execute for real on NTFS and pass; the shared `is_link_like`/`check_destination_safety` path covers both.
- Full suite: `python -m unittest discover -s scripts/tests` → 54 tests OK (2 skipped), `python scripts/validate_catalog.py` → PASS.

## Quality gates

- `quick_validate.py` on `md3-design` → `Skill is valid!`
- `lint_cruft.py --routing` after rewording the HIGH finding → see `evidence/phase-04/lint-cruft.txt`.
- `references/platforms/android-compose.md` added and linked from `SKILL.md`, `api-compatibility.md`, and `selection-guide.md`; 16 catalog components marked `compile_verified_in_phase_4`.

## Material3 1.5.0 stable re-verification (2026-12-15, after ak-xia/M3-blog review)

- `assembleExpressiveDebug` + `assembleBaselineDebug` + both flavor unit tests PASS (`build-and-unit.log`); examples compile check PASS (`build-and-unit-with-examples.log`, including updated `SaveWithOptionsExpressive.kt` using `SplitButtonLayout`).
- Connected instrumented tests PASS 8/8 on the expressive flavor and 8/8 on the baseline flavor (`instrumented-expressive.log`, `instrumented-baseline.log`) with a single phone emulator attached (the suite assumes compact phone layout for some tags; running with a second tablet emulator attached fails those compact-specific tags).
- Weather test hardened for stable 1.5.0: day-detail dialog dismissed via its `Close` button (Espresso.pressBack can pick the unfocused activity root while a dialog window is focused) and post-`performScrollTo` dialog actions use the button `OnClick` semantics action (pointer clicks right after scrollTo landed on stale bounds under 1.5.0).
- M3 blog/API facts recorded in `references/platforms/api-compatibility.md`: stable 1.5.0 graduated Expressive components; `SplitButtonLayout` stable, top-level `SplitButton` alpha-only; `MaterialShapes`/`LoadingIndicator` still experimental; `AppBarWithSearch` requires `ExperimentalMaterial3Api`; `HorizontalFloatingToolbar`/`VerticalFloatingToolbar`; wavy progress stable; Compose-first/M2-deprecated direction.

## Known limits / not claimed

- No screenshots/recordings from clean-session skill outputs were produced in Phase 4 (those belong to Phase 5).
- Visual pixel review is limited to the two settings screenshots; layout/state/accessibility claims rest on the instrumented semantics assertions.
- `material3:1.5.0` stable is not in the local Gradle cache; the SplitButton-absence check was performed on the cached AAR class listing (`SplitButtonKt` has only `SplitButtonLayout`).
