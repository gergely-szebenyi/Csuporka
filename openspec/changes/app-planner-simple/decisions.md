# Decisions: app-planner-simple

Chunk: app-planner-ui
D1, D2 and D4 follow the variant that the user chose on 2026-12-30 (Tervező 7 in `docs/design/simplify.html`) and its Figma screens. The others were chosen by the agent on 2026-12-30 at the user's standing request: no decision interview, the recommended options, to be corrected later if needed. Accepted by the user on 2026-12-30.

## Summary

The planner gets its simplified layout: the content stands at the edge of the page, the variety is a row of six icons, and a small clock icon beside the title brings the past days. What the planner loads and when does not change.

## Decisions

### D1: The variety

- **Question**: How are the six categories shown?
- **Decision**: As six icons in a row with their names below, under the heading "Változatosság". A missing one is rust and stands in a dashed ring.
- **Alternatives**: Icons without names; one sentence that names what is missing.
- **Why**: Chosen by the user.
- **Depends on**: none

### D2: The variety while nothing is planned

- **Question**: What does a new household see?
- **Decision**: No variety block while none of the shown days has a recipe. When past days are shown and only the seven days on the screen are empty, the block stays and marks nothing as missing.
- **Alternatives**: Always showing six unmarked icons; hiding the block for every empty week while scrolling.
- **Why**: Figma 2.3. A block that comes and goes while scrolling would move the days.
- **Depends on**: D1

### D3: Large text

- **Question**: Six names do not fit in a row with a large system text. What then?
- **Decision**: The icons stand three in a row, in two rows, as soon as one name does not fit in a sixth of the width.
- **Alternatives**: Shrinking the names; cutting them off.
- **Why**: Text follows the system size with no limit (`app-design-system`).
- **Depends on**: D1

### D4: The way to past days

- **Question**: What opens the past days?
- **Decision**: A clock icon at the end of the title row replaces "↑ korábbi napok". Each tap adds seven more days and scrolls to them, wherever the list was. Scrolling down leads back to today.
- **Alternatives**: The icon only for the first week, then a button in the list; an icon that jumps back to today.
- **Why**: Chosen by the user; the captions of Figma 2.1 and 2.2.
- **Depends on**: none

### D5: Loading and failing past days

- **Question**: Figma does not draw these states. Where do they appear without the old button?
- **Decision**: While the days load, a spinner stands in the icon's place and a screen reader says "Betöltjük a korábbi napokat…". After a failure the icon is back, and "Nem sikerült betölteni a korábbi napokat." stands below the title in the same note as a failed refresh. When both failed, only the note about the refresh is shown.
- **Alternatives**: A toast; a line of text at the top of the list.
- **Why**: The answer appears where the user tapped, and the days do not move while loading.
- **Depends on**: D4

### D6: Before the first plan

- **Question**: Is the icon there while the first load runs or has failed?
- **Decision**: No.
- **Alternatives**: A disabled icon.
- **Why**: Figma 2.5 and 2.6. Without the plan's today there is nothing to count back from.
- **Depends on**: D4

### D7: The end note

- **Question**: Does "egy hétre előre lehet tervezni" stay below the days?
- **Decision**: No.
- **Alternatives**: Keeping it.
- **Why**: Figma 2.1 no longer has it; only what is necessary stays.
- **Depends on**: none

### D8: The side spacing of shared components

- **Question**: The titles, the loading and the failure state stand 78 from the edge on every screen. The planner needs 24, and the other screens get it in their own changes. How do both work until then?
- **Decision**: The shared components take the start spacing as a parameter whose default is today's value. The planner passes the new `pageEdge` of 24. The last simplifying change makes 24 the only value and removes the parameter.
- **Alternatives**: Switching every screen at once; a second set of components.
- **Why**: Every step leaves an app in which each screen is consistent in itself.
- **Depends on**: none

### D9: New household

- **Question**: Is "Recept hozzáadása" still in honey when nothing is planned?
- **Decision**: No, it is faint as on any other day.
- **Alternatives**: Keeping the color.
- **Why**: Figma 2.3.
- **Depends on**: none

## Facts

- Figma, looked at on 2026-12-30: 2.1 `23:248`, 2.2 `25:402`, 2.3 `25:648`, 2.4 `25:845`, 2.5 `25:1053`, 2.6 `25:1125`; tablet 2.1 `60:5094`. Captions: 2.1 `23:450`, 2.2 `25:645`, 2.3 `25:842`.
- Measures of 2.1: sides 24, day column 46, icon 26, gap 11, row 56 with its line, ring 38 around an icon of 24, six columns of equal width, icon button 44.
- "Korábbi napok" now has the size of "Ez a hét" (Display/Hero).
- `app-planner-history` D1–D9 stay valid except for the button of D1 and the place of the messages of D7.

## Out of scope

- The other screens: the next simplifying changes. The shopping list beside the planner on tablets changes with the shopping list.
- Adding a recipe on an empty day, and deleting it (Figma 2.8, 2.9): `app-assign-ui`.
- The setting that hides the missing categories, from an earlier variant.

## Deferred

None
