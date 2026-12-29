# Proposal

## Why

Every endpoint except sign-in and refresh needs an access token, but nothing hands one out yet. Until it does, the app cannot use the recipe endpoints or any later one.

## What Changes

- Three endpoints, as the contract's `AuthPaths` describes them: sign-in, refresh and logout.
- Google and Apple ID tokens are checked against the provider's published keys, Csuporka's client IDs and the sign-in's nonce (D2, D3, D5).
- The first sign-in creates the user with a personal household (D6).
- Sessions and hashed, rotating refresh tokens are stored in schema `identity`; a daily job deletes expired sessions (D7–D10).
- Two new required configuration values: the accepted Google and Apple client IDs (D4).

The profile endpoint of the chunk moves to a second change, `be-profile` (D1).

## Capabilities

### New Capabilities
- `backend/backend-auth`: what only the backend decides about signing in: which provider tokens it accepts, how accounts are created, and what it keeps about sessions.

### Modified Capabilities

None.

### Contract requirements

Implements (backend side):
- `specs/contract/api-auth-tokens`: "Refresh tokens travel in the body", "Refresh rotates the refresh token", "A refresh token works only once", "Each device has its own session", "Logout ends the current session", "Access tokens name their session", "Reusing a rotated refresh token ends its session", "Sign-in and refresh answer 200", "Sign-in is bound to a nonce", "Logs hold no tokens or personal data"
- `specs/contract/domain-user`: "Users are identified by sign-in provider", "Every user belongs to exactly one household" (new users)
- `specs/contract/contract-validation`: "Both sides check requests with the contract's validators" (backend side, auth)

Depends on:
- `specs/contract/api-auth-tokens`: "Only sign-in and refresh are public", "Access tokens last 15 minutes"
- `specs/contract/api-errors`: the codes `INVALID_PROVIDER_TOKEN` and `INVALID_REFRESH_TOKEN`, "Error precedence"

Prepares: `specs/contract/api-auth-tokens`, "Account deletion ends every session" (completed in `be-households`).

## Impact

- `:identity` gains endpoints, a service and one migration; `:common` gains one exception.
- Servers must set `GOOGLE_CLIENT_IDS` and `APPLE_CLIENT_IDS`, or the backend does not start.
- The backend makes its first outgoing HTTPS calls, to Google and Apple.
- No contract change and no new library.
