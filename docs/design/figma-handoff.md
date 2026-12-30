# Figma notes: Csuporka

The Figma file `ZB9EzZ2wRAPHZXDgsdxIOK` is the design of the app. This file says how it is built and what to know before changing it. All ids are in `figma-build-state.json` (the ledger); update it after every write. `simplify.html` shows the variants that the user chose from.

Status, 2026-12-30: every screen is in the plain style on a large phone (393 × 852), a small phone (360 × 780) and a tablet (820 × 1180), light and dark.

## The style

- Plain background (`color/bg/paper`). No grid, margin line, shadow, tilt or tape.
- The logo is only on the sign-in. The pot in the bottom bar stays.
- Content stands 24 from both edges; sheets have 22 inside.
- Today differs from the other days only by "ma" and the brand color.
- What is not needed at once is folded or one tap away.

## Pages

| Page | Id | Screens |
|---|---|---|
| 🍯 Design System | `0:1` | Foundations (`Alapok`) and the components by section |
| 1 · Bejelentkezés | `3:2` | 1.1–1.3 |
| 2 · Tervező | `3:3` | 2.1–2.9 |
| 3 · Recept hozzárendelése | `3:4` | 3.1–3.4 |
| 4 · Receptek | `3:5` | 4.1–4.9 |
| 5 · Bevásárlás | `3:6` | 5.1–5.3 |
| 6 · Profil és háztartás | `3:7` | 6.1–6.7 |
| 7 · Értesítések | `3:8` | 7.1–7.5 |
| 🧪 Logó változatok | `43:256` | Logo sketches; the chosen one is `Logo/Pot` `6:34` |

Rows on a feature page: large phone light y 0, captions 872, dark 1052; small phone 2184, 2984, 3164; tablet 4224, 5424, 5644. Columns are 473, 440 and 920 apart. A caption has the same text on all three sizes.

## Frames

- **Phone:** Status Bar, `Screen` (fills), Bottom Nav. Home Indicator, Toast and Scrim are absolute. The forms and 7.1 have no Bottom Nav.
- **Small phone:** the `Small` and `Compact` variants, no Home Indicator.
- **Tablet:** Nav Rail and `Main`, which holds one 600 wide `Pane` or two columns (370 and the rest): planner + shopping list, planner + recipe, recipes + recipe, profile + notifications. In 5.1 and 5.2 the merged list and "Receptek szerint" stand side by side. Sheets are 520 wide cards, dialogs 345.
- To change a screen: change the light large phone, clone the content of its `Screen` into the other sizes, then clone each light frame's layers into its dark frame. Keep the frame ids.

## Components

- The simplified rows are in the section `Egyszerű nézet` `108:440` (`Simple …`).
- Page Title, Section Header, Profile Card, Shopping Item, Empty State, Loading and End Note carry a left padding of 78; on the screens it is overridden to 24.
- Category Option is on no screen now. It is kept for choosing the categories in the form.
- The old look is only in the version history: "Egyszerűsítés előtt" and "A többi képernyő egyszerűsítése előtt".

## Gotchas

1. **TEXT property defaults override the text in every variant.** Always set text properties on the instance with `setProperties()`.
2. **Range text decoration syncs across every node linked to the same TEXT property**. Never use text decoration to differentiate variants that share a TEXT property; use a separate bound rectangle.
3. **`findOne` by name returns the first match depth-first, and a frame wins over its child.** Give layers unique names and filter by type.
4. **A script that throws leaves nothing behind.** The retry is safe; still check the section or page is empty before re-creating.
5. Use `setTextStyleIdAsync` and `setEffectStyleIdAsync`; the sync setters are read-only here.
6. **Rotation sign:** Figma positive = counter-clockwise, so CSS `rotate(-1.2deg)` = Figma `rotation = 1.2`.
7. Icon colors per context are instance overrides (a bound paint on the vectors). Re-tint after an INSTANCE_SWAP.
8. `strokeTopWeight=0` must be assigned raw; binding it would bind to `space/0`.
9. Text decoration lives on text ranges: use `setRangeTextDecoration*` and `getStyledTextSegments`.
10. Descendants of a hidden nested instance may not be returned by `findAll`.
11. `isExposedInstance = true` on nested instances lets screens set their properties from the parent (Toggle in List Row, Avatar in Member and Profile Card, Buttons in Dashed Box, Empty State, Dialog, the Top Bar Action).
12. **Stale bound paints:** a paint bound with `setBoundVariableForPaint` on a black base color sometimes kept rendering black (the stored color is not re-resolved), mostly on overrides inside main components. Use the resolved Light value as the base color. Dark mode still resolves through the binding (verified). If something renders black, re-bind it with the resolved base color.
13. **After swapping a nested instance its layer name can change.** Find it by type (`i.children.find(n=>n.type==='INSTANCE')`), not by name.
14. `resize()` on an auto layout frame resets both axes to FIXED; set `layoutSizingVertical='HUG'` again afterwards when the height should hug.
15. `curl` downloads of `get_screenshot` URLs are denied; use `node.screenshot()` inside `use_figma`, or `get_screenshot` with `enableBase64Response: true` (works for whole pages).
16. **Swapping a filled (multicolor or brand) icon into a Button keeps the slot's old fill overrides**. `btn(...,'google')` rendered the G in ink and the Apple logo ink on black. After swapping to a filled icon call `icon.resetOverrides()`, then tint it to the button label's bound color when it should follow the label (Apple).
17. **An empty auto layout frame does not shrink to its padding** (it stays about 100 tall). Never use an empty frame as a spacer; put the token-bound top padding on the next real container.
18. In one `use_figma` call, several `node.screenshot()` calls on small nodes sometimes return only the last image. Screenshot whole frames, or one node per call, when every image matters. (Pattern that works: clone the frames into a temporary horizontal auto layout frame `tmp shot`, screenshot it once, remove it.)
19. **Cloning a variant inside a component set drops `componentPropertyReferences`** on its layers (the Label / Title / Time links). After `variant.clone()`, copy the references from the source variant layer by layer (`node.componentPropertyReferences = {...}`), or instances show the default text.
20. **Switching a parent instance's variant invalidates nested instance ids** collected earlier with `findAll` (`The node with id "I…;…" does not exist`). Filter the list to the instances you change, check `node.removed`, and wrap `mainComponent` reads in try/catch.
21. A layer that was cloned out of a horizontal parent keeps `layoutGrow = 1`; in a vertical parent that makes it fill the height (the first Nav Rail draft spread its items over 780px). Reset `layoutGrow = 0` after moving layers between axes.
22. After tinting icons inside a frame that is already in Dark mode, or cloning Light layers into it, they keep the Light color. Set the frame's Color mode to Light (`3:1`) and back to Dark (`3:2`).
23. The title font is Baloo 2 SemiBold; only the logo is Fredoka. Load Baloo 2, Fredoka, Nunito (SemiBold, Bold, ExtraBold) and Caveat Bold before any text or mode change.
24. **Icons have different numbers of lines.** After swapping an icon into an instance, tint every vector of it. The lines beyond the component's own icon keep the default ink (the missing Tészta in 2.9 was half red, half ink).
