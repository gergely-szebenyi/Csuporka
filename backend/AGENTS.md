# Csuporka backend – agent instructions

Spring Boot backend for Csuporka, a household meal-planning app with Android and iOS clients.
Base package: `com.prekogdevs.csuporka.backend`. Project context: `../docs/breakdown/OVERVIEW.md`
and the chunk files in `../docs/breakdown/chunks/`.

## 1. Decisions: never assume, always ask

These rules come before everything else in this file and in every skill.

- **Never make an assumption about a decision.** If a requirement, a name, a value or a behavior
  is not specified by me, by this file or by the chunk docs, stop and ask. Don't fill the gap with
  a "sensible default".
- **Never make a product decision I have not clarified.** This includes anything a user or a client
  can observe: endpoint paths, field names, error codes and messages, validation limits, TTLs, rate
  limit numbers, default values, sorting, pagination sizes, what happens on edge cases, and anything
  in scope or out of scope.
- **Propose, don't override.** If an alternative to something I've decided makes more sense,
  say so with a short reason and the trade-off, then let me decide. Until I do, follow my decision.
- **Skills are guidance, not decisions.** The skills come from another project. Their example names
  (e.g. the `chirp.*` property prefix, `:chat` / `:notification` modules, password login) are
  illustrations. Never copy them as project decisions. Where a skill and this file disagree, this
  file wins. Where a skill offers several options, ask which one.
- Batch open questions, so I can answer them in one go instead of one by one.

## 2. Tech stack

- Spring Boot 4, Kotlin, Java 25 toolchain, Gradle Kotlin DSL
- Spring Web MVC, Jackson 3 (`tools.jackson`)
- Spring Data JPA / Hibernate on PostgreSQL, with Flyway migrations
- PostgreSQL hosted on **Supabase, used as a database only**. No Supabase Auth, and no other
  Supabase product unless I decide otherwise.
- Spring Security with our own JWT access tokens and rotating refresh tokens (see §5)
- springdoc-openapi for the OpenAPI schema (see §4)
- Testcontainers (PostgreSQL) for integration and E2E tests

## 3. Project structure

- **Target:** the modular monolith from **spring-module-structure**. `:app` assembles, `:common` is
  the shared kernel, and there is one Gradle module per business capability. Each module has
  `api` / `service` / `domain` / `infra` packages, its own Postgres schema, and its own Flyway
  migrations.
- **Current state:** four modules: `:app`, `:common` (change `be-scaffolding-build`) and the
  business modules `:identity` (change `be-common-users`) and `:recipes` (change `be-recipes`).
  Each later `be-*` chunk adds its own module when it needs one. `:common` depends on the contract
  as an `api` dependency.
- **Users and households (change `be-common-users`):** `:identity` owns them in schema `identity`:
  `identity.domain` has `User`, `Household`, `UserRepository` and `HouseholdRepository`;
  `identity.infra` has the entities (assigned IDs, `Persistable`, the user's household as a plain
  UUID column), Spring Data interfaces and the `Jpa*Repository` adapters. A user is identified by
  provider and provider user ID (unique); a household without a name is personal. The name
  and email are optional and only for display (see Profile). Later identity work
  (`be-households`) goes into the same module.
- **Sign-in (change `be-auth`):** `:identity` has the three endpoints of the contract's `AuthPaths`
  (`AuthController`, `AuthService`). `infra.provider` checks Google and Apple ID tokens
  (`JwtProviderTokenVerifier`: RS256, issuer, client ID, expiry, nonce) with the keys of
  `ProviderKeySources`. `identity.sessions` holds one row per signed-in device and
  `identity.refresh_tokens` only token hashes; ending a session deletes its row, and the database
  deletes the tokens with it. Refresh first locks the session's row. A reused token ends the
  session, so `AuthService` throws only after the commit. `ExpiredSessionCleanup` runs daily at
  03:00 UTC.
- **Profile (change `be-profile`):** `GET /api/profile` (`ProfileController`, `ProfileService`)
  returns the user's name, email and provider. Every sign-in updates the name and email on the
  user's row: the email from the token, the name from Google's token or, for Apple, from the
  sign-in request. A missing value keeps the stored one, and `PersonalData.kt` cleans both.
  `UserRepository.updateProfile` never touches the household, and `UserEntity` is
  `@DynamicUpdate`, so a sign-in and a household move cannot undo each other. `User` and
  `ProviderUser` leave the name and email out of `toString`, because no log may hold them.
