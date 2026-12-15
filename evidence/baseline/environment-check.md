# Environment Check (Red Team gate for Phase 1)

Date: 2026-12-15
Host: Windows 10.0.26300, x64

## Commands run and results

### Android SDK variables

```powershell
$env:ANDROID_HOME      -> D:\Android\Sdk
$env:ANDROID_SDK_ROOT  -> D:\Android\Sdk
```

SDK contents present under `D:\Android\Sdk`: `build-tools` (34.0.0, 35.0.0, 36.0.0), `platforms` (android-34, android-35, android-36), `platform-tools`, `emulator`, `cmdline-tools\latest`, `system-images` (android-26 default x86_64, android-35 google_apis x86_64), `cmake`, `ndk`, `licenses`.

### adb resolution

```powershell
Get-Command adb -All
  Name    : adb.exe
  Source  : C:\Users\hongducdev\AppData\Local\Android\Sdk\platform-tools\adb.exe
```

- **Mismatch:** `adb` on PATH belongs to `C:\Users\hongducdev\AppData\Local\Android\Sdk`, **not** the build SDK at `ANDROID_HOME=D:\Android\Sdk`.
- Both adb binaries report `Android Debug Bridge version 1.0.41 / Version 37.0.3-16887417` (checked with `adb version` and `D:\Android\Sdk\platform-tools\adb.exe version`).
- **Chosen adb for all build/test work:** `D:\Android\Sdk\platform-tools\adb.exe` (the one inside `ANDROID_HOME`). Scripts must call this path or prepend `D:\Android\Sdk\platform-tools` to PATH.

### Connected devices

```text
$ D:\Android\Sdk\platform-tools\adb.exe devices -l
List of devices attached
(empty)
```

No device or running emulator was attached at rest.

### Emulator and AVDs

```powershell
Get-Command emulator  -> not on PATH
D:\Android\Sdk\emulator\emulator.exe -version
  Android emulator version 37.3.10.0 (build_id 16970787)
D:\Android\Sdk\emulator\emulator.exe -list-avds
  widgyo_api26
  wp_pixel_2
  wp_pixel_7_pro
  wp_pixel_tablet
```

AVD locations: `C:\Users\hongducdev\.android\avd\*.ini` (real paths in `.android\avd\*.avd`), profiles:

| AVD | Target | Image | LCD | RAM |
|---|---|---|---|---|
| `widgyo_api26` | android-26 | default x86_64 | 1080x1920 @420 | 1536M |
| `wp_pixel_2` | android-35 | google_apis x86_64 | 1080x1920 @420 | 1536M |
| `wp_pixel_7_pro` | android-35 | google_apis x86_64 | 1440x3120 @560 | 1536M |
| `wp_pixel_tablet` | android-35 | x86_64 | 1600px? (tablet profile) | — |

### Boot verification (headless)

```bash
D:/Android/Sdk/emulator/emulator.exe -avd wp_pixel_7_pro \
  -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect -port 5554
D:/Android/Sdk/platform-tools/adb.exe -s emulator-5554 shell getprop sys.boot_completed
# -> 1 after 32 seconds
D:/Android/Sdk/platform-tools/adb.exe devices -l
# -> emulator-5554 device product:sdk_gphone64_x86_64 model:sdk_gphone64_x86_64
# -> Android release 15 (API 35)
# killed with: adb -s emulator-5554 emu kill
```

Result: **AVD bootable**. `wp_pixel_7_pro` (API 35) reached `sys.boot_completed=1` in 32s with software GPU. The emulator was then shut down cleanly.

### Other tooling

- Java: OpenJDK 17.0.21.1 Temurin (on PATH).
- Gradle: not on PATH; projects are expected to use their Gradle wrapper. No wrapper exists yet in this workspace.
- Python: 3.12.10 (`C:\Users\hongducdev\AppData\Local\Programs\Python\Python312\python.exe`).
- Node: v22.23.4; `npx playwright --version` -> 1.66.0 (chromium 1255 installed under `%LOCALAPPDATA%\ms-playwright`).
- Git: repository on branch `main` with no commits yet.

## Blockers / caveats

- Use `D:\Android\Sdk\platform-tools\adb.exe` explicitly; the PATH `adb` comes from a different SDK install.
- `emulator` is not on PATH; invoke `D:\Android\Sdk\emulator\emulator.exe`.
- `D:\Android\Sdk\platforms` contains up to android-36, while current AndroidX material3 1.5.0 docs reference compileSdk 37 in some notes; build configuration in Phase 4 must verify compileSdk availability (this may require installing platform 37 or pinning compatible library versions).
- No physical device is connected; emulator boot is verified and adequate for Phase 1 red-team check.
