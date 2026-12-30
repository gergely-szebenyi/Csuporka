# App weekly planner UI

| | |
|---|---|
| ID | `app-planner-ui` |
| Area | Mobile app (Compose Multiplatform) |
| Size | L |
| Wave | 3 |
| Depends on | `app-design-system` |
| Unlocks | `app-assign-ui` |

## Goal
Home screen: 7-day view with today highlighted at the top, past days without a limit, one-week-ahead limit, assigned recipe or empty state per day, the variety icons for the displayed 7 days, pull-to-refresh.

## Split
Two OpenSpec changes, in this order (`app-planner-week` D1), and `app-planner-simple`, which gave the screen its present look:
1. `app-planner-week`: the seven days from today, the variety block, opening a planned recipe. It shows a sample week from memory until `app-planner-connect`.
2. `app-planner-history`: past days from the clock icon beside the title, and a variety block that follows the shown days.

## In scope
- Home screen: 7 days displayed, today highlighted at the top
- Past days without a limit, seven at a time (history by date range, `openspec/specs/contract/api-conventions`, "Lists are returned whole")
- Today and the planning window come from the plan the backend returns, never from the device clock (`openspec/specs/contract/api-conventions`, "The backend's clock decides today")
- Forward limit: one week ahead of today
- Per day: assigned recipe or empty state
- Variety icons above the days for the displayed 7 days; a missing category is red in a dashed circle
- Deliberate refresh (pull-to-refresh)
- The day rows and the variety block, which `app-assign-ui` reuses

## Out of scope
- Assigning recipes (`app-assign-ui`)
- Real data source (`app-planner-connect`)

## Builds on
- Components from `app-design-system`; core domain models from `app-scaffolding`

## Provides
- Planner screen and day-selection entry point for `app-assign-ui`
- Plan repository interface `app-planner-connect` implements

## Done when
- Past days, the forward limit and the variety icons work with test doubles on both platforms

## Decisions from the breakdown
- No offline caching; data refetched on refresh
- The variety icons follow the displayed 7-day window
- UI chunks build screens, ViewModels and the feature's repository interface on the app's domain models, tested with test doubles. There is no fake API layer (decided 2026-12-17)

## Open questions for the deep-dive session
- Interaction with a day that already has a meal (replace/remove? not in brief)
