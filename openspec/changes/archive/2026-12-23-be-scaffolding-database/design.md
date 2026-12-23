# Design

## Context

See proposal.md for the motivation. After `be-scaffolding-build` the backend has `:app` and `:common`, convention plugins in `build-logic/`, Spring Boot 4.2.1 with webmvc, actuator, data-jpa, the Flyway starter and the PostgreSQL driver already on `:app`'s classpath, and no test source set. `app/src/main/resources/application.yaml` holds only the application name and the `.env` import. Kotlin warnings fail the build, so test code must compile without deprecation warnings too. The Spring Boot 4.2.1 BOM manages Testcontainers 2.0.5, JUnit Jupiter 6.1.3, Flyway 12.11.0 and the PostgreSQL driver 42.7.15; AssertK (latest 0.28.1) is not in the BOM.

## Goals / Non-Goals

**Goals:**
- `bootRun` with the `local` profile starts against the compose database with no secret anywhere.
- `./gradlew build` runs one end-to-end test against a Testcontainers Postgres, locally (OrbStack) and in CI, with no workflow change.
- The test setup is the one every later backend chunk reuses.

**Non-Goals:**
- Hibernate schema generation (`ddl-auto`): left at Spring Boot's default for a non-embedded database (`none`) until `be-common` decides it (D24).
- Hikari pool sizes, timeouts and other connection tuning.
- Security: there is no filter chain yet, so the health endpoint is public without any rule. `be-common` adds the explicit rule (its chunk notes already say so).

## Decisions

### Configuration files (D9, D10, D11, D12, D16)

`app/src/main/resources/` holds four files:

- `application.yaml`: application name; `spring.datasource.url/username/password` as `${DB_URL}`, `${DB_USERNAME}`, `${DB_PASSWORD}` with no default; the management settings below. The `spring.config.import` of `.env` is removed (D12).
- `application-local.yaml`: the datasource values of D6 (`jdbc:postgresql://localhost:5432/csuporka`, `csuporka`, `csuporka`). No logging setting, so Boot's text format stays.
- `application-staging.yaml` and `application-prod.yaml`: `logging.structured.format.console: logstash` (D16). They are identical today; each states the value itself, so neither depends on the other.

No `spring.profiles.default` is set (D10). With no profile, `${DB_URL}` stays unresolved, the driver rejects it, and startup fails, which is the spec's "No profile and no database variables" scenario. Flyway keeps its default location `classpath:db/migration`; with no migration there it logs a warning and the app starts (D17). Nothing sets `spring.jpa.show-sql`, `org.hibernate.SQL`, `org.hibernate.orm.jdbc.bind` or request logging, so the `api-auth-tokens` log rule holds.

### Health endpoint (D13, D14)

In `application.yaml`:

- `management.endpoints.web.exposure.include: health`: only health over HTTP.
- `management.endpoints.web.discovery.enabled: false`: no `/actuator` index page.
- `management.health.defaults.enabled: false` and `management.health.ping.enabled: true`: no database or disk check, so a database outage after startup does not change the answer.
- `management.endpoint.health.show-details: never`, `show-components: never`.
- `management.endpoint.health.probes.enabled: false`: with probes on, the body gains a `groups` field, and the spec requires exactly `{"status":"UP"}`.

The end-to-end test compares the body strictly, so any extra field breaks the build.

### Local database (D3–D8)

`backend/compose.yaml` has one service from the image `postgres:17` (D8), with `POSTGRES_DB`, `POSTGRES_USER` and `POSTGRES_PASSWORD` all `csuporka`, port `5432:5432`, and a named volume for `/var/lib/postgresql/data` so data survives `docker compose down` (only `down -v` deletes it). Names per D23: compose project `csuporka`, service `postgres`, volume `postgres-data`.

### Test setup (D19, D20, D23)

