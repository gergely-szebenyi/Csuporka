# App sign-in connect

| | |
|---|---|
| ID | `app-auth-connect` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 4 |
| Depends on | `app-auth-ui`, `app-api-client`, `be-auth` |
| Unlocks | `app-household-connect`, `app-notifications-connect`, `app-recipes-connect`, `app-shopping-connect` |

## Goal
Real sign-in on the contract types: exchange the provider ID token for JWTs, store tokens securely, attach and refresh them on every request, log out, and gate navigation on the session.

## In scope
- Real auth repository: provider ID token → JWT pair
- Secure token storage (Keystore/Keychain)
- Authenticated HTTP pipeline: attach the access token, one refresh at a time after a 401 `UNAUTHENTICATED`, sign-in screen only after `INVALID_REFRESH_TOKEN` (`openspec/specs/contract/api-auth-tokens`)
- Logout
- Session-gated navigation

## Out of scope
- Verifying Apple sign-in on Android (`app-staging-check`)
- Feature data sources (the other `app-*-connect` chunks)

## Builds on
- `app-auth-ui`: screens, ID tokens and the repository interface
- `app-api-client`: HTTP pipeline
- `be-auth`: sign-in, refresh and logout endpoints

## Provides
- The authenticated session and HTTP pipeline every other connect chunk needs

## Done when
- Google sign-in on Android and iOS, refresh on expiry and logout work against a local backend; Apple sign-in on iOS too, once the user has the Apple Developer membership (`app-auth-ui` D11)

## Decisions from the breakdown
- Verified against a local backend, because `infra-vps` comes at the very end. Apple sign-in on Android is a web flow that needs a public HTTPS callback, so it is verified in `app-staging-check` (decided 2026-12-28, replaces the 2026-12-17 decision to verify on staging)
- Tokens: 15-min access, 30-day refresh
- Connect chunks add the real data source and map contract types onto the app's domain models. They are verified against a local backend; staging is verified in `app-staging-check` (decided 2026-12-17)
- No offline caching: every screen fetches from the backend and reloads on deliberate refresh

## Open questions for the deep-dive session
- Secure storage library
- ~~Refresh concurrency details~~ Answered: `openspec/specs/contract/api-auth-tokens`, "The app runs one refresh at a time"
- What the user sees when the session expires
- Where the app starts when the session cannot be refreshed because the backend is unreachable

## Notes from `api-conventions`
- The `kmp-data-layer` skill's Ktor `Auth` bearer plugin refreshes on any 401: the pipeline must start a refresh only for `UNAUTHENTICATED` and never for sign-in or refresh requests (`openspec/specs/contract/api-auth-tokens`, "The app refreshes once after a 401")

## Notes from the bootcamp review (2026-12-28)
Reference only, not decisions.
- Example of a session-gated back stack, and of clearing in-memory data and dropping late responses on logout: `SessionManager`, `SessionState`, `SessionGate` and `AppViewModel` in https://github.com/philipplackner/cardigan-mobile/tree/11-auth-boardlist-boardview-ui, and `InMemoryBoardRepository`. Real token storage and refresh are not built on that branch

## Notes from `be-auth`
- `backend/app/src/main/resources/application-local.yaml` has a placeholder for the Google client IDs: replace it with the real ones, or every Google sign-in is 401 `INVALID_PROVIDER_TOKEN`
- This chunk tries the first real Google and Apple tokens; the backend's tests sign their own

## Notes from `be-profile`
- `SignInRequestDto.name` is the name Apple gave at this sign-in, otherwise `null`; always `null` for Google

## Notes from `app-auth-ui`
- Replace `InMemoryAuthRepository`. Start with `SessionState.RESTORING`; `SessionGate` does the rest
- Keep `ProviderToken.name` in the secure storage until a sign-in request succeeds: Apple does not give it again
- The in-memory repositories of the features keep their data after a sign-out; they go away with their connect chunks
