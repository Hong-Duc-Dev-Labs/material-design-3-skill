# Optional Essentials Patterns (Opt-in Only)

Three state-hoisted Compose helpers for a user who **explicitly asks** for an Essentials-style UI or selects a matching utility pattern:

| Group | Source | Installed as |
|---|---|---|
| `grouped-settings` | `kotlin/GroupedSettings.kt` | `ui/essentials/GroupedSettings.kt` |
| `adaptive-list-detail` | `kotlin/AdaptiveListDetail.kt` | `ui/essentials/AdaptiveListDetail.kt` |
| `floating-toolbar` | `kotlin/FloatingPillToolbar.kt` | `ui/essentials/FloatingPillToolbar.kt` |

They are **not** the default Material 3 kit: no `SampleScreen`, no `EssentialsAppShell`, no pager shell, no Google Sans Flex font, no pitch-black theme, and no haptics are installed. Every composable takes state, callbacks, and `Modifier` from the caller and reads `MaterialTheme`.

## Install

```bash
# Preview first (validates manifest + paths, writes nothing)
python scripts/install_essentials.py --module app --package com.acme.demo --dry-run

# Install all groups into <module>/src/main/kotlin/com/acme/demo/ui/essentials/
python scripts/install_essentials.py --module app --package com.acme.demo

# One group, or replace existing files atomically
python scripts/install_essentials.py --module app --package com.acme.demo --only floating-toolbar
python scripts/install_essentials.py --module app --package com.acme.demo --force
```

Behavior:

- All manifest entries (source file present + SHA-256 match + safe target path) are verified **before** the first write. A missing or modified source fails with exit code 2 and writes nothing.
- Existing files are skipped unless `--force`. A second run without `--force` preserves user edits.
- `--force` writes to a same-directory temp file, fsyncs, and swaps it in with `os.replace()`.
- Symlinks/junctions in the destination path are rejected (including links that escape the module root); non-regular destinations are rejected. A multiply-linked destination is replaced at its path only, so the other hard link's bytes are untouched.
- Runs from the packaged skill copy as well as the workspace; no Gradle files are edited.

## Migration from the old kit

The previous `md3-design` shipped a full `assets/kotlin/` kit and `scripts/install_essentials_ui.py` that copied `EssentialsAppShell`, `SampleScreen`, theme files, fonts, and Vietnamese-labeled components into the app. That approach is retired:

1. Keep the app's existing theme, navigation, and screens. Do **not** install the old kit or overwrite the app's `ui/theme/` files.
2. Delete unused old-kit files only after confirming nothing references them (`grep -rn "EssentialsAppShell\|SampleScreen\|RoundedCardContainer" <module>/src`).
3. If the user explicitly wants grouped settings, adaptive list-detail, or a floating pill toolbar, install only the matching group above and adapt it to the app's theme and state.
4. Attribution: these files are MIT-licensed rewrites inspired by `sameerasw/essentials` (`Copyright (c) 2025 Sameera Sandakelum`); keep the header and `NOTICE.md` with any copied file.
