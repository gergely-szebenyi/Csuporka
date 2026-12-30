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
Home screen: 7-day view with today highlighted at the top, indefinite backwards scrolling, one-week-ahead limit, assigned recipe or empty state per day, variety chips for the displayed 7 days, pull-to-refresh.

## Split
Two OpenSpec changes, in this order (D1 in `openspec/changes/app-planner-week/decisions.md`):
1. `app-planner-week`: the seven days from today, the variety block, opening a planned recipe. It shows a sample week from memory until `app-planner-connect`.
2. `app-planner-history`: scrolling back to past days, with the Earlier Hint and a variety block that follows the shown days.

## In scope
- Home screen: 7 days displayed, today highlighted at the top
- Indefinite backwards scrolling (history by date range, `openspec/specs/contract/api-conventions`, "Lists are returned whole")
- Today and the planning window come from the plan the backend returns, never from the device clock (`openspec/specs/contract/api-conventions`, "The backend's clock decides today")
- Forward limit: one week ahead of today
- Per day: assigned recipe or empty state
- Variety chips above the planner reflecting the displayed 7 days, check/cross
- Deliberate refresh (pull-to-refresh)
- Design components only the planner uses, from the Figma file's Design System page (`app-design-system` D2, D4): Day Row, Today Row, Week Break, Earlier Hint, Variety Chip and Variety Block; `app-assign-ui` reuses them

## Out of scope
- Assigning recipes (`app-assign-ui`)
- Real data source (`app-planner-connect`)

## Builds on
- Chips and day cards from `app-design-system`; core domain models from `app-scaffolding`

## Provides
- Planner screen and day-selection entry point for `app-assign-ui`
- Plan repository interface `app-planner-connect` implements

## Done when
- Back-scroll, forward limit and chip updates work with test doubles on both platforms

## Decisions from the breakdown
- No offline caching; data refetched on refresh
- Chips track the currently displayed 7-day window
- UI chunks build screens, ViewModels and the feature's repository interface on the app's domain models, tested with test doubles. There is no fake API layer (decided 2026-12-17)

## Open questions for the deep-dive session
- Exact meaning of 'today at the top' with backwards scrolling (scroll direction)
- Interaction with a day that already has a meal (replace/remove? not in brief)
- Chip computation location (client vs. server)
