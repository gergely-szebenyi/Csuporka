# Tasks

## 1. Storage

- [x] 1.1 Write the migration for `sessions` and `refresh_tokens` as design.md describes; verify `./gradlew :app:test --tests '*SchemaPlacementTest'` passes
- [x] 1.2 Add `Session`, `SessionRepository`, the entities and the adapter; add persistence tests for saving, the cascades from user and session, one current token per session and the hash length; verify `./gradlew :identity:test` passes

## 2. Provider tokens

- [x] 2.1 Add `AuthProperties` with its values in `application.yaml` and `application-local.yaml`, and unit tests for a missing, an empty and a two-item list; verify they pass
- [x] 2.2 Add `ProviderTokenVerifier`, its implementation and `ProviderKeySources`, and the provider-token builder in the test fixtures; add unit tests with really signed tokens for every scenario of "Only the provider's own tokens are accepted", "Provider tokens must be issued for Csuporka", "Expired provider tokens are rejected" and the contract's "Sign-in is bound to a nonce"; verify they pass
- [x] 2.3 Test the key download against a local HTTP server: keys served, a new key picked up, and an error or no answer failing as "could not be checked" and not as "rejected"; verify the tests pass

## 3. Service

- [x] 3.1 Add `RefreshTokens` and `AuthService` with sign-in, refresh and logout; test on the database with `MutableClock`: first and returning sign-in, days 29, 58 and 31, reuse (also 20 days later) with the deletion committed, and logout, also repeated and with another device; verify they pass
- [x] 3.2 Add race tests with overlapping requests: ten refreshes with one token, a refresh with a logout in both orders, two first sign-ins; verify they pass, and that the refresh tests fail when the row lock is removed
- [x] 3.3 Add `ExpiredSessionCleanup` with `@EnableScheduling` in `:app`; verify the scenario "Daily cleanup" by calling it in a test

## 4. Endpoints

- [x] 4.1 Add `RejectedTokenException` with its handler to `:common`, and `AuthController` with `@ApiErrors`; extend `@EndToEndTest` and `ApiSchemaEndToEndTest`; verify `./gradlew :app:test` passes
- [x] 4.2 Add `AuthEndToEndTest`: sign-in with both providers, a recipe request with the returned access token, refresh, logout, exact problem bodies of both 401 codes, blank fields, an expired `Authorization` header on sign-in and refresh, unavailable keys giving 500, and no token in the log output; verify it passes

## 5. Documentation and full check

- [x] 5.1 Update `backend/AGENTS.md` §3, §5, §7 and §9; in the chunk files, mark `be-auth`'s questions answered and record the split, and add notes to `app-auth-ui` (console setup), `app-auth-connect` (Google client IDs), `be-households` (deleting a user ends the sessions; Apple token revocation to check) and `infra-vps` (two variables); add the new concepts to `docs/concepts.md`; verify the text matches the code
- [x] 5.2 Run `./gradlew build` in `backend/` and verify it passes
- [x] 5.3 Start the backend with the `local` profile against the compose database and verify that it migrates and starts
- [x] 5.4 After the user approves the commit and the push, verify with `gh run view` that the backend workflow's jobs pass

## Workflow follow-up

- Archive the change and sync its spec.
- Plan `be-profile`.
