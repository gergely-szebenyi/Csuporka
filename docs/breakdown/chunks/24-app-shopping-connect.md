# App shopping list connect

| | |
|---|---|
| ID | `app-shopping-connect` |
| Area | Mobile app (Compose Multiplatform) |
| Size | S |
| Wave | 6 |
| Depends on | `app-auth-connect`, `app-shopping-ui`, `be-shopping` |
| Unlocks | `infra-vps` |

## Goal
Real shopping list data source and mapping; generation, regeneration, manual items and check-off wired to the backend.

## In scope
- Real shopping list repository with mapping from contract types
- Generation and regeneration wired to the backend
- Manual items and check-off

## Out of scope
- Generation rules (`be-shopping`)

## Builds on
- `app-auth-connect`: authenticated HTTP pipeline
- `app-shopping-ui`: screen and repository interface
- `be-shopping`: shopping list endpoints

## Provides
- The real Shopping tab

## Done when
- Shopping list flows work against a local backend on Android and iOS

## Decisions from the breakdown
- Connect chunks add the real data source and map contract types onto the app's domain models. They are verified against a local backend; staging is verified in `app-staging-check` (decided 2026-12-17)
- No offline caching: every screen fetches from the backend and reloads on deliberate refresh

## Open questions for the deep-dive session
None. The app shows a check mark before it is saved (D5 in `openspec/changes/app-shopping-ui/decisions.md`).