- **Recipes (change `be-recipes`):** `:recipes` owns them in schema `recipes` and has the five
  endpoints of the contract's `RecipePaths` (`RecipeController`). It is the example for later
  feature modules: the controller calls the contract validator, then one `RecipeService` method;
  the service holds the transactions and gets the household ID as a parameter; every repository
  lookup names the household, so another household's item is simply not found. `household_id` is a
  plain column without a foreign key, because modules never reference each other's schema. The
  `name` column's collation `hu-x-icu` gives the Hungarian order. Update and delete first lock the
  recipe's row (`findForChange`), so simultaneous changes run one after the other.
- **Schema and migration convention (change `be-common-users`):** each module has one schema
  named after the module (never `public`, which Supabase's Data API serves), and keeps its
  migrations in `<module>/src/main/resources/db/migration/<module>/` as
  `V<yyyy_MM_dd_HHmm>__<description>.sql` (UTC time of writing). Its first migration creates its
  schema. Flyway's default location finds every module's folder, and its history lives in schema
  `flyway`, so a new module adds no Flyway configuration. A committed migration is never edited.
  Hibernate only validates the schema (`ddl-auto: validate`), and open-in-view is off. The
  current time comes from the `Clock` bean in `:app`'s `ApplicationConfig`.
- **Security (change `be-common-security`):** `:common`'s `common.security` issues and checks
  access tokens (`AccessTokenIssuer`, `AccessTokenConfig`: `HS256` only, claims `sub`, `sid`, `iat`,
  `exp`, 15 minutes, zero clock skew), defines `CurrentUser` and `CurrentHouseholdLookup`
  (implemented by `:identity`'s `UserHouseholdLookup`), and writes 401 `UNAUTHENTICATED` through
  `ProblemAuthenticationEntryPoint`. `:app`'s `security.SecurityConfig` holds the filter chain:
  sign-in and refresh public, the rest of `/api/**` authenticated, everything outside `/api`
  public; `ApiBearerTokenResolver` reads the `Authorization` header only on protected API paths.
  Controllers take `@AuthenticationPrincipal currentUser: CurrentUser`; services get IDs as
  parameters. A new endpoint outside `/api` needs its own rule in `SecurityConfig`. The public
  API paths live in `common.security.PublicApiPaths`, shared with the OpenAPI schema.
- **Runtime (change `be-scaffolding-database`):** profiles `local`, `staging` and `prod` (see §9);
  Flyway applies pending migrations at startup; the only exposed management endpoint is `GET /actuator/health`, a public liveness check answering exactly
  `{"status":"UP"}`. `:common` has test fixtures (`common/src/testFixtures/`) with the shared
  test setup, which every other module gets on its test classpath.
- **Container image (change `be-scaffolding-container`):** `Dockerfile` builds the image
  `csuporka-backend` from the repository root: the jar is built inside Docker on Azul Zulu 25 (no
  tests run there) and runs on a headless Zulu 25 JRE as the non-root user `csuporka`. The image
  sets no profile. `Dockerfile.dockerignore` decides what the build sees and always excludes `.env`
  files. The backend CI workflow's `image` job starts the image with the `local` profile against a
  throwaway PostgreSQL and checks the health endpoint; nothing is pushed to a registry.
- **Errors and JSON (change `be-common-errors`):** `:common` owns both. `common.json` makes
  Jackson read and write `Uuid`, `Instant`, `LocalDate` and `LocalTime` with the contract's
  serializers and reads strictly: no scalar coercion, no float-to-int, `null` only in nullable
  fields, every constructor parameter required (also nullable ones), unknown fields ignored.
  Jackson is the only JSON converter: Spring's own kotlinx.serialization converter, which would
  take the contract's `@Serializable` types without these settings, is removed (`be-recipes`).
  `common.web` converts UUID and calendar-day path variables and query parameters the same way.
  `common.error` writes every error as the contract's `ProblemDto` (`application/problem+json`,
  whatever `Accept` says) through `ProblemResponseWriter`, with the fixed text in `ErrorCatalog`;
  `GlobalExceptionHandler` maps exceptions and `ProblemErrorController` replaces Spring Boot's
  `/error`. Controllers call the contract validator and throw `FieldValidationException` when it
  returns errors, and throw `NotFoundException` or `ConflictException(code)`; no Bean Validation.
  Only 500s are logged (`ERROR` with the stack trace); 4xx never are.
- **Build logic:** convention plugins live in the included build `build-logic/` and are applied by id,
  not through the catalog: `csuporka.backend.kotlin.jvm` (toolchain, warnings as errors),
  `csuporka.backend.spring.module` (Spring Boot BOM as a `platform()`, adds `:common` to every other
  module, and the test setup: JUnit Platform, the Spring Boot test starter, AssertK and `:common`'s
  test fixtures; a module with `java-test-fixtures` also gets the BOM and the test starter for its
  fixtures), `csuporka.backend.spring.jpa` (JPA, Flyway, PostgreSQL driver) and
  `csuporka.backend.spring.application` (Spring Boot plugin, `:app` only).
  `csuporka.backend.coverage` is applied to the root and covers every module, also new ones. A
  module build file lists only its own extra dependencies; build files refer to modules as
  `projects.<name>`.
- Kotlin compiler warnings fail the build in every module.
- The backend is one of three sibling builds (`contract/`, `backend/`, `mobile/`). It includes
  `../contract` as a composite build. The library versions live in the shared catalog
  `../gradle/libs.versions.toml`.
- Which business modules exist is a product/architecture decision. Ask before creating one.

## 4. API contract: KMP contract + OpenAPI

The clients are mobile apps, so the API must be type-safe end to end.

- **Request and response types live in the KMP `contract/` build** and are used by both the backend
  and the mobile app. Where **spring-api-layer** puts DTOs in a module's `api/dto`, shared
  request/response types come from `contract` instead. Backend-only types stay in the backend.
- **The backend publishes an OpenAPI 3 schema** generated by springdoc from the controllers and
  contract types. The schema must be strict:
  - Exact nullability. A field is non-null and `required` unless it is nullable on purpose.
  - Enums are schema enums, never free strings.
  - Explicit formats: `uuid`, `date`, `date-time`, `int32` / `int64`.
  - No untyped payloads: no `Any`, `Map<String, Any>`, `JsonNode` or raw `Object` in a contract.
  - Every endpoint documents all its responses, including errors, as RFC 9457 `ProblemDetail` with
    a stable error code (see **spring-api-layer**).
  - Polymorphic types use an explicit discriminator.
- A test asserts that the schema is generated and that it covers every endpoint.
- **What exists (change `be-common-openapi`):** springdoc (`springdoc-openapi-starter-webmvc-api`,
  no UI) serves the OpenAPI 3.1 schema of the endpoints under `/api` at `GET /v3/api-docs`,
  without a token, only where `springdoc.api-docs.enabled` is true: the `local` profile and the
  tests; on servers the path is 404 `ROUTE_NOT_FOUND`. `:common`'s `common.openapi.OpenApiConfig`
  maps the contract value types to their wire formats, marks every property required (nullable
  ones stay nullable) and documents the shared error responses as the `Problem` schema
  (`application/problem+json`, codes in the description and in `x-error-codes`): 500 everywhere,
  401 on protected endpoints (`PublicApiPaths`), 400 with a body, path variable or query
  parameter, 415 with a body. **An endpoint declares every other code it returns with
  `@ApiErrors(ErrorCode.X, ...)`** on the controller method; the status comes from `ErrorCatalog`.
  `ApiSchemaEndToEndTest` in `:app` checks coverage both ways and the strict rules (`SchemaRules`).
- A breaking change to the contract (removing or renaming a field, or making it required) is a
  decision. Propose it and ask first.

## 5. Authentication

- Our own auth with **Spring Security**, following **spring-security**: HMAC-signed JWT access tokens
  issued by the app, and opaque, hashed, rotating refresh tokens. **No Supabase Auth.**
- **What exists (changes `be-common-security`, `be-auth`):** token checking, the current-user
  principal, `AccessTokenIssuer`, sign-in, refresh, logout and sessions (see §3). After logout an access token keeps working until it expires (no session check per
  request); a deleted user's tokens fail at once because the user is looked up on every request.
- In v1, sign-in is Google and Apple only (see the `be-auth` chunk). The skill's password,
  email-verification and forgot-password parts are out of scope unless I bring them in.
- **No rate limiting in v1 (overrides the skill):** don't build the skill's per-IP or per-email
  limits on the auth endpoints, and don't add bucket4j. Rate limiting may come later, IP-based
  limits included, as its own change (`api-conventions` D30).

## 6. Supabase MCP

The Supabase MCP server is configured in the repo-root `.mcp.json`. It points at the Supabase
project's `main` branch, the only one on the free plan, which becomes the **production** database.
Local runs use the compose database instead (see §8); there is no Supabase database for
development.

**Until the first production release** (when the app reaches the stores and real users) the
database holds no real user data, so you may use the MCP freely, without asking, for:

- querying data to check or debug behavior
- seeding sample data and changing data for testing
- changing project configuration
- reading logs, advisors and issues
- looking up the Supabase docs

**From the first production release on**, the MCP is read only: querying, logs, advisors and docs.
Every change to data or configuration needs my permission, each time.

Rules, before and after the release:
- **Schema changes (DDL) only go through Flyway migrations in the repo.** Don't create or alter
  tables with `apply_migration` or `execute_sql`. Otherwise the database drifts from the Flyway
  history.
- Ask before creating, merging, resetting or deleting Supabase branches.
- The MCP is a tool for me and you, not for the app. Automated tests never touch Supabase (see §7).

## 7. Testing

Every kind of test is expected:

- **Unit tests:** pure logic in memory, following **spring-unit-testing**.
- **Integration tests:** real Postgres through Testcontainers, following **spring-integration-testing**.
- **End-to-end tests:** the full app over HTTP against a Testcontainers Postgres.
- Any test that needs a database uses a **Testcontainers** Postgres. **Never** the Supabase instance,
  never the local compose database, and never `.env` credentials.
- The shared test Postgres is `PostgresTestConfig` in `:common`'s test fixtures
  (`com.prekogdevs.csuporka.backend.common.test`): a `postgres:17` container wired in with
  `@ServiceConnection`, so `DB_*` settings never reach a test. Import it with
  `@Import(PostgresTestConfig::class)` and keep test configurations identical, so tests share one
  cached context and one container. The example is `HealthEndToEndTest` in `:app`.
- `:app`'s test sources have a probe controller under `/api/probe` (package `probe`, never in the
  jar) that echoes a contract-shaped body, takes a UUID path variable and a date query parameter,
  and throws each `:common` exception. `JsonEndToEndTest`, `ErrorEndToEndTest` and
  `RouteEndToEndTest` call it over HTTP and check the JSON formats and the exact problem bodies
  with `expectProblem(code)` from `ProblemBodies.kt`.
