# Score Sheet — B4 Weather (“Skyline”)

- **Brief:** `evals/briefs/weather.md`
- **Clean session:** `evals/clean-session/weather` (independent fresh agent, model `opencode-go/deepseek-v4.1-flash:high`, text-only)
- **Source tree SHA-256:** `84f37744b26e…` (full value in capture/recording JSON)
- **APK SHA-256:** `f96e4d76d9e7…` (`app/build/outputs/apk/debug/app-debug.apk`)
- **Build:** `build-log.txt` — `BUILD SUCCESSFUL` (`assembleDebug`, `testDebugUnitTest`, `assembleDebugAndroidTest`); unit tests `WeatherStateTest` 8/8 pass
- **Capability tier:** `expressive_supported` (Material3 1.5.0-alpha26, Compose BOM 2026.08.00)
- **Screenshots (from this APK):**
  - compact light: `screens/weather-compact-light.png`
  - compact dark 200%: `screens/weather-compact-dark-large-font.png`
  - wide light: `screens/weather-wide-light.png` (1280×800dp)
- **Interaction recording:** `recordings/weather-interaction.mp4` (+ `.json`, `.xml`): 13/13 steps pass — Hanoi 24°C → tap Da Nang → 29°C + Sunny, Refresh → `Updated just now`, Manage cities → `4 saved`, Remove Tokyo → confirm dialog `Remove Tokyo?` → `Tokyo removed` snackbar → Undo.

## Score

| Criterion | Pts | Awarded | Evidence / reason |
|---|---|---|---|
| M3 conformance | 15 | 15 | `TopAppBar`, `FilterChip` city selector, tonal hero card, `Surface` hourly/daily rows, `ModalBottomSheet`, `AlertDialog`, `SnackbarHost`, `IconButton`; color roles and type from `MaterialTheme`. |
| Component selection | 15 | 15 | Weather-appropriate: hero current conditions, metric tiles, horizontal hourly strip, daily list, cities sheet with remove confirm + undo, day-detail dialog. |
| Hierarchy | 15 | 15 | City → display temperature → condition → metrics → updated/refresh → hourly → daily; clear in compact and wide screenshots. |
| Product identity | 15 | 15 | Distinct weather dashboard composition with content-tinted hero and forecast structures; not a generic settings/file template. |
| Typography & color | 10 | 10 | Display numerals, title/body/label roles, measured contrast reported (light hero 13.28:1, dark 7.21:1, metric tiles ≥7.2:1); light/dark screenshots confirm readability. |
| Shape & layout | 10 | 10 | 8/12/28dp shape hierarchy, scrollable hourly strip with partial-card affordance, 200% scales metrics to full-width rows without clipping (compact dark screenshot). |
| Motion | 10 | 8 | Spatial refresh/city transition + effects crossfade, reduced-motion snap via `ANIMATOR_DURATION_SCALE` observer; no blocking animation; spring distinction verified structurally, not measured. |
| Accessibility | 5 | 5 | Accessibility tree exposes text labels and icon-button descriptions (`Remove Tokyo` bounds 96×96px = 48×48dp at 320dpi); glyphs paired with text labels; selected city has `stateDescription`. |
| Adaptive | 5 | 5 | Wide screenshot: saved-city rail + forecast pane constrained to ~720dp; hourly strip uses wide space intentionally. |
| **Total** | **100** | **98** | **Pass (≥85), no blockers** |

## Brief task-specific checks

- [x] Current temperature/condition, hourly, daily visible and scrollable without occlusion — all three screenshots.
- [x] City switch updates hero/content; selected city clear — recording (Da Nang 29°C/Sunny) + hero `Selected` chip.
- [x] Add/remove city works with fixed data — remove confirm + undo in recording; add-city sheet section present in source (`Add Seoul`).
- [x] 200% compact dark doesn't clip temperature/metrics; strip remains accessible — compact dark screenshot.
- [x] Contrast on hero/colored surfaces verified; icons paired with labels — reported ratios + visible labels.
- [x] Wide uses city rail + constrained forecast column — wide screenshot.

**Verdict:** PASS 98/100.
