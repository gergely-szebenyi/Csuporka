# App recipes connect

| | |
|---|---|
| ID | `app-recipes-connect` |
| Area | Mobile app (Compose Multiplatform) |
| Size | S |
| Wave | 5 |
| Depends on | `app-auth-connect`, `app-recipes-ui`, `be-recipes` |
| Unlocks | `app-planner-connect` |

## Goal
Real recipe data source and mapping; the recipe collection, detail and form wired to the backend.

## In scope
- Real recipe repository with mapping from contract types
- Collection, detail and form wired to the backend
- Handling real failures (validation, not found, network)

## Out of scope
- Recipe picker data for assigning (`app-planner-connect` uses this repository)

## Builds on
- `app-auth-connect`: authenticated HTTP pipeline
- `app-recipes-ui`: screens and repository interface
- `be-recipes`: recipe endpoints

## Provides
- The real recipe repository the planner's recipe picker uses

## Done when
- List, add, view and edit recipes work against a local backend on Android and iOS

## Decisions from the breakdown
- Connect chunks add the real data source and map contract types onto the app's domain models. They are verified against a local backend; staging is verified in `app-staging-check` (decided 2026-12-17)
- No offline caching: every screen fetches from the backend and reloads on deliberate refresh

## Open questions for the deep-dive session
- Reload strategy after a change (refetch vs. apply locally)
