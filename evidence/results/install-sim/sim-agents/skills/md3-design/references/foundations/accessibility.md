# Accessibility

Sources (read 2026-12-15):
- https://m3.material.io/foundations/designing/color-contrast
- https://m3.material.io/foundations/designing/structure
- https://m3.material.io/foundations/writing/text-resizing
- https://m3.material.io/foundations/overview/principles (accessible design overview)
- https://m3.material.io/foundations/layout/grids-spacing/density (48×48 target)
- https://developer.android.com/develop/ui/compose/accessibility
- Android platform `ValueAnimator.areAnimatorsEnabled()` (API 26+), Compose `MotionDurationScale`

## Decisions

1. **Touch targets ≥ 48×48dp.** Every interactive control must expose at least a 48dp square target even if the visual is smaller (expand touch bounds/`minimumInteractiveComponentSize`). Don't shrink controls under 48dp to gain density.
2. **Contrast:** small text ≥ **4.5:1**; large text (≥14pt bold / ≥18pt regular) and graphics ≥ **3:1**; clustered component containers ≥ 3:1 against background; disabled states exempt. Test dynamic color ON/OFF and high contrast.
3. **Text resizing ≥ 200%:** text and line height scale; padding/gaps stay constant at 1x. Avoid fixed heights; allow wrapping/scroll; keep icon+label pairs readable. Components with no text (checkbox, progress) don't need to resize. Fixed bottom docks/action bars must reserve their height (Scaffold `bottomBar` or measured bottom padding) so scrollable content is never covered at 1x or 2x; wrapping docks grow taller at 2x.
4. **Semantics & labels:**
   - Icon-only actions need meaningful `contentDescription` (localized, not hardcoded in another language).
   - Decorative icons/graphics use `contentDescription = null` so TalkBack skips them.
   - Expose state: `stateDescription`, `Role.Button/Checkbox/Switch/RadioButton`, `semantics { onClick(...) }`, `toggleable`/`selectable` where applicable. Use `clearAndSetSemantics` only when consolidating a custom row.
   - Sliders must expose value/range/state; switches/checkboxes expose checked state; text fields expose label, error, required state.
   - Provide headings (`semantics { heading() }`), meaningful traversal order, and focus indicators for keyboard/D-pad (M3 1.5 added inset focus rings).
5. **Don't rely on color alone:** pair error/selected/like/running states with icon/shape/text/state description.
6. **Motion accessibility:** support system reduced motion ("Remove animations", animator duration scale 0). Keep static state visible; avoid infinite/decorative motion; see `motion.md`.
7. **Structure & reading order:** visual hierarchy must match composition/traversal order; group related items logically; dialogs/sheets trap focus and restore it on dismiss; back dismisses correctly.
8. **Content clarity:** sentence-case labels, concise errors, error text tied to the field with actionable recovery.
9. **Verify labels in the accessibility tree, not only visually:** an icon-only or wrapped FAB/button must expose a non-empty `contentDescription` or merged text node. A visible text label on screen does not guarantee the accessibility node carries it (focusable wrappers can leave a clickable node with empty text). Dump the tree (`uiautomator dump`) and confirm the primary action's label appears before calling it accessible.

Compose reminders:
```kotlin
Icon(Icons.Default.Delete, contentDescription = "Delete selected files")
Icon(Icons.Default.Check, contentDescription = null) // decorative
Modifier.semantics { stateDescription = if (liked) "Liked" else "Not liked" }
```

## Anti-examples

- IconButton with `contentDescription = null` or untranslated text (old skill had Vietnamese strings in an English UI).
- Visual 36dp stepper buttons without 48dp touch bounds (old `ExpressiveSlider`).
- Fixed-height rows that clip text at fontScale 2.0 or hide trailing switches.
- Only changing color to indicate error/selection.
- Custom rows that lose click semantics or announce only the icon name, not the item + state.
- Auto-dismissing snackbar as the only feedback for an important error; dialogs without a clear dismiss/action.
- Contrast checked only in light theme/dynamic color; outlineVariant used for input border.
- Text fields with placeholder-as-label and no error association.
- Looping animations with no reduced-motion path.

## Verification checklist

- [ ] Every interactive element ≥48dp; TalkBack labels/states complete and localized; accessibility tree dump shows a label for every primary action/FAB.
- [ ] Contrast ≥4.5:1 text / ≥3:1 large text & graphics in light, dark, dynamic ON/OFF, high contrast.
- [ ] fontScale 2.0: no clipped/overlapped content; controls reachable.
- [ ] Focus order logical; dialogs/sheets handle focus/back.
- [ ] Reduced-motion pass keeps all primary tasks usable.
- [ ] States have non-color cues.