- A business module tests its persistence against the same container through its own test
  application (`IdentityTestApplication` in `:identity`) and a test `application.yaml` with
  `:app`'s Flyway and JPA settings. `IdentityPersistenceTest` is not transactional: it truncates
  the module's tables before each test, so a constraint failure is seen as the app sees it.
  `SchemaPlacementTest` in `:app` checks that no table is in `public`.
- `:recipes` shows the levels for a feature module: `RecipeServiceTest` (unit, fake repository),
  `RecipePersistenceTest` (module application, each call in its own committed transaction),
  `RecipeConcurrencyTest` (two requests on one row; the first commits only after Postgres reports
  that the second one waits) and `RecipeEndToEndTest` in `:app`.
- `:identity`'s sign-in tests never reach Google or Apple: `TestProviderTokens` (`:identity` test
  fixtures) signs real ID tokens with its own keys and replaces `ProviderKeySources`.
  `AuthConcurrencyTest` holds the session's row until Postgres reports that every request waits.
- Every `:app` test class is annotated `@EndToEndTest` (the app on a random port, the shared
  Postgres, the test signing key, `TestClockConfig`, `IdentityFixturesConfig`,
  `TestProviderTokensConfig` and `FailingLookupConfig`), so all share one context. Protected endpoints are called with
  `authenticatedClient(port, identity, tokens)` or `.bearer(token)`, with tokens from the real
  `AccessTokenIssuer` for users from `IdentityFixtures` (`:identity` test fixtures); never a
  hand-built security context. `MutableClock` (`:common` test fixtures) is the `Clock` in tests and
  moves token expiry. `SecurityEndToEndTest` covers the token rules; `GET /api/probe/me` is the
  sample protected endpoint.