- **Catalog**: `assertk` (`com.willowtreeapps.assertk:assertk`, version `0.28.1` in `[versions]`), `spring-boot-starter-test`, `spring-boot-testcontainers`, `testcontainers-postgresql`, `junit-platform-launcher`; all except AssertK are versioned by the Spring Boot BOM.
- **`csuporka.backend.kotlin.jvm`**: every `Test` task uses the JUnit Platform.
- **`csuporka.backend.spring.module`**: adds the BOM to `testImplementation` and, when `java-test-fixtures` is applied, adds the BOM to `testFixturesApi` and `spring-boot-starter-test` to `testFixturesImplementation` (fixtures such as `PostgresTestConfig` need Spring Boot's test annotations; added during implementation, 2026-12-23); adds `spring-boot-starter-test` and AssertK to `testImplementation` and `junit-platform-launcher` to `testRuntimeOnly`; for every module other than `:common`, adds `testFixtures(project(":common"))` to `testImplementation`.
- **`:common`** applies `java-test-fixtures`. Its fixtures expose `spring-boot-testcontainers` and `testcontainers-postgresql` as `testFixturesApi`, and hold `PostgresTestConfig`: a `@TestConfiguration(proxyBeanMethods = false)` with one `@Bean @ServiceConnection` returning `PostgreSQLContainer("postgres:17")` (Testcontainers 2 package `org.testcontainers.postgresql`). `@ServiceConnection` replaces the datasource settings, so `DB_*` from the environment are never used in tests (spec "Database variables are set").
- **`:app`** test `HealthEndToEndTest`: `@SpringBootTest(webEnvironment = RANDOM_PORT)`, `@Import(PostgresTestConfig::class)`, no profile; a `RestTestClient` bound to `http://localhost:<port>` calls `GET /actuator/health` and expects 200 and `{"status":"UP"}` with `JsonCompareMode.STRICT`. Starting the context runs Flyway against the container, which covers "with its migrations applied".
- Running with no profile in tests keeps them on the base configuration that staging and prod also start from. A `test` profile is not introduced.

### Commands and docs (D21, D22)

- Local run: `docker compose up -d` in `backend/`, then `./gradlew :app:bootRun --args='--spring.profiles.active=local'`, or an IntelliJ run configuration with active profile `local`.
- `backend/README.md` is the how-to for local runs (OrbStack, compose, bootRun, IntelliJ, resetting the database with `docker compose down -v`); the root `README.md` links to it. `backend/AGENTS.md` keeps the rules and points to the README for steps.
- §6 of `backend/AGENTS.md` is rewritten per D21; its other rules (DDL only through Flyway, ask before branch operations, tests never touch Supabase) stay.

## Risks / Trade-offs

- [`./gradlew build` now fails without a container runtime] → OrbStack is a prerequisite in `backend/README.md` and `backend/AGENTS.md` §8; CI runners have Docker.
- [Spring Boot changes a health default, such as probes or groups] → the settings are explicit and the strict body comparison fails the build.
- [`postgres:17` is a moving tag and gets minor updates] → accepted; minor PostgreSQL versions are compatible, and the major version is pinned to match Supabase (D7).
- [Flyway's "no migrations found" warning looks like an error to a reader] → `backend/README.md` mentions it until `be-common` adds the first migration.
- [AssertK 0.28.1 is older than Kotlin 2.5] → newer compilers read older library metadata; if a warning appears with warnings as errors, it is handled during implementation, not by turning off the setting.
- [The Logstash log format has no automated test] → checked by hand once with `--spring.profiles.active=staging` during implementation; there is no test for log output.

## Migration Plan

- Developer machine: install OrbStack (`brew install orbstack`) and start it once before running the build. The existing `backend/.env` is no longer read; the user deletes it if it holds nothing else.
- Servers: none exist yet. `infra-vps` sets `SPRING_PROFILES_ACTIVE` and the `DB_*` variables.
- Rollback: revert the commits; nothing outside the repository changes, except the local Docker volume, which `docker compose down -v` removes.
