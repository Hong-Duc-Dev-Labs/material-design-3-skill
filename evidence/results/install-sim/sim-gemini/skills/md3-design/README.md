# md3-design

<img src="assets/preview/glow-hero.png" alt="Glow now playing — Material 3 Expressive preview built with md3-design">

*`Glow` now playing (Material 3 Expressive, Compose Material3 1.5.0 stable) designed by following this skill's own workflow — source and design record in `evals/preview/now-playing/`.*


Agent skill for designing, auditing, and fixing **Material 3 / M3 Expressive Android Jetpack Compose** UI with task-routed references, a machine-readable component catalog, and executable checks.

Not for Flutter, web, iOS, or Material Views/XML UI.

## Install

Copy or symlink this folder into the skills directory your assistant reads (for example `~/.agents/skills/md3-design` or `~/.gemini/skills/md3-design`):

```bash
git clone --depth 1 <repo-url> md3-design-src
cp -r md3-design-src/md3-design ~/.agents/skills/md3-design
# or symlink during development:
ln -s "$(pwd)/md3-design-src/md3-design" ~/.agents/skills/md3-design
```

After packaging, extract the archive and copy the extracted `md3-design/` directory the same way. Keep one installed copy per target; installing over an existing copy should be backed up first if you have local edits.

## Requirements

- Target app: Android Jetpack Compose with `androidx.compose.material3` (tier detection via `scripts/inspect_project.py`).
- Scripts: Python 3.9+, standard library only. Run from this directory (e.g. `python scripts/validate_catalog.py`).
- Optional: JDK 17 + Android SDK for the verifier builds; PyYAML only if you run external routing lint.

## Layout

```text
SKILL.md               task router, core rules, done checklist
references/            foundations, patterns, components/catalog.json, platforms, creativity, evaluation, inspiration
scripts/               inspect_project.py, lookup_component.py, audit_components.py, validate_catalog.py,
                       update_references.py, install_essentials.py + tests/
assets/component-examples/  state-hoisted Compose examples verified on Material3 1.5.0 and 1.3.1
assets/essentials/     optional MIT-attributed Essentials-style helpers (manifest + installer docs)
assets/preview/        README preview captures produced with this skill's own workflow
NOTICE.md              third-party attribution and source notes
LICENSE                MIT license for this skill (third-party notices in NOTICE.md)
```

## Verify this skill

```bash
cd md3-design
python scripts/validate_catalog.py
python -m unittest discover -s scripts/tests
python scripts/inspect_project.py /path/to/android-project
python scripts/lookup_component.py --task "Save with options" --tier expressive_supported
```

## Current verified baseline (2026-12-15)

- Material3 `1.5.0` stable (pairs with Compose UI/foundation 1.12.0) for `expressive_supported`; `1.3.1` for `baseline_only`.
- Stable split button API is `SplitButtonLayout` + `SplitButtonDefaults.LeadingButton/TrailingButton`; the top-level `SplitButton` wrapper existed only in `1.5.0-alpha26`.
- Compose Material 2 is deprecated; Material Views is in maintenance mode. See `references/platforms/api-compatibility.md` for M3 blog / I/O 2026 notes and exact API statuses.

Attribution and licenses for third-party ideas/values are in [NOTICE.md](NOTICE.md).

## License

MIT — see [LICENSE](LICENSE). Third-party notices are in [NOTICE.md](NOTICE.md).
