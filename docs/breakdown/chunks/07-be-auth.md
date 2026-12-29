# Backend sign-in & tokens

| | |
|---|---|
| ID | `be-auth` |
| Area | Backend (Spring Boot) |
| Size | M |
| Wave | 3 |
| Depends on | `be-common` |
| Unlocks | `app-auth-connect`, `be-households` |

## Goal
Google and Apple ID-token verification, user and personal household creation on first sign-in, issuing JWT access (15 min) and rotating refresh tokens (30 days), logout/revocation, profile read.

## In scope
- Verify Google and Apple ID tokens
- Create the user and their personal household on first sign-in (registration); sign in existing users
- Issue JWT access tokens (15 min) and refresh tokens (30 days) with rotation and server-side storage
- Logout = refresh token revocation
- Profile read endpoint

## Out of scope
- Email verification, forgot password, other providers (excluded)
- JWT verification, current-user principal, users and households tables (`be-common`)
- Household create/join/invite (`be-households`)
- Account deletion (`be-households`)
- Rate limiting: not in v1 (`backend/AGENTS.md` §5, `api-conventions` D30)

## Builds on
- `be-common`: users and households tables, JWT verification and principal, error handling, test helpers
- Contract auth types

## Provides
- Sign-in, refresh and logout endpoints for `app-auth-connect`
- Refresh token storage that account deletion in `be-households` revokes

## Done when
- Integration tests: register/login with Google and Apple tokens (mocked verification), refresh rotation, reuse detection/expiry, logout

## Decisions from the breakdown
- Custom JWT auth on the backend, not Supabase Auth
- Only Google and Apple; register, login, logout only
- Every user belongs to exactly one household (a personal one when solo), created at first sign-in
- Users table and JWT verification live in `be-common`, so this chunk runs in parallel with `be-recipes` (decided 2026-12-17)

## Changes
1. `be-auth`: sign-in, refresh, logout, sessions
2. `be-profile`: the user's name and email for the Profile screen, their types in `contract/` and the profile endpoint

## Open questions for the deep-dive session
- ~~Google/Apple developer console setup (client IDs, Apple Services ID, keys) and who owns it~~ Answered: the user does it, before native sign-in is tried on a device in `app-auth-ui` (`be-auth`, Deferred)
- ~~Signing key management and rotation~~ Answered: `be-common-security` D4; no rotation in v1
- ~~Refresh token storage (hashed)~~ Answered: `be-auth` D7, D8; ~~reuse-detection policy~~ Answered: reuse of a rotated token ends its session (`openspec/specs/contract/api-auth-tokens`, "Reusing a rotated refresh token ends its session")
- ~~Apple: handling of hidden email / name only on first sign-in~~ Answered: the relay address is stored like any other; the app sends the name with the sign-in request (`be-profile` D3, D4, D6)
- ~~Multiple devices per user~~ Answered: one session per device; logout ends the current one, account deletion ends all (`openspec/specs/contract/api-auth-tokens`, "Each device has its own session")
- Provider token verification checks signature, issuer, audience (Csuporka's client IDs), expiry and a nonce that the app creates for each sign-in and sends with the sign-in request, so that an ID token taken from another sign-in cannot be replayed; at least one test signs tokens with a test key instead of mocking the verifier
- If Sign in with Apple ships on Android (decided in `app-auth-ui`), its web-flow callback is its own backend change, and the callback must hand the result only to the Csuporka app (a verified App Link or an intent with an explicit package, never a bare custom scheme)
- ~~Whether a scheduled job deletes ended and expired sessions, and how often~~ Answered: ended ones at once, expired ones daily (`be-auth` D7, D10)

## Notes from `api-conventions`
- Rotated refresh tokens are kept with their session until it ends, not deleted (overrides the `spring-security` skill), so that reuse can be recognized (`openspec/specs/contract/api-auth-tokens`)
- Logout identifies the session from the access token, so the access token carries a session ID; the claim design stays with `be-common` (`openspec/specs/contract/api-auth-tokens`, "Access tokens name their session")
- The check that a refresh token is current, and its rotation, are one atomic step in Postgres (a conditional update or a row lock), together with the session's state. The tests for "Two refreshes with the same token at once" and "Logout while a refresh is running" send the requests concurrently against the Testcontainers Postgres, with all started before any finishes; sending them one after the other does not count
- Sign-in and refresh ignore the `Authorization` header (`openspec/specs/contract/api-auth-tokens`, "Only sign-in and refresh are public"): the skill's resource-server setup rejects an expired bearer token even on `permitAll` routes, so the bearer token resolver must skip these two endpoints

## Notes from `contract-auth-recipe-api`
- The sign-in, refresh and logout types and paths are in `contract/` (`.auth`): `SignInRequestDto` (provider, ID token, nonce), `RefreshRequestDto`, `TokenPairDto`, `AuthPaths`; sign-in and refresh answer 200. The controllers call `validateSignIn` and `validateRefresh` and answer their field errors with 400 `VALIDATION_FAILED`
- The app sends the raw nonce; the provider token's nonce must equal its SHA-256 as lowercase hex, else 401 `INVALID_PROVIDER_TOKEN`. Test against the vector in `openspec/specs/contract/api-auth-tokens`, "Sign-in is bound to a nonce"
- The profile read endpoint, and whether a name or an email is stored, are settled here; this chunk adds their types and path to `contract/` in its own change, following `contract/AGENTS.md` §4

## Notes from the bootcamp review (2026-12-28)
Reference only, not decisions.
- Ending the session when a rotated refresh token is reused must be committed although the request fails: an exception thrown inside the transaction would roll it back. The bootcamp's `AuthService.refresh` returns a rejected result, and the controller throws after the transaction has ended
- Example of rotation with a conditional update, hashed tokens and a cleanup job: the `user` module in https://github.com/philipplackner/cardigan-backend/tree/11-labels-boards-auth. Its password, email, rate limit and cookie parts do not apply, and its logout finds the session from the refresh token, ours from the access token
