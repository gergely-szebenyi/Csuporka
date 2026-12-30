# End-to-end check on staging

| | |
|---|---|
| ID | `app-staging-check` |
| Area | Mobile app (Compose Multiplatform) |
| Size | S |
| Wave | 9 |
| Depends on | `infra-vps` |
| Unlocks | none |

## Goal
Deploy the finished backend to staging and run every flow on Android and iOS against it, including real sign-in and a real reminder push.

## In scope
- Deploy the current backend to staging with the `infra-vps` script
- Run every flow on Android and iOS against staging: sign-in, recipes, planner, assign and random generation, shopping list, household and invite, account deletion, reminder push
- First real check of Apple sign-in on Android, which needs the public HTTPS callback
- Fix what only shows up on staging (configuration, TLS, console settings)

## Out of scope
- Store release, signing and listings (excluded)
- New features

## Builds on
- Every connect chunk; the staging environment and deploy script from `infra-vps` (which comes after every connect chunk)

## Provides
- The first working version of Csuporka end to end

## Done when
- Every flow works on both platforms against staging, including a reminder push

## Decisions from the breakdown
- Connect chunks are verified locally; this is the one place every flow runs against staging (decided 2026-12-17)

## Open questions for the deep-dive session
- Production cut-over checklist
- Test accounts and test households on staging

## Notes from `app-auth-ui`
- Sign in with Apple on Android is not built. It needs a change of its own before this chunk: the web flow in the app and its callback in the backend (`app-auth-ui` D2)
- Sign in with Apple on iOS was never tried on a real account: it needs the paid Apple Developer membership, which the user buys only before a release for the iPhone (`app-auth-ui` D11). Without it, check only Google here
- The privacy notice needs an address, and the sign-in screen a link to it, before the first release (`app-auth-ui` D9)

## Notes from `app-notifications-ui`
- Push messages were never tried on an iPhone: they need the same membership and an APNs key (`app-notifications-ui` D12). Without it, check the reminder only on Android
