# Design

## Context

`:common` already writes every error as a problem body (`ProblemResponseWriter`, `ProblemErrorController`); `:identity` has `UserRepository`; `:app` has the `Clock` bean. All `:app` E2E tests import only `PostgresTestConfig` and call the probe controller under `/api/probe` without a token. See proposal.md for why security comes now.

## Goals / Non-Goals

**Goals:**
- Spring Security's own JWT support does the token work (resource server with `NimbusJwtDecoder`, `NimbusJwtEncoder`); no hand-written JWT parsing.
- Feature modules see only `CurrentUser`, never Spring Security types beyond `@AuthenticationPrincipal`.

**Non-Goals:**
- Sessions and refresh tokens (`be-auth`); roles or method security.

## Decisions

**Libraries.** The catalog gains `spring-boot-starter-security` and `spring-boot-starter-security-oauth2-resource-server` (Spring Boot 4 names). `:common` and `:app` use both; `:identity` needs neither.

**`:common`, package `common.security` (D2–D4, D6, D8).**
- `AccessTokenProperties` (`@ConfigurationProperties("csuporka.security")`, field `accessTokenKey`): decodes the Base64 key in its constructor and throws when it is not Base64 or shorter than 32 bytes, so a bad key fails the context at startup without Bean Validation (`be-common-errors` D14). A missing property fails binding.
- `AccessTokenConfig` (`@EnableConfigurationProperties`): a `JwtEncoder` (`NimbusJwtEncoder` over the key) and a `JwtDecoder` (`NimbusJwtDecoder.withSecretKey(...).macAlgorithm(HS256)`) whose validator is a `JwtTimestampValidator(Duration.ZERO)` driven by the injected `Clock`, plus claim validators requiring `sub` and `sid` to be UUIDs. A failed validation is an authentication failure, so it reaches the entry point.
- `AccessTokenIssuer`: `issue(userId: Uuid, sessionId: Uuid): String`; `iat` from the `Clock`, `exp` = `iat` + `ACCESS_TOKEN_LIFETIME` (15 minutes, a constant).
- `CurrentUser(userId: Uuid, householdId: Uuid, sessionId: Uuid)` and `CurrentHouseholdLookup` (`fun currentHouseholdOf(userId: Uuid): Uuid?`).
- `CurrentUserAuthenticationConverter` (`Converter<Jwt, AbstractAuthenticationToken>`): reads `sub` and `sid`, asks `CurrentHouseholdLookup`, throws `InvalidBearerTokenException` when the user is gone, and returns a `CurrentUserAuthentication` whose principal is the `CurrentUser`. Any other exception is not caught: it leaves the filter chain, Spring Boot dispatches to `/error`, and `ProblemErrorController` writes the 500 and logs it (D9).
- `ProblemAuthenticationEntryPoint`: sets `WWW-Authenticate: Bearer` and writes `UNAUTHENTICATED` through `ProblemResponseWriter`.
- `ApiBearerTokenResolver`: wraps `DefaultBearerTokenResolver` (header only, no query parameter, no form field) and returns no token for a path outside `/api/` or one of the public paths it is given (D5).

**`:identity` (D8).** `identity.service.UserHouseholdLookup` implements `CurrentHouseholdLookup` with `UserRepository.findById`.

**`:app` (D5).** `SecurityConfig` builds the chain with the Kotlin DSL: CSRF, form login, HTTP basic and logout off; `STATELESS` sessions; `AuthPaths.SIGN_IN` and `AuthPaths.REFRESH` permitted for any method (so an unsupported method still reaches 404 `ROUTE_NOT_FOUND`), `/api/**` authenticated, everything else permitted; `oauth2ResourceServer` with the converter, the resolver and the entry point, and the same entry point under `exceptionHandling`. Error dispatches go to `/error`, which is permitted, so `ProblemErrorController` keeps answering them. `application.yaml` gets `csuporka.security.access-token-key: ${ACCESS_TOKEN_KEY}`; `application-local.yaml` a fixed 32-byte development key with a comment that it is not a secret.

**Test setup (D10, D11).**
- `:common` test fixtures: `MutableClock` (a `Clock` that tests set or move) and `TestClockConfig` providing it as the `@Primary` `Clock`; `bearer(token)` for `RestTestClient` requests.
- `:identity` gets `java-test-fixtures`: `IdentityFixtures` (stores a user with a new personal household, or in a given household, with a random provider user ID) and `IdentityFixturesConfig`.
- `:app` tests: one meta-annotation `@EndToEndTest` = `@SpringBootTest(RANDOM_PORT, properties = [test key])` + `@Import(PostgresTestConfig, TestClockConfig, IdentityFixturesConfig, FailingLookupConfig)`. Every E2E test class uses it, so all share one context. The key goes in as a test property, not a test `application.yaml`, because a test `application.yaml` would hide the main one.
- `FailingLookupConfig` wraps the real `CurrentHouseholdLookup` as the `@Primary` one and throws an unexpected error for one fixed user UUID only, so the 500 test needs no separate context.
- The probe controller gains `GET /api/probe/me`; the JSON, error and route tests send a token for a fixture user.

**Tests (D12).** `SecurityEndToEndTest` covers every scenario of `specs/backend/backend-security` and the contract scenarios this change implements. Forged tokens are built with Nimbus directly (another key, `HS512`, a `PlainJWT` with `alg: none`, missing `sid`). Expiry uses `MutableClock`: issue, move 14 minutes (accepted), move to 15 minutes 1 second (rejected). A unit test in `:common` checks `AccessTokenProperties` with a short and a non-Base64 key.

## Risks / Trade-offs

- [One more query per request for the household] → The contract requires it; it is a primary-key lookup.
- [`FailingLookupConfig` is a test-only wrapper in every E2E context] → It reacts to one fixed UUID that no fixture user can get.
- [Starter names changed in Spring Boot 4] → Task 1.1 checks that both resolve before anything else is built.

## Migration Plan

Servers do not exist yet; when they are set up (`infra-vps`), they set `ACCESS_TOKEN_KEY` (`openssl rand -base64 32`). Local runs and the CI image job use the `local` profile's development key.
