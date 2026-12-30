# Decisions: be-auth

Chunk: be-auth
Chosen by the agent on 2026-12-29 at the user's request: the user asked to skip decision interviews and take the recommended options, to be corrected later if needed. Accepted by the user on 2026-12-30, all together, after a summary of the most visible ones.

## Summary

This change adds the three auth endpoints the contract already describes: sign-in with a Google or Apple ID token, refresh and logout. The first sign-in creates the user and their personal household. Sessions and hashed refresh tokens are stored in the `:identity` module. The profile endpoint, with the user's name and email, is a separate change that follows.

## Decisions

### D1: Scope

- **Question**: Is the chunk one change or several?
- **Decision**: Two. `be-auth` (this change): sign-in, refresh, logout, cleanup of expired sessions. `be-profile` (next): what the Profile screen shows about the user.
- **Alternatives**: one change for the whole chunk.
- **Why**: chosen by the agent at the user's request, who prefers small changes. The Profile screen shows a name and an email, which needs a contract change and reverses the "no personal data" requirement of `backend-identity`; sign-in needs neither.
- **Depends on**: none

### D2: Checking provider tokens

- **Question**: What verifies a Google or Apple ID token?
- **Decision**: Spring Security's `NimbusJwtDecoder`, already on the classpath, once per provider, with the provider's published keys. RS256 only.
- **Alternatives**: Google's API client library (Google only, a new dependency); calling Google's `tokeninfo` endpoint (Google recommends it for debugging only).
- **Why**: chosen by the agent at the user's request. Both providers issue ordinary signed JWTs, so one piece of code checks both.
- **Depends on**: none

### D3: What must match

- **Question**: Which claims are checked?
- **Decision**: Signature; issuer (`https://accounts.google.com` or `accounts.google.com`; `https://appleid.apple.com`); audience, which must contain one of Csuporka's configured client IDs for that provider; expiry, which must be present, with 60 seconds of tolerance; a non-empty subject; the nonce, as `api-auth-tokens` "Sign-in is bound to a nonce" defines. Any failure gives the same 401 `INVALID_PROVIDER_TOKEN`.
- **Alternatives**: no tolerance on expiry.
- **Why**: chosen by the agent at the user's request. The provider's clock and ours can differ, unlike with our own access tokens.
- **Depends on**: D2

### D4: Client IDs

- **Question**: How are the accepted client IDs configured?
- **Decision**: `csuporka.auth.google-client-ids` and `csuporka.auth.apple-client-ids`, comma-separated lists read from `GOOGLE_CLIENT_IDS` and `APPLE_CLIENT_IDS`, with no default; an empty list stops the app at startup. They are not secrets. The `local` profile sets Apple's to the iOS bundle ID `com.prekogdevs.csuporka`, and Google's to a placeholder until the Google Cloud project exists.
- **Alternatives**: one ID per provider (Android and iOS can have different ones); an optional value that turns the provider off.
- **Why**: chosen by the agent at the user's request. It follows `ACCESS_TOKEN_KEY`.
- **Depends on**: D3

### D5: Provider keys

- **Question**: How are the provider's keys fetched, and what happens when that fails?
- **Decision**: Fetched on demand and cached for 5 minutes, fetched again when a token names an unknown key, with a limit on how often; 2 seconds to connect and 5 to read. When the keys cannot be fetched, sign-in answers 500 `INTERNAL_ERROR` and logs an error.
- **Alternatives**: 401 `INVALID_PROVIDER_TOKEN` (says the token is bad when it was never checked); a new 503 code (a contract change the app would treat the same way).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D2

### D6: First sign-in

- **Question**: What happens when two first sign-ins of the same person arrive at once?
- **Decision**: User, personal household and session are created in one transaction. The unique provider identity makes the loser fail and roll back; it is retried once and signs in to the account the winner created. Each gets its own session.
- **Alternatives**: a database lock on the identity.
- **Why**: chosen by the agent at the user's request. The unique constraint already exists.
- **Depends on**: none

### D7: Sessions and refresh tokens

- **Question**: How are they stored?
- **Decision**: Two tables in schema `identity`: `sessions` (user, created time, expiry of the current refresh token) and `refresh_tokens` (hash, session, created time, rotated time). Rotated tokens stay as long as the session. Ending a session deletes its row, and its tokens and a deleted user's sessions go with it by `ON DELETE CASCADE`.
- **Alternatives**: marking a session as ended and keeping it.
- **Why**: chosen by the agent at the user's request. An ended session's tokens and unknown tokens get the same answer, so nothing needs the ended row.
- **Depends on**: none

