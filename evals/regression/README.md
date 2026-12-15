# Phase 5 Regression / Acceptance Harness

This directory reproduces the clean-session acceptance checks. It is evaluation
tooling for the skill package, not shipped in `md3-design/`.

## Layout

- `capture_screen.py` — installs a clean-session APK on an emulator, sets
  theme/font scale, captures a screenshot, and writes JSON metadata tying the
  image to the APK SHA-256 and clean-session source-tree SHA-256.
- `ui_driver.py` — drives the primary-action scenario from `actions/<slug>.json`
  while `screenrecord` captures the device. Elements are located from the
  accessibility tree (uiautomator dump) by text/content-description, and each
  assertion is recorded as text evidence (`recordings/<slug>-interaction.json`
  + `.mp4` + final `.xml`). A focused text field may consume the first back
  press (IME hide); use explicit Cancel or a second back.
- `record_interaction.py` — coordinate-step alternative that runs `screenrecord`
  while replaying fixed taps/swipes/keys.
- `verify_evidence.py` — validates the full evidence chain for all 5 briefs
  (`brief → source hash → build log → APK hash → screenshots/recording → score sheet`).
- `install_acceptance.py` — installs the packaged zip into two simulated skill
  roots, checks tree hashes/extra files/idempotent reinstall, then injects a
  second-target failure and verifies rollback of both targets from backups.

## Commands (from workspace root)

```bash
# 1. Clean-session APKs: each project builds itself
cd evals/clean-session/<slug> && ./gradlew.bat --console=plain :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest > build-log.txt 2>&1

# 2. Screenshots (phone emulator for compact; tablet emulator for wide)
python evals/regression/capture_screen.py --serial emulator-5554 \
  --apk evals/clean-session/<slug>/app/build/outputs/apk/debug/app-debug.apk \
  --package <package> --activity <package>.MainActivity \
  --slug <slug> --variant compact-light --source-dir evals/clean-session/<slug> \
  --out-dir evidence/results
# repeat with --variant compact-dark-large-font; run wide-light on emulator-5556

# 3. Interaction recording (accessibility-tree driven)
python evals/regression/ui_driver.py --serial emulator-5556 \
  --apk <apk> --package <package> --activity <package>.MainActivity \
  --slug <slug> --source-dir evals/clean-session/<slug> \
  --scenario evals/regression/actions/<slug>.json --out-dir evidence/results

# 4. Evidence chain check
python evals/regression/verify_evidence.py

# 5. Package + install/rollback acceptance
cd "C:/Users/hongducdev/.omp/agent/skills/ak-skill-creator" && \
  python scripts/package_skill.py "D:/Material Design 3 Skill/md3-design" \
  "D:/Material Design 3 Skill/evidence/results/dist"
cd "D:/Material Design 3 Skill" && python evals/regression/install_acceptance.py \
  --zip evidence/results/dist/md3-design.zip \
  --work-dir evidence/results/install-sim \
  --report evidence/results/install-acceptance.json
```

## Environment notes

- Emulator AVDs: `wp_pixel_7_pro` (1440×3120 @ 560dpi ≈ 412×892dp) for compact
  variants; `wp_pixel_tablet` (2560×1600 @ 320dpi = 1280×800dp) for wide.
- Keep the device awake during captures (`svc power stayon true`,
  `settings put system screen_off_timeout 1800000`).
- Reduced-motion pass: `settings put global animator_duration_scale 0`, repeat
  the primary-action capture/recording, then reset to `1`.
- Accessibility tree check: `adb shell uiautomator dump /sdcard/ui.xml` exposes
  labels/content-descriptions/checked state without a vision model.
