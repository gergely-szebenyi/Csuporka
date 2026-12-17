# End-to-end check on staging

| | |
|---|---|
| ID | `app-staging-check` |
| Area | Mobile app (Compose Multiplatform) |
| Size | S |
| Wave | 8 |
| Depends on | `app-planner-connect`, `app-shopping-connect`, `app-household-connect`, `app-notifications-connect` |
| Unlocks | none |

## Goal
Deploy the finished backend to staging and run every flow on Android and iOS against it, including real sign-in and a real reminder push.

## In scope
- Deploy the current backend to staging with the `infra-vps` script
- Run every flow on Android and iOS against staging: sign-in, recipes, planner, assign and random generation, shopping list, household and invite, account deletion, reminder push
- Fix what only shows up on staging (configuration, TLS, console settings)

## Out of scope
- Store release, signing and listings (excluded)
- New features

## Builds on
- Every connect chunk; the staging environment and deploy script from `infra-vps` (through `app-auth-connect`)

## Provides
- The first working version of Csuporka end to end

## Done when
- Every flow works on both platforms against staging, including a reminder push

## Decisions from the breakdown
- Connect chunks are verified locally; this is the one place every flow runs against staging (decided 2026-12-17)

## Open questions for the deep-dive session
- Production cut-over checklist
- Test accounts and test households on staging