- Assertions use AssertK. Tests run on the JUnit Platform without a profile, on the base
  configuration.
- `./gradlew build` needs a running container runtime (OrbStack on the developer machine; GitHub's
  runners have Docker).
- A chunk of work is done only when `./gradlew build` passes.

## 8. Commands

Run from `backend/`:

- `docker compose up -d` – start the local PostgreSQL 17 (`compose.yaml`); `docker compose down`
  stops it and keeps the data, `docker compose down -v` deletes the data too
- `./gradlew build` – compile and run all tests (needs a running container runtime, see §7)
- `./gradlew test` – tests only
- `./gradlew coverageReport` – run all tests (container runtime needed) and write one coverage
  report for every module to `build/reports/kover/html/index.html`. Use the full task name. Nothing
  enforces a minimum, and CI doesn't run it.
- `./gradlew coverageDiff` – the same tests, but list only the untested lines among those that differ
  from `origin/main`, committed or not. Run it before suggesting a commit that adds logic. Needs
  `uv` (`brew install uv`), which runs diff-cover.
- `./gradlew :app:bootRun --args='--spring.profiles.active=local'` – start the server locally
  against the compose database

From the repository root (the image build needs `contract/` and the shared catalog too):

- `docker build -f backend/Dockerfile -t csuporka-backend .` – build the container image (no
  tests run in it)
