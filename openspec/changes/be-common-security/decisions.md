# Decisions: be-common-security

Chunk: be-common
Confirmed by the user on 2026-12-28. All decisions were chosen by the agent at the user's request: the user asked to skip decision interviews and take the recommended options, to be corrected later if needed.

## Summary

This is the third of four `be-common` changes (`be-common-errors` D1). It protects the API: every request under `/api`, except sign-in and refresh, needs a valid access token, and a controller gets the current user with their current household, read from the database on every request. It also provides the token issuer `be-auth` will call, a test-only protected probe endpoint and the test helpers for calling protected endpoints as a given user.

## Decisions

### D1: Change name

- **Question**: What is this change called?
- **Decision**: `be-common-security`.
- **Alternatives**: `be-common-auth`, `be-common-jwt`.
- **Why**: chosen by the agent at the user's request
- **Depends on**: none

### D2: Access token format

- **Question**: What does an access token contain?
- **Decision**: A JWT signed with HMAC-SHA256 (`HS256`), with exactly these claims: `sub` (the user's UUID), `sid` (the session's UUID, `api-auth-tokens` "Access tokens name their session"), `iat` and `exp` (`iat` + 15 minutes). No household, email, name or role claim. Any other algorithm, including `none`, is rejected.
- **Alternatives**: also `iss`/`aud` claims (one issuer, one audience, nothing to tell apart); a `type` claim as in the `spring-security` skill (refresh tokens are opaque, so nothing else could be mistaken for an access token).
- **Why**: chosen by the agent at the user's request
- **Depends on**: none

### D3: Issuing tokens

- **Question**: Where does the code that issues access tokens live, given that `be-auth` issues them and this change checks them?
- **Decision**: `:common` provides both halves: `AccessTokenIssuer` (issue a token for a user and session, from the injected `Clock`) and the decoder. `be-auth` only calls the issuer; tests use the same issuer. The 15-minute lifetime is a constant, not a configuration value, because the contract fixes it.
- **Alternatives**: issuer in `:identity` with `be-auth` (key handling split across two modules); a configurable lifetime.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D2

### D4: Signing key configuration

- **Question**: How is the signing key configured (chunk open question)?
- **Decision**: One property, `csuporka.security.access-token-key`: the key as Base64, at least 32 bytes (256 bits) once decoded. The base `application.yaml` reads it from the environment variable `ACCESS_TOKEN_KEY` with no default; the `local` profile sets a fixed development key that is not a secret; tests set their own key. A missing, unreadable or too short key stops the app at startup. One key only; rotation is out of scope.
- **Alternatives**: a key file path; a key per profile in the repository; two keys for rotation now.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D2

### D5: Route rules

