# Tasks

## 1. Prerequisites

- [x] 1.1 The user installs OrbStack (`brew install orbstack`) and starts it once (D3); verify that `docker info` succeeds and `docker compose version` prints a version
- [x] 1.2 Add `assertk` (version `0.28.1` in `[versions]`), `spring-boot-starter-test`, `spring-boot-testcontainers`, `testcontainers-postgresql` and `junit-platform-launcher` to `gradle/libs.versions.toml`, with no version on the BOM-managed ones; verify `./gradlew build` in `backend/` and `./gradlew jvmJar` in `contract/` still pass

## 2. Local database

- [x] 2.1 Create `backend/compose.yaml` per design ("Local database") and D23: project `csuporka`, service `postgres` from `postgres:17`, database, user and password `csuporka`, port `5432:5432`, volume `postgres-data`; verify `docker compose up -d` starts container `csuporka-postgres-1` and `docker compose exec postgres psql -U csuporka -d csuporka -c 'select version()'` reports PostgreSQL 17
- [x] 2.2 Verify the data survives a restart: create a table with one row, run `docker compose down` and `docker compose up -d`, and see the row; then drop the table
- [x] 2.3 Verify a Hungarian ICU collation exists: `select collname from pg_collation where collname like 'hu%'` returns at least `hu-x-icu`
- [x] 2.4 Create `backend/README.md` with the prerequisites (JDK 25 through the Gradle daemon toolchain, OrbStack) and the local database section (start, stop, reset with `docker compose down -v`); verify the documented commands run as written

## 3. Profiles and database configuration

- [x] 3.1 Rewrite `app/src/main/resources/application.yaml`: keep the application name, remove the `.env` import, add the `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` references with no default; verify no `spring.config.import` remains in `backend/`
- [x] 3.2 Add `application-local.yaml` with the local datasource values (D6); verify that with the compose database running, `./gradlew :app:bootRun --args='--spring.profiles.active=local'` starts with no `DB_*` variable set, Flyway logs that it found no migration, and the log is plain text
- [x] 3.3 Verify that `./gradlew :app:bootRun` with no profile and no `DB_*` variable fails to start
- [x] 3.4 Add `application-staging.yaml` and `application-prod.yaml`, each with `logging.structured.format.console: logstash`; verify that bootRun with `--spring.profiles.active=staging` and `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` pointing at the compose database starts and logs JSON lines with `@timestamp`, `level`, `logger_name` and `message`, and that no SQL statement appears in the log
- [x] 3.5 Verify that bootRun with `--spring.profiles.active=prod` and `DB_PASSWORD` unset fails to start
- [x] 3.6 Document running the backend locally in `backend/README.md` (`bootRun` with the `local` profile, the IntelliJ run configuration with active profile `local`, the Flyway "no migrations found" warning) and update `backend/AGENTS.md` §8 (commands) and §9 (no `.env`, the `DB_*` variables, the three profiles); verify the README's run command works as written

## 4. Test setup and health endpoint

- [x] 4.1 Extend the convention plugins per design ("Test setup"): JUnit Platform for every `Test` task in `csuporka.backend.kotlin.jvm`; in `csuporka.backend.spring.module` the BOM on `testImplementation`, and when `java-test-fixtures` is applied the BOM on `testFixturesApi` and `spring-boot-starter-test` on `testFixturesImplementation`, `spring-boot-starter-test` and AssertK on `testImplementation`, `junit-platform-launcher` on `testRuntimeOnly`, and `:common`'s test fixtures on every other module's `testImplementation`; verify `./gradlew -p build-logic build` and `./gradlew build` pass
- [x] 4.2 Apply `java-test-fixtures` to `:common` and add `PostgresTestConfig` (D23) with a `@ServiceConnection` `PostgreSQLContainer("postgres:17")` bean; verify `./gradlew :common:compileTestFixturesKotlin` passes with no warning
- [x] 4.3 Add the management settings to `application.yaml` per design ("Health endpoint"): only health exposed, no discovery page, only the ping indicator, no details or components, probes off
- [x] 4.4 Add `HealthEndToEndTest` (D20, D23) in `:app`: whole app on a random port with `PostgresTestConfig`, `GET /actuator/health` expects 200 and exactly `{"status":"UP"}` with strict JSON comparison; verify `./gradlew build` passes and the test report lists the test as run, not skipped
- [x] 4.5 Verify the strict comparison catches an extra field: temporarily set `management.endpoint.health.probes.enabled: true`, see `./gradlew build` fail, then revert
- [x] 4.6 Verify the remaining health and management scenarios with a temporary test, then delete it: `GET /actuator` and `GET /actuator/env` do not return an index or configuration, and after the test container is stopped `GET /actuator/health` still answers 200 `{"status":"UP"}`
- [x] 4.7 Verify tests ignore database variables: `DB_URL=jdbc:postgresql://localhost:1/none DB_USERNAME=x DB_PASSWORD=x ./gradlew test --rerun-tasks` passes
- [x] 4.8 Update `backend/AGENTS.md` §3 (current state: profiles, health endpoint, test fixtures in `:common`) and §7 (database tests use `PostgresTestConfig` from `:common`'s test fixtures; the build needs a running container runtime); verify the named class and paths exist

## 5. Project rules and planning docs

- [x] 5.1 Rewrite `backend/AGENTS.md` §6 per D21: the MCP points at the Supabase project's `main` branch, which becomes production; free data changes until the first production launch, read only with the user's permission for every change afterwards; DDL only through Flyway, branch operations only after asking, tests never touch Supabase; verify that the word "dev project" no longer appears in §6
- [x] 5.2 Update `docs/breakdown/chunks/02-be-scaffolding.md`: "Changes" lists four changes (`be-scaffolding-build`, `be-scaffolding-database`, Dockerfile, Sentry) with this change's content; the local database is a compose Postgres; "Done when" names Flyway running with no migration file instead of an empty migration; the error-tracking question is answered (Sentry, fourth change); verify by reading the file against D2, D15 and D17
- [x] 5.3 Update the backend line in `docs/breakdown/OVERVIEW.md` "Existing foundations" and add a link to `backend/README.md` in the root `README.md`; verify the link resolves to the file

## 6. Integration check

- [x] 6.1 Run `./gradlew clean build` in `backend/` with the compose database stopped (`docker compose stop`) and OrbStack running; verify it passes, which shows the test uses its own container and not the local database
- [x] 6.2 Run `openspec validate be-scaffolding-database --strict`; verify the change is valid

## Workflow follow-up

- Suggest the commits and run each only after the user confirms it; the user pushes.
- After the push, check that the backend CI run on GitHub passes with the Testcontainers test.
- Archive the change and sync `backend/backend-runtime` and `backend/backend-build` into the main specs.