- `docker run --rm --network host -e SPRING_PROFILES_ACTIVE=local csuporka-backend` – run the
  image against the compose database; the image has no profile of its own

Step-by-step setup for a developer machine (OrbStack, IntelliJ run configuration) is in
`README.md`.

## 9. Configuration and secrets

- Profiles: `local` (developer machine), `staging` and `prod` (servers). No profile is active by
  default; without one the app runs on the base configuration.
- `app/src/main/resources/application.yaml` reads the database connection from `DB_URL`,
  `DB_USERNAME` and `DB_PASSWORD`, with no defaults; the servers set them. `application-local.yaml`
  overrides them with the compose database's values (`csuporka` / `csuporka` / `csuporka` on
  `localhost:5432`), which are not secrets.
- The access-token signing key is `csuporka.security.access-token-key`, read from
  `ACCESS_TOKEN_KEY` (Base64, at least 32 bytes, `openssl rand -base64 32`) with no default; the
  app does not start without it. `application-local.yaml` sets a fixed development key, which is
  not a secret. Tests set their own key in `@EndToEndTest`.
- The client IDs that Google and Apple ID tokens may be issued for are `csuporka.auth.google-client-ids`
  and `csuporka.auth.apple-client-ids`, comma-separated, read from `GOOGLE_CLIENT_IDS` and
  `APPLE_CLIENT_IDS` with no default; the app does not start without them. They are not secrets.
  `application-local.yaml` has the iOS bundle ID for Apple and a placeholder for Google.
- `application-staging.yaml` and `application-prod.yaml` switch the console log to Logstash JSON.
  No profile turns on SQL statement, SQL parameter or request logging.
- The app does not read a `.env` file. A leftover `.env` stays git-ignored: **never read, print or
  commit it.**
- New configuration values follow **spring-di-configuration**. Their names and defaults are
  decisions: ask.

## 10. Git workflow

- Solo project: work directly on `main`.
- **As soon as a logical chunk of work is done and `./gradlew build` passes, suggest a commit
  right away.** Give the message and the files it includes. **Don't run `git commit`.** I review
  it first, and you commit only if I explicitly approve that commit.
- **Never suggest a commit while anything is broken**: no compilation errors, no failing tests,
  no skipped failing tests.
- **Never push.** Pushing is mine.
- Message style follows the existing history: imperative mood, capitalized, no type prefix, no
  trailing period, a subject of at most ~72 characters, and the verb chosen by the kind of change
  (`Add`, `Fix`, `Update`, `Refactor`, `Remove`, `Rename`, `Test`, `Migrate`). Add a body only when
  the "why" isn't obvious. Examples from the history:
  - `Add initial Spring Boot backend project`
  - `Load local backend secrets from an ignored .env file`
  - `Add Supabase MCP server config for the backend`

## 11. Skills map

Project skills live in `.claude/skills/`. Invoke the matching skill before you do the work.
Sections 1–10 override a skill wherever they disagree.

| Skill | Invoke when |
|---|---|
| `spring-module-structure` | Setting up or migrating the project layout, adding a business module, deciding where a class lives, adding a dependency, touching Gradle settings, build-logic or the version catalog |
| `spring-di-configuration` | Creating beans, injecting dependencies, adding config properties or profiles, wiring an SDK, reading the current time (`Clock`) |
| `spring-api-layer` | Adding or changing an endpoint, controller, DTO mapping, validation, error code or exception handler |
| `spring-service-layer` | Writing business logic, domain models, domain exceptions, transactions, events, listeners, scheduled jobs |
| `spring-persistence-jpa` | Entities, repositories, queries, Flyway migrations, schemas, indexes, N+1 or lazy-loading problems |
| `spring-security` | Login/sign-in, tokens, the filter chain, route protection, the current user, 401/403 |
| `spring-rest-client` | Calling a third-party HTTP API (e.g. Google/Apple token verification, FCM), base URLs, timeouts, error translation |
| `spring-unit-testing` | Unit tests for services, domain models, validators and mappers, with fakes and no Spring context |
| `spring-integration-testing` | Tests that touch the DB, migrations, transactions, security, JSON or external APIs, and full-app E2E tests with Testcontainers |
