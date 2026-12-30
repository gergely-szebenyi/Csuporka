# Design

## Context

The planner's data, ViewModel and pure functions stay. The work is in `PlannerScreen.kt`, `PlannerRows.kt` and `VarietyBlock.kt`.

## Goals / Non-Goals

**Goals:**
- The other screens look the same before and after this change.

**Non-Goals:**
- A new state or request: `PlannerState` and `PlannerAction` do not change.

## Decisions

### Side spacing (D8)

- `CsuporkaLayout` gets `pageEdge` (24). `AppPageTitle`, `AppLoading`, `AppEmptyState` and `AppLoadFailed` get `startInset: Dp` with their present value as default.

### Rows (D7, D9)

- `DayRow` stands between two `pageEdge`s; its line has the same width. The day column is 46 wide and aligned to the start. The texts in it still shrink to fit, because the column does not grow with the text.
- `isNewHousehold` leaves `DayRow`. The end note leaves the list; `AppEndNote` stays for the notifications.

### Variety (D1, D2, D3)

- `VarietyBlock` measures the widest name with a `TextMeasurer` and picks six or three columns of equal width.
- The block is shown when any day in the list has a recipe, past days included, so scrolling never hides it.
- `BoxMarkState.Missing` and `box_mark_missing.xml` have no other use and are removed.

### Past days (D4, D5, D6)

- The title row is `AppPageTitle` and the icon button or the spinner in a slot of the same size.
- The list has no item above the days any more, and `LazyColumn` keeps the first visible day in place when older ones are added. The screen therefore scrolls to the start of the list when `pastFrom` moves to an earlier day. The last handled value is saved with the screen, so coming back does not scroll.
- `neverShrinks` also starts again when the block or a note appears or goes.

## Risks / Trade-offs

- [After scrolling back to today, a tap skips the past week that is already loaded] → It stands right below the new one, and the user chose that each tap brings one more week.
- [Two start spacings in the shared components for a while] → The last simplifying change removes the parameter.