- **Question**: Which requests need a token?
- **Decision**: As the chunk notes say: `POST /api/auth/sign-in` and `POST /api/auth/refresh` (the contract's `AuthPaths`) are public; every other path under `/api` needs a valid token; every path outside `/api` is public, and `/error` is public. On public paths the `Authorization` header is ignored entirely, so a bad token never changes their result. A token is read only from the `Authorization: Bearer` header. Stateless: no HTTP session, no CSRF, no CORS, no form or basic login.
- **Alternatives**: none offered; the specs settle it.
- **Why**: chosen by the agent at the user's request
- **Depends on**: none

### D6: The 401 answer

- **Question**: What does a request without a usable token get?
- **Decision**: 401 with the problem body `UNAUTHENTICATED`, written by the shared `ProblemResponseWriter`, and a bare `WWW-Authenticate: Bearer` header without error details. The same answer for a missing, malformed, wrongly signed or expired token and for a token whose user no longer exists. 401s are not logged.
- **Alternatives**: Spring's default entry point (no problem body, which the contract forbids); detailed `WWW-Authenticate` errors.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D5

### D7: Checking a token

- **Question**: What makes a token valid?
- **Decision**: Valid `HS256` signature with the configured key; `exp` not reached, checked with zero clock skew against the injected `Clock`; `sub` and `sid` present and readable as UUIDs; and the user named by `sub` still exists. Whether the session still exists is not checked: after logout an access token works until it expires, as `api-auth-tokens` "Logout ends the current session" says.
- **Alternatives**: also check the session on every request (stricter than the contract, one more query).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D2

### D8: The current user

- **Question**: How do controllers get the current user and household?
- **Decision**: `:common` defines `CurrentUser(userId, householdId, sessionId)` and an interface that finds a user's current household by user ID; `:identity` implements it with `UserRepository`. After the token checks, the user's household is read from the database on every request and the authenticated principal is the `CurrentUser`. Controllers take it as a parameter with `@AuthenticationPrincipal`. Services get IDs as parameters, never the security context. The filter chain lives in `:app`.
- **Alternatives**: a static accessor like the skill's `requestUserId`; household from a token claim (forbidden by `api-auth-tokens`).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D7

### D9: Failure while checking a token

- **Question**: What happens when the token check itself fails unexpectedly, for example because the database is down?
- **Decision**: 500 `INTERNAL_ERROR` as a problem body with no details, logged at `ERROR` with its stack trace, as `be-common-errors` D9 and `api-errors` "Internal errors reveal no details" require.
- **Alternatives**: none offered; the spec settles it.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D6

### D10: Sample protected endpoint

- **Question**: Which endpoint proves the pipeline?
- **Decision**: A test-only probe endpoint, `GET /api/probe/me`, in `:app`'s test sources next to the existing probe controller; it returns the current user's ID, household ID and session ID. No production endpoint: the real profile endpoint belongs to `be-auth` and `be-households`. The existing probe endpoints are under `/api`, so they become protected too and their tests send a token.
- **Alternatives**: a production `GET /api/me` now (would need a contract DTO that `be-auth` owns).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D8

### D11: Test helpers

- **Question**: How do tests call protected endpoints as a given user?
- **Decision**: `:identity` gets test fixtures that store a user with a personal household (or in a given household). `:common`'s test fixtures get a `MutableClock` that tests can move, provided as the primary `Clock` bean, and a helper that issues a real token through `AccessTokenIssuer` for a user. All `:app` end-to-end tests share one meta-annotation with one configuration, so they keep sharing one cached context and one container.
- **Alternatives**: hand-built security contexts (the skill forbids them); a fake decoder.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D3, D8

### D12: Testing

- **Question**: What is tested?
- **Decision**: End-to-end over HTTP: no token, malformed token, wrong signature, `alg: none`, another algorithm, a token in the query string only, accepted at 14 minutes and rejected at 15 minutes and 1 second, a deleted user, a household change seen by the next request with the same token, an unknown `/api` path without a token (401), `/foo` with a bad token (404), the sign-in path with a bad token (not 401), the health check with a bad token (200), a 500 during the token check, and that no 401 writes a log line. Plus a unit test that the app does not start with a missing or short key.
- **Alternatives**: MockMvc-only tests.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D4–D11

### D13: Documentation

- **Question**: Which documents change?
- **Decision**: `backend/AGENTS.md` §3 (security in `:common` and `:app`), §5 (what exists now), §7 (the test helpers) and §9 (`ACCESS_TOKEN_KEY`); `backend/README.md` (the new environment variable for servers); the chunk file's signing-key question marked answered.
- **Alternatives**: none
- **Why**: chosen by the agent at the user's request
- **Depends on**: D4, D11

## Facts

- Only sign-in and refresh are public under `/api`; tokens travel only in the `Authorization` header; 15 minutes, no clock tolerance; tokens name their session; requests act on the user's current household; account deletion ends every access token at once — source: `openspec/specs/contract/api-auth-tokens/spec.md`.
- 401 comes first in the error precedence except on public endpoints; an unknown path outside `/api` gets 404 with or without a token; a failure while the token is checked gets a 500 problem body — source: `openspec/specs/contract/api-errors/spec.md`.
- The auth paths are `/api/auth/sign-in`, `/api/auth/refresh` and `/api/auth/logout` — source: `contract/src/commonMain/kotlin/com/prekogdevs/csuporka/contract/auth/AuthPaths.kt`.
- Zero clock skew (`JwtTimestampValidator(Duration.ZERO)`), the `/api/**`-only filter and bearer resolver, user existence and household from the database — source: `docs/breakdown/chunks/04-be-common.md`, "Notes from `api-conventions`".
- `ProblemResponseWriter`, `ErrorCatalog` (including `UNAUTHENTICATED`) and `ProblemErrorController` exist in `:common` — source: `backend/AGENTS.md` §3.
- `UserRepository` and the `Clock` bean exist — source: change `be-common-users`.
- The catalog has no Spring Security library yet — source: `gradle/libs.versions.toml`.

## Out of scope

- Sign-in, refresh, logout, sessions and refresh tokens: `be-auth`.
- Account deletion: `be-households` (this change only makes a deleted user's tokens fail).
- springdoc and the OpenAPI coverage test: `be-common`, change 4.
- Key rotation: later, as its own change.
- Not applicable: screen states, field limits, dates, Android/iOS differences, user-facing text; the contract does not change.

## Deferred

None.
