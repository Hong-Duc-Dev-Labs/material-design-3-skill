# Creativity References

Load these files only for **new primary screens or redesigns** (not for audits, small component fixes, or one-line corrections). Keep reading targeted: the workflow is short, and the expressive-level table is quantitative so a text-only model can apply it consistently.

| File | Load when | What it gives you |
|---|---|---|
| [design-workflow.md](design-workflow.md) | Starting a new screen/app or redesigning an existing primary screen | Required brief facts, 3 genuinely distinct layout options, selection and rejection rationale, small-fix scoping |
| [expressive-levels.md](expressive-levels.md) | Choosing visual emphasis or motion intensity | 4 measurable internal expressive levels (L1–L4) with structural parameters and M3 Expressive motion rules |

## Non-negotiables

1. **Brief before layout.** Record target user, primary action, priority content, and constraints first.
2. **Three real options.** Options must differ in hierarchy or interaction model. Swapping color, font, or corner radius does not count.
3. **One selected option with reasons.** Record why the other two were rejected.
4. **Measurable expression.** Pick an expressive level and apply its numeric constraints (hero proportion, density, shape/type contrast, surface separation, motion tier) instead of vague aesthetic adjectives.
5. **Small fixes are scoped.** For a named component/region fix, validate only the affected part; do not run the full 3-layout workflow or rewrite the app shell.
6. **Motion follows physics.** Spatial springs for position/size/shape; effects springs for color/alpha/elevation; no bounce on color or alpha; reduced motion and static-frame equivalence are mandatory. See the motion rules in [expressive-levels.md](expressive-levels.md) and [motion.md](../foundations/motion.md).

## Related

- [selection-guide.md](../components/selection-guide.md) — component lookup by task
- [patterns/README.md](../patterns/README.md) — one domain pattern file per product type
- [api-compatibility.md](../platforms/api-compatibility.md) — version tiers and motion fallbacks
