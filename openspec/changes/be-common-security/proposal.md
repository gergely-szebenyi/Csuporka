# Proposal

## Why

Every feature endpoint needs to know who is calling and on which household it acts, and `be-auth` needs a way to issue the tokens it hands out. Until the API is protected, `be-auth` and `be-recipes` cannot start. This is the third of the four `be-common` changes (`be-common-errors` D1).

## What Changes

- Access tokens are `HS256` JWTs with `sub`, `sid`, `iat` and `exp` (15 minutes) (D2). `:common` issues and checks them (D3); the key comes from `ACCESS_TOKEN_KEY`, with a fixed development key in the `local` profile, and the app does not start without a key of at least 256 bits (D4).
- Under `/api`, only sign-in and refresh are public; outside `/api` everything is public; public paths ignore the `Authorization` header (D5). Stateless, no session, no CSRF.
- A request without a usable token gets 401 `UNAUTHENTICATED` as a problem body (D6). A token is usable when its signature and expiry (zero skew) are right, its claims are readable and its user still exists (D7).
- Controllers get the current user's ID, current household ID and session ID through `@AuthenticationPrincipal`; the household is read from the database on every request (D8).
- A failure during the token check is a 500 problem body with no details (D9).
- A test-only probe endpoint `GET /api/probe/me` proves the pipeline; the existing probe tests now send tokens (D10).
- Test helpers: identity fixtures, a movable test clock and real tokens for a given user, with one shared E2E configuration (D11, D12).
- `backend/AGENTS.md`, `backend/README.md` and the chunk file are updated (D13).

## Capabilities

### New Capabilities
- `backend/backend-security`: what only the backend decides about access tokens: their signing and claims, the signing key's configuration, and how a failed or unusable token is answered.

### Modified Capabilities
None.

### Contract requirements

Implements, from `specs/contract/api-auth-tokens`:
- "Only sign-in and refresh are public" (the protection; the endpoints come with `be-auth`)
- "Access tokens travel in the Authorization header" (the backend side)
- "Access tokens last 15 minutes"
- "Access tokens name their session" (the claim; logout comes with `be-auth`)
- "Requests act on the user's current household"
- "Account deletion ends every session" (the access-token half; deletion comes with `be-households`)
- "Logs hold no tokens or personal data" (for the token check)

Implements, from `specs/contract/api-errors`:
- "Error precedence" (step 1, the 401)
- "Unknown routes" (with or without a token)
- "Internal errors reveal no details" (scenario "Failure before the request reaches its endpoint")

Depends on:
- `specs/contract/api-conventions`, "Endpoints outside the API"
- `specs/contract/domain-user`, "Every user belongs to exactly one household"

## Impact

- `gradle/libs.versions.toml`: Spring Security, the OAuth2 resource server and Spring Security's test library.
- `backend/common`: token issuer and decoder, key properties, `CurrentUser`, the household lookup interface, the 401 entry point; test fixtures gain the test clock and the token helper.
- `backend/identity`: the household lookup implementation and test fixtures for users and households.
- `backend/app`: the filter chain, `ACCESS_TOKEN_KEY` in `application.yaml`, the development key in `application-local.yaml`; tests move to one shared E2E annotation and send tokens.
- Servers must set `ACCESS_TOKEN_KEY`. The CI image job uses the `local` profile and needs nothing new.
- No contract change, no migration, no production endpoint.