### D8: Form of the refresh token

- **Question**: What is a refresh token, and what is stored of it?
- **Decision**: 32 bytes from a secure random generator, sent as unpadded Base64url (43 characters). Only its SHA-256 is stored.
- **Alternatives**: a signed JWT; a slow password hash (pointless for a random value of this size).
- **Why**: chosen by the agent at the user's request, from `backend/AGENTS.md` §5
- **Depends on**: D7

### D9: Refreshes and logouts at the same time

- **Question**: What makes rotation atomic?
- **Decision**: A refresh first locks the session's row (`SELECT ... FOR UPDATE`), then reads the token's state. A rotated token deletes the session, and that deletion is committed although the answer is 401. Logout deletes the same row, so it waits for a running refresh.
- **Alternatives**: a conditional update of the token row.
- **Why**: chosen by the agent at the user's request. Refresh, reuse and logout all meet at one row, as in `be-recipes` D7.
- **Depends on**: D7

### D10: Expired sessions

- **Question**: Does a scheduled job delete them, and how often (chunk open question)?
- **Decision**: Yes, once a day at 03:00 UTC. Ended sessions need no job (D7).
- **Alternatives**: never delete; delete during sign-in.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D7

### D11: Place in the code

- **Question**: Where does it live?
- **Decision**: In `:identity`, which gets its `api` package. `:common` gains one exception for the two 401 codes.
- **Alternatives**: a new `:auth` module.
- **Why**: settled by `be-common-users` D2; the exception is chosen by the agent at the user's request
- **Depends on**: none

### D12: Tests

- **Question**: What is tested, and at which level?
- **Decision**: Tokens are signed with a test key and go through the real checks; only the source of the provider's keys is replaced, so no test reaches Google or Apple. The key download is tested against a small local HTTP server. Races run on the Testcontainers Postgres with requests that really overlap. End-to-end tests cover the three endpoints.
- **Alternatives**: a mocked verifier.
- **Why**: chosen by the agent at the user's request, from the chunk's notes and `backend/AGENTS.md` §7
- **Depends on**: D2, D9

### D13: Learning notes

- **Question**: Where do the new concepts of this change go?
- **Decision**: Into `docs/concepts.md`, under Wave 3.
- **Alternatives**: none offered
- **Why**: the user asked on 2026-12-29 to have new topics collected while the app is built
- **Depends on**: none

## Facts

- Paths, bodies and validators exist: `contract/src/commonMain/kotlin/com/prekogdevs/csuporka/contract/auth/`. The contract does not change.
- `AccessTokenIssuer.issue(userId, sessionId)` and `CurrentUser.sessionId` exist: `backend/common/src/main/kotlin/com/prekogdevs/csuporka/backend/common/security/`.
- Sign-in and refresh are already public and ignore the `Authorization` header: `PublicApiPaths`, `ApiBearerTokenResolver`.
- Both codes have their texts in `ErrorCatalog`; client errors are not logged: `openspec/specs/backend/backend-errors/spec.md`.
- Google's issuers, keys and checks: https://developers.google.com/identity/openid-connect/openid-connect. Apple's issuer and audience: https://developer.apple.com/documentation/signinwithapplejs/authorizationi/id_token; its keys: https://appleid.apple.com/auth/keys.
- The iOS bundle ID is `com.prekogdevs.csuporka`: `mobile/iosApp/Configuration/Config.xcconfig`.
- The Profile screen shows the user's name, email and provider, and the members' names: `docs/design/design.html`, `profileBody`.

## Out of scope

- Name, email and the profile endpoint: `be-profile`, the second change of this chunk.
- The web callback of Apple sign-in on Android: only if `app-auth-ui` decides that v1 needs it, then as its own change.
- Account deletion: `be-households`; it only has to delete the user, and the sessions follow.
- Rate limiting and rotation of the signing key: not in v1.

## Deferred

- Google Cloud project and Apple Developer setup, done by the user: before native sign-in is tried on a device in `app-auth-ui`. This change does not need it.
- The real Google client IDs in the `local` profile: in `app-auth-connect`, once the project exists.
- Whether deleting an account must also revoke Apple's own token, which would need an authorization code from the app: to be checked in Apple's rules in `be-households`.
