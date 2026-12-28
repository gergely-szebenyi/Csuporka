# Tasks

## 1. Libraries and token handling in :common

- [x] 1.1 Add `spring-boot-starter-security` and `spring-boot-starter-security-oauth2-resource-server` to the catalog and to `:common` and `:app`; verify `./gradlew :common:dependencies --configuration compileClasspath` resolves both
- [x] 1.2 Add `AccessTokenProperties`, `AccessTokenConfig` (encoder, decoder with zero-skew timestamp and UUID claim validators) and `AccessTokenIssuer`, with a unit test for the key checks; verify `./gradlew :common:test` passes
- [x] 1.3 Add `CurrentUser`, `CurrentHouseholdLookup`, `CurrentUserAuthenticationConverter`, `ProblemAuthenticationEntryPoint` and `ApiBearerTokenResolver`; verify `./gradlew :common:compileKotlin` passes

## 2. Wiring

- [x] 2.1 Add `UserHouseholdLookup` in `:identity`; verify `./gradlew :identity:compileKotlin` passes
- [x] 2.2 Add `SecurityConfig` to `:app`, `ACCESS_TOKEN_KEY` to `application.yaml` and the development key to `application-local.yaml`; verify the app compiles

## 3. Test setup and tests

- [x] 3.1 Add `MutableClock`, `TestClockConfig` and `bearer(token)` to `:common`'s test fixtures, and `IdentityFixtures` with `IdentityFixturesConfig` as `:identity` test fixtures; verify they compile
- [x] 3.2 Add `@EndToEndTest` and `FailingLookupConfig`, move every `:app` test to it, add `GET /api/probe/me`, and make the probe tests send a token; verify `./gradlew :app:test` passes
- [x] 3.3 Add `SecurityEndToEndTest` covering every scenario of `specs/backend/backend-security` and the 401, route and household cases of D12; verify `./gradlew :app:test` passes

## 4. Documentation and full check

- [x] 4.1 Update `backend/AGENTS.md` §3, §5, §7 and §9, `backend/README.md` (`ACCESS_TOKEN_KEY`) and mark the chunk file's signing-key question answered; verify the text matches the code
- [x] 4.2 Run `./gradlew build` in `backend/` and verify it passes

## Workflow follow-up

- Commit after the user approves the message and files; push only when told.
- Archive the change and sync its specs.
