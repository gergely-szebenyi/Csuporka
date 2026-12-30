# App household connect

| | |
|---|---|
| ID | `app-household-connect` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 7 |
| Depends on | `app-auth-connect`, `app-household-ui`, `be-households` |
| Unlocks | `infra-vps` |

## Goal
Real household and account data sources; profile info, household creation, QR invite, join with merge and account deletion wired to the backend.

## In scope
- Real household and account repositories with mapping from contract types
- Profile info, household creation, invite QR, join with merge
- Account deletion, ending in a logged-out app

## Out of scope
- Leaving a household (excluded)

## Builds on
- `app-auth-connect`: authenticated HTTP pipeline
- `app-household-ui`: screens and repository interfaces
- `be-households`: household, invite and account endpoints

## Provides
- The real Profile tab and household lifecycle

## Done when
- Create, invite, join and account deletion work against a local backend on Android and iOS

## Decisions from the breakdown
- Connect chunks add the real data source and map contract types onto the app's domain models. They are verified against a local backend; staging is verified in `app-staging-check` (decided 2026-12-17)
- No offline caching: every screen fetches from the backend and reloads on deliberate refresh

## Open questions for the deep-dive session
- What the app reloads after joining a household
- Invite errors the user sees: the app knows only an unknown invite, because invites do not expire (`app-household-ui` D6, D7)

## Notes from `app-household-ui`
- Implement `ProfileRepository` and `HouseholdRepository`, and delete `InMemoryAccountRepository`
