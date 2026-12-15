# README preview captures (Glow now playing)

Produced by following `md3-design`'s own workflow (`evals/preview/now-playing/DESIGN.md`): Material3 1.5.0 stable + Compose BOM 2026.08.00, MaterialTheme roles, content-keyed palettes, M3 components (TopAppBar, Card, FilterChip, ListItem, Slider, LinearWavyProgressIndicator, HorizontalFloatingToolbar, ModalBottomSheet, NavigationRail), expressive motion, L4 hero on compact and two-pane + navigation rail on wide.

- Source: `evals/preview/now-playing` (build log + APK in that folder)
- Captures and metadata: `evidence/preview/screens/preview-now-playing-{compact-light,compact-dark-large-font,wide-light}.png/.json`
- APK SHA-256: see metadata JSON (same APK/source hash for all three captures)
- README asset: `md3-design/assets/preview/glow-hero.png` (2400×1500 designed banner composed from the compact-light and wide-light captures above).
- Contrast: WCAG 2.1 ratios for all eight light/dark palettes are checked by `evals/preview/now-playing/check_contrast.py`, lowest text 6.00:1 and icons 4.87:1; recorded in `DESIGN.md`.
