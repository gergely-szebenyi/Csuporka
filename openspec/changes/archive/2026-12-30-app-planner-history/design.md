# Design

## Context

`app-planner-week` gives the rows, the pure functions in `PlannerWeek.kt` and a repository that already takes `from` and `to`.

## Goals / Non-Goals

**Goals:**
- The coming week keeps working when past days fail.

**Non-Goals:**
- Paging libraries: a list in memory that grows by seven days is enough.

## Decisions

### State (D2, D7, D8)

- `PlannerState` gets `past: List<PlanEntry>`, `pastFrom: LocalDate?` (the oldest shown day), `isLoadingPast` and `hasPastFailed`. `OnEarlierClick` asks for `pastFrom - 7 .. pastFrom - 1`.
- A reload asks for the window first, because it brings today, and then for `pastFrom .. today - 1`. The state changes once, when both are there. A reload cancels a running load of past days.

### From plan to rows (D5, D6)

- `plannerDays` takes the oldest day too, and `PlannerDay` gets `isPast`. The variety and the week breaks work on any list of days.

### Header (D3, D4)

- `PlannerHeader(days, today)` is one composable, placed above the `LazyColumn` or as its first item. The choice is a pure function of the window's height and the text scale.
- The first day on the screen comes from the list state through `derivedStateOf`: the first visible item whose key is a date. The header is recomposed only when that day changes.
- The header never gets lower than it has been in the window. A lower title would move the end of the list, which decides the title, so at the end of the list the two titles would replace each other forever.

### Position (D1)

- The hint is the first item of the list and has a fixed key. `LazyColumn` keeps the first visible item in place by its key, so new days appear right below the hint without any scrolling code.

## Risks / Trade-offs

- [Swiping on the fixed header does not scroll the days] → Accepted; the header is short where it is fixed.
- [Many taps make the reload's range long] → `be-planner` defines the longest range; its chunk file gets a note.
