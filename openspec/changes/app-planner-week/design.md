# Design

## Context

`PlannerPlaceholderScreen` fills the Tervező tab. `.recipes` has the pattern to follow: repository interface, in-memory repository, ViewModel, Root and Screen. Behavior is in the spec of this change.

## Goals / Non-Goals

**Goals:**
- `app-planner-history` adds past days without rebuilding the rows.
- `app-assign-ui` reuses the rows and the day a tap belongs to.

**Non-Goals:**
- Guessing the shape of the contract's plan types.

## Decisions

### Data (D3-D5)

- `.domain.plan` gets `Plan(today: LocalDate, entries: List<PlanEntry>)`.
- `PlanRepository.getPlan(from: LocalDate? = null, to: LocalDate? = null): Result<Plan, DataError>` lives in `.planner`, as `RecipeRepository` lives in `.recipes`. `InMemoryPlanRepository` takes a `Clock`, so tests set the day.
- The sample plan takes its recipes from `RecipeRepository`, so a deleted recipe also leaves the plan.

### From plan to rows (D9-D13)

- Pure functions turn a `Plan` into what the screen shows: `plannerDays(plan)` gives seven `PlannerDay(date, recipe, isContinued)`, `variety(days)` a state per category. They are plain Kotlin and tested without Compose.
- The week break is not a row type of its own: it is drawn before a Monday that is not the first day.
- Date texts come from string resources (month and weekday names as string arrays), not from the platform's formatter, so both platforms give the same Hungarian text.

### Screen

- `PlannerRoot` / `PlannerScreen(state, onAction, onRecipeClick)` in a `LazyColumn` with dates as keys, inside `AppPage` with the brand top bar and `AppPullToRefresh`.
- `DayRow`, `TodayRow`, `WeekBreak`, `VarietyBlock` and `VarietyChip` are in `.planner`, not in `.designsystem`: only the planner uses them. `VarietyBlock` uses `AppBoxMark`.
- `RecipeLoadFailed` is what the failed state needs, with another title. It moves to `.designsystem.component` under a general name, with its texts.

### Opening a recipe (D6, D7)

- `plannerGraph` gets the `NavHostController` and adds `recipesScreens`. The details' "back to the list" leaves the details screen when the collection is not on the back stack.

## Risks / Trade-offs

- [The same recipe routes exist in two tabs' graphs] → Each tab has its own back stack; a navigation test opens a recipe from both.
- [Rotated sticky note on Android: `csuporkaShadow` has a known hard edge] → Look at it on the emulator; note it, and do not solve the shadow here.
- [The day changes while the app is open] → The next load brings the new today; nothing counts days in between.
