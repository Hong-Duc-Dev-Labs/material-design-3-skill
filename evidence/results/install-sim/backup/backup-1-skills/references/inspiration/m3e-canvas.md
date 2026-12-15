# M3E Canvas (lnkiai)

- Repo: https://github.com/lnkiai/m3e-canvas
- Audited commit: `05619efc47e53e11476cd6b8869db42e50ae8f43` (2026-11-25)
- License: **MIT** (`LICENSE`) plus `NOTICE` covering Apache-2.0 loading-indicator port and Google Material shape path data. Preserve `NOTICE` if reusing shape logic.

## What it is

A browser/Next.js sketchpad for Material 3 Expressive screens: drag real M3 parts onto phone/desktop frames, link flows, pick theme (palette, light/dark, contrast, shape, font, expressive motion), and generate an implementation prompt. Also ships an MCP server and `public/agent.md` JSON contract.

Key files at the audited commit:

- `lib/tokens.ts` — component geometry, size scales, theme model, screen/rail dimensions.
- `lib/prompt.ts` — converts the canvas document into a concise natural-language implementation brief (rows, grids, hierarchy, navigation, scroll behavior).
- `lib/color.ts`, `lib/theme.ts` — seed-based scheme generation, font loading from Google Fonts at runtime.
- `lib/shapes.ts` — 7-shape loading-indicator morph sequence.
- `public/agent.md` — JSON design-document schema for agents.
- `components/`, `packages/mcp/src/`.

## Useful observations

- Frames: phone `412×892 dp`, desktop `1280×800 dp`; `840dp` width switches navigation bar to navigation rail; canvases snap to a 4dp grid and 16dp margins.
- Button height scale: XS 32, S 40, M 56, L 96, XL 136 dp, with padding/icon/type interpolated proportionally between stops.
- Chips 32/40/56 dp; FABs 40/56/96 dp; connected button runs use 3dp gap, 28dp outer radius, 8dp inner radius; split-button hairline gap 2dp.
- Prompt generation explicitly describes rows, aligned grids, and per-part behavior — this helps text-only models keep layout structure instead of emitting generic cards.
- Theme dimensions (contrast levels, shape family, font choice, standard vs expressive motion) are explicit user choices, not hidden defaults.

## Limitations

- Web/CSS simulator, not Android Compose; dimensions are visual approximations.
- Motion is largely a settle curve (`340ms`, `cubic-bezier(0.2,0,0,1)`) rather than full spring tokens; no reduced-motion support found.
- Large Next.js/MCP dependency footprint; not embedded in the skill.

## Takeaway for the skill

Borrow the **quantified layout vocabulary** (screen sizes, component scales, 4dp grid, explicit row/grid wording) for Phase 3/4 guidance. Keep attribution and NOTICE obligations in mind when reusing values or shape logic.
