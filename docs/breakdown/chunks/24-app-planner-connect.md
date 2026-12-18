# App planner connect

| | |
|---|---|
| ID | `app-planner-connect` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 6 |
| Depends on | `app-recipes-connect`, `app-assign-ui`, `be-planner` |
| Unlocks | `app-staging-check` |

## Goal
Real plan data source and mapping; planner history, variety chips, assigning a recipe to consecutive days and random plan generation wired to the backend.

## In scope
- Real plan repository with mapping from contract types
- Planner with history by date range and variety chips wired to the backend (`openspec/specs/contract/api-conventions`, "Lists are returned whole")
- Today and the planning window come from the plan the backend returns, never from the device clock (`openspec/specs/contract/api-conventions`, "The backend's clock decides today")
- Assigning a recipe to consecutive days, including the planning limit
- Random plan generation

## Out of scope
- Recipe data (`app-recipes-connect`)

## Builds on
- `app-recipes-connect`: authenticated pipeline and the real recipe repository for the picker
- `app-assign-ui`: assign flow and random generation button (on top of `app-planner-ui`)
- `be-planner`: plan endpoints

## Provides
- The real planner, the app's home screen

## Done when
- Planner, assign and random generation work against a local backend on Android and iOS, including the planning limit

## Decisions from the breakdown
- Connect chunks add the real data source and map contract types onto the app's domain models. They are verified against a local backend; staging is verified in `app-staging-check` (decided 2026-12-17)
- No offline caching: every screen fetches from the backend and reloads on deliberate refresh

## Open questions for the deep-dive session
- Refresh after assigning (refetch the window vs. apply locally)
- Errors from conflicting assignments by another household member
