# Adaptive Layout

Sources (read 2026-12-15):
- https://m3.material.io/foundations/layout/breakpoints/overview (from `/m3/pages/breakpoints`)
- https://m3.material.io/foundations/layout/layout-overview/overview (layout overview)
- https://m3.material.io/components/navigation-bar/overview, `/navigation-rail/overview`, `/navigation-drawer/overview`
- https://m3.material.io/components/toolbars/overview
- https://developer.android.com/jetpack/androidx/releases/compose-material3 (adaptive navigation suite)
- https://m3.material.io/blog/whats-new-at-io26 (I/O 2026 expressive layout scaffold, spacing system, device guidance)
- https://m3.material.io/blog/material-is-compose-first (Compose-first, adaptive/navigation3 integration)
- `evidence/baseline/github-repos-audit.md` (reference repo breakpoint implementations)

## Decisions

1. **Use five width breakpoints** (older docs call these window size classes):

| Breakpoint | Width | Common devices | Panes | Navigation |
|---|---|---|---|---|
| Compact | `< 600dp` | Phone portrait | 1 pane | Navigation bar (or modal navigation rail) |
| Medium | `600–839dp` | Tablet portrait, unfolded foldable | 1 recommended; 2 only for low-density content | Navigation bar or modal navigation rail |
| Expanded | `840–1199dp` | Phone landscape, tablet landscape, desktop | 1 or 2 (2 recommended) | Collapsed/expanded navigation rail (modal or standard); drawer not recommended |
| Large | `1200–1599dp` | Desktop/laptop | 1 or 2 (2 recommended) | Expanded/standard navigation rail |
| Extra-large | `1600dp+` | Desktop, ultra-wide | 1–3 (3 recommended) | Expanded/standard navigation rail |

Height breakpoints (compact/medium/expanded) also exist on Android for unusually short/tall windows; most vertically scrolling layouts don't need height-specific changes.

2. **Adapt by revealing/dividing/resizing/repositioning/swapping**, not just scaling. Ask at each breakpoint: what is revealed? divided into panes? resized? repositioned? swapped for another component?
3. **Panes:** compact/medium → single pane (two panes in medium only for low-density settings-like content); expanded/large → list-detail/two-pane recommended; extra-large → up to three panes.
4. **Navigation choice follows breakpoint/device:**
   - Compact/medium: navigation bar (3–5 destinations equal importance) or modal navigation rail.
   - Medium–extra-large: navigation rail (3–7 destinations + optional FAB), collapsed/expanded; expanded rail replaces navigation drawer.
   - Navigation drawer is not recommended in M3 Expressive; toolbar (docked/floating) shouldn't appear at the same time as a navigation bar.
5. **Compose implementation:** use AndroidX adaptive libraries (`androidx.compose.material3.adaptive`, `currentWindowAdaptiveInfoV2`, window size class / navigation suite) rather than hardcoding `LocalConfiguration.screenWidthDp` thresholds; react to window resize, multi-window, unfolding, and hinge posture (list-detail scenes can split around vertical hinges). `material3-window-size-class:1.5.0` and `material3-adaptive-navigation-suite:1.6.0-alpha02` are the current artifacts listed by AndroidX. Material Adaptive is being integrated with Navigation3 metadata so one adaptive scaffold can drive navigation across window sizes; keep navigation intent in screen destinations instead of duplicating shells per breakpoint.
6. **Wide layout quality:** constrain reading width (e.g. settings detail pane), use two/three panes for related content, keep touch targets and content density appropriate; don't simply stretch phone columns.
7. **Insets & orientation:** handle rotation/window resize without losing state; apply insets once per window; test compact portrait, compact landscape/medium, and wide expanded/large.
8. **I/O 2026 direction:** the expressive layout scaffold adds spacing tokens that adapt margins, padding, and gaps to device type and density (see [spacing.md](spacing.md)). Watches and XR have their own guidance; this skill targets phone/tablet/desktop-width Compose windows, so do not invent watch/XR layouts without consulting that guidance.

Reference repo notes:
- Expressive Clock uses only two classes at 600×600dp (`AppWindowSizeInfo`) — fine as a minimal demo but not full M3 adaptive guidance.
- Essentials upstream uses `currentWindowAdaptiveInfoV2`, hinge posture, min 600dp two-pane width, 360dp min list / 280dp detail; old skill kit omitted this entirely.
- M3E Canvas switches navigation bar → rail at 840dp on a 1280×800 desktop frame.

## Anti-examples

- One phone column stretched across a 1280dp window (rows/switches spanning entire width).
- Two dense panes forced at 600–839dp (medium) where content needs full width.
- Using navigation drawer on expanded windows instead of expanded rail (not recommended in Expressive).
- Showing bottom navigation bar + floating toolbar simultaneously, or rail + drawer.
- Hardcoding `orientation`/`swift` device checks instead of window breakpoints; ignoring resizable windows.
- Losing selected city/file/settings state on resize/rotation.
- Applying phone margins/padding to wide panes without constraining width.
- Skipping adaptive work because "the brief is a phone app" — every brief is evaluated at 1280×800 too.

## Verification checklist

- [ ] Layout tested at `<600dp`, medium if relevant, `840–1199dp`, and `1280×800dp` wide.
- [ ] Navigation changes appropriately (bar vs rail); no drawer/toolbar conflicts.
- [ ] Wide layout uses rail/two-pane/constrained width; pane content doesn't stretch awkwardly.
- [ ] State survives resize/rotation; hinges/multi-window handled if foldable.
- [ ] Insets applied once; no content obscured.
