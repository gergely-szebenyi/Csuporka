# Decisions: be-scaffolding-database

Chunk: be-scaffolding
Confirmed by the user on 2026-12-23.

## Summary

This is the second of four `be-scaffolding` changes. It makes the backend boot against PostgreSQL: a local Docker Postgres started from a compose file, `local`, `staging` and `prod` profiles, `DB_*` environment variables, Flyway configured without a migration file, a public liveness health endpoint, JSON logs on staging and prod, and the backend's test setup with one end-to-end health test on a Testcontainers Postgres. It also corrects the Supabase MCP rule in `backend/AGENTS.md`, because the MCP points at the project that becomes production.

## Decisions

### D1: Change name

- **Question**: What is the second `be-scaffolding` change called?
- **Decision**: `be-scaffolding-database`.
- **Alternatives**: `be-scaffolding-runtime`; `be-scaffolding-boot`.
- **Why**: not given
- **Depends on**: none

### D2: Order of the remaining changes

- **Question**: In what order do the remaining `be-scaffolding` changes come?
- **Decision**: The chunk now has four changes: `be-scaffolding-build` (done), this change, then the Dockerfile, then Sentry (D15).
- **Alternatives**: Sentry before the Dockerfile.
- **Why**: `infra-vps` needs the Dockerfile; Sentry blocks nothing.
- **Depends on**: D15
- **Changed**: 2026-12-23, after this change was archived: Sentry is dropped (D15), so the chunk has three changes and ends with the Dockerfile.

### D3: Container runtime on the development machine

- **Question**: Which container runtime runs Testcontainers and the local Postgres on the Mac (M1 Pro)?
- **Decision**: OrbStack, installed by the user (`brew install orbstack`) before implementation.
- **Alternatives**: Docker Desktop; Colima; none, with database tests running only in CI.
- **Why**: not given
- **Depends on**: none

### D4: Database for local runs

- **Question**: Which database does the app use when it runs on the developer's machine?
- **Decision**: A local Docker Postgres. The Supabase project is on the free plan with only its `main` branch, which becomes production, so there is no Supabase dev database.
- **Alternatives**: the Supabase project; both, switchable.
- **Why**: The user has no Supabase dev environment, and wants to learn some Docker.
- **Depends on**: D3

### D5: Starting the local Postgres

- **Question**: How is the local Postgres started?
- **Decision**: A `backend/compose.yaml` describes it; the user starts it with `docker compose up -d`. Its data lives in a Docker volume and survives restarts.
- **Alternatives**: Spring Boot's Docker Compose support starting it on `bootRun`; Testcontainers at development time (`bootTestRun`), losing data on every start.
- **Why**: not given
- **Depends on**: D4

### D6: Local database credentials

- **Question**: What database, user, password and port does the local Postgres use?
- **Decision**: Database, user and password are all `csuporka`, on `localhost:5432`. They are not secrets and are written in `compose.yaml` and `application-local.yaml`.
- **Alternatives**: the same on port 5433; the image defaults `postgres`/`postgres`/`postgres`.
- **Why**: not given
- **Depends on**: D5

### D7: Postgres version

- **Question**: Which Postgres major version do the local and test databases run?
- **Decision**: 17.
- **Alternatives**: check the Supabase dashboard; check through the Supabase MCP.
- **Why**: New Supabase projects start on Postgres 17.
- **Depends on**: none

### D8: Postgres image variant

- **Question**: Which Postgres image runs locally and in tests?
- **Decision**: `postgres:17` (Debian), for both.
- **Alternatives**: `postgres:17-alpine`.
- **Why**: Recipe lists are sorted by Hungarian collation; the Debian image uses glibc and ICU like Supabase, while Alpine's musl has weak locale support.
- **Depends on**: D7

### D9: Profiles

- **Question**: Which Spring profiles exist?
- **Decision**: `local`, `staging` and `prod`, as the chunk says.
- **Alternatives**: `local` and `prod`, with staging running `prod`; `dev` and `prod`.
- **Why**: not given
- **Depends on**: none

### D10: Starting without a profile

- **Question**: What happens when the app starts with no active profile?
- **Decision**: There is no default profile. The app runs on the base configuration, which needs the `DB_*` variables and fails to start without them. Local runs (IntelliJ, `bootRun`) set the `local` profile.
- **Alternatives**: `local` as the default profile; a startup check that stops the app when no profile is set.
- **Why**: not given
- **Depends on**: D9, D11

### D11: Database environment variables

- **Question**: What are the database connection environment variables called?
- **Decision**: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, referenced in the base `application.yaml` with no default values; the `local` profile overrides them with the values of D6.
- **Alternatives**: `SPRING_DATASOURCE_*`; `POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASSWORD`.
- **Why**: not given
- **Depends on**: none

### D12: The `.env` import

- **Question**: Does `application.yaml` keep importing `.env`?
- **Decision**: No. The import is removed: the local profile holds every local value and the servers get real environment variables. The `.env` line stays in `.gitignore`; the user deletes the existing file if it is no longer needed.
- **Alternatives**: keep it, pointing at `backend/.env`; move it to `backend/app/.env`.
- **Why**: not given
- **Depends on**: D6, D11

### D13: Health endpoint contents

- **Question**: What does the health endpoint check?
- **Decision**: Liveness only: the answer is `{"status":"UP"}`, with no database check and no details.
- **Alternatives**: liveness plus a database check; the same with details.
- **Why**: not given. An unreachable database already stops the app at startup, because Flyway connects then.
- **Depends on**: none

### D14: Health endpoint path

- **Question**: Where is the health endpoint served?
- **Decision**: `/actuator/health`, without a token. No other actuator endpoint is exposed.
- **Alternatives**: `/health`.
- **Why**: not given
- **Depends on**: D13

### D15: Error tracking

- **Question**: Should the backend report errors to an error tracking service (open question of the chunk)?
- **Decision**: Yes, Sentry, in its own change after the Dockerfile change, with its own interview.
- **Alternatives**: none in v1; decide in `infra-vps`; Sentry in this change; Sentry with the Dockerfile.
- **Why**: Keeps this change small.
- **Depends on**: none
- **Changed**: 2026-12-23, after this change was archived: no error tracking service before the first production release; the user sets one up after the app goes live. The Sentry change is dropped from the plan.

### D16: Log format

- **Question**: In what format does the app log?
- **Decision**: Spring Boot's structured Logstash JSON on the `staging` and `prod` profiles; Boot's default text locally.
- **Alternatives**: text everywhere; JSON everywhere; ECS or GELF as the JSON format.
- **Why**: not given
- **Depends on**: D9

### D17: Migration file

- **Question**: Does this change add a migration file?
- **Decision**: No. Flyway is configured and runs at startup, but no migration file is added. The first migration, the numbering and the schemas come with `be-common`. The chunk's "Done when" is updated to match.
- **Alternatives**: an empty `V1` migration now.
- **Why**: Numbering and schema naming are settled in `be-common` (`docs/breakdown/OVERVIEW.md`), and an applied migration must not be renamed later.
- **Depends on**: none

### D18: General Spring settings

- **Question**: Does this change set virtual threads and turn off open-in-view?
- **Decision**: Neither. They are decided when the first entity or endpoint arrives.
- **Alternatives**: both; only open-in-view off.
- **Why**: not given
- **Depends on**: none

### D19: Test libraries and shared test setup

- **Question**: Which assertion library do backend tests use, and where does the shared test Postgres live?
- **Decision**: JUnit 5 with AssertK. The shared Testcontainers Postgres configuration lives in the test fixtures of `:common`.
- **Alternatives**: AssertJ; kotlin.test.
- **Why**: The backend skills use AssertK, so their examples apply as they are.
- **Depends on**: D8

### D20: Tests in this change

- **Question**: Which tests does this change add?
- **Decision**: One end-to-end test: it starts the whole app on a Testcontainers Postgres (so Flyway runs) and calls `/actuator/health` over HTTP, expecting exactly `{"status":"UP"}`.
- **Alternatives**: the same plus a Flyway history check; only a context-load test.
- **Why**: Covers the chunk's "Done when".
- **Depends on**: D13, D14, D19

### D21: Supabase MCP rule

- **Question**: What should `backend/AGENTS.md` §6 say, now that the MCP points at the project's only branch?
- **Decision**: The MCP points at the Supabase project's `main` branch, which becomes production. The app is not live yet, so until the first production launch data may be changed freely through the MCP; from that launch on, it is read only and every change needs the user's permission. Schema changes (DDL) go only through Flyway migrations, as before.
- **Alternatives**: read only from now on; keep the current wording with only "dev" replaced; remove the MCP from `.mcp.json`.
- **Why**: The app is not live, so production is the development database for now.
- **Changed**: 2026-12-23, after implementation: project configuration may also be changed freely until then, and "launch" means the first production release (the app in the stores, with real users). Confirmed by the user.
- **Depends on**: D4

### D22: Documentation

- **Question**: Which documents does this change update?
- **Decision**: `backend/AGENTS.md` (§3 current state, §6 per D21, §7 where the shared test Postgres lives, §8 commands with `docker compose up -d` and the `local` profile, §9 no `.env` and the `DB_*` variables); `docs/breakdown/chunks/02-be-scaffolding.md` (four changes, error tracking answered, "Done when" without a migration file) and the backend line of `docs/breakdown/OVERVIEW.md`; a new `backend/README.md` on running the backend locally; and the root `README.md`, which points to it.
- **Alternatives**: any subset of these.
- **Why**: not given
- **Depends on**: D2, D5, D12, D15, D17, D21

### D23: Names of the local database and the test classes

- **Question**: What are the compose project, service and volume called, and the shared test configuration and the health test? (Asked while writing the design, 2026-12-23.)
- **Decision**: Compose project `csuporka`, service `postgres`, volume `postgres-data` (container `csuporka-postgres-1`). In code: `PostgresTestConfig` for the shared test Postgres and `HealthEndToEndTest` for the health test.
- **Alternatives**: no project name (container `backend-postgres-1`); service `csuporka-db` with volume `csuporka-db-data`.
- **Why**: not given
- **Depends on**: D5, D19, D20

### D24: Hibernate schema generation

- **Question**: What does Hibernate do with the schema (`ddl-auto`) while there is no entity? (Asked while writing the design, 2026-12-23.)
- **Decision**: Nothing is set; Spring Boot's default for a real database (`none`) applies. `be-common` decides it with the first entity. Flyway owns the schema either way.
- **Alternatives**: `validate` now.
- **Why**: With no entity, no setting has an effect.
- **Depends on**: D17

## Facts

- No container runtime is installed on the development machine (no `docker`, `orbstack`, `colima` or `podman` on the path, no Docker or OrbStack app); Homebrew is — source: `command -v`, `/Applications`.
- The machine is an Apple M1 Pro on macOS 15.7.3 — source: `sysctl`, `sw_vers`.
- `application.yaml` holds only the application name and `optional:file:.env[.properties]` — source: `backend/app/src/main/resources/application.yaml`.
- `.mcp.json` configures the Supabase MCP for one project ref — source: `.mcp.json`; the project has only its `main` branch, on the free plan — source: the user.
- New Supabase projects default to Postgres 17 — source: Supabase changelog, "Self-hosted Supabase: upgrading from PG 15 to 17".
- Sentry supports Spring Boot 4 through `io.sentry:sentry-spring-boot-4` — source: Sentry's Spring Boot guide, Maven Central.
- Endpoints outside `/api`, such as the health check, are defined by the chunk that adds them — source: `openspec/specs/contract/api-conventions`, "Endpoints outside the API".
- Logs must not hold tokens or personal data, including SQL parameter logging — source: `openspec/specs/contract/api-auth-tokens`, "Logs hold no tokens or personal data".
- Recipe lists are sorted by Hungarian collation (CLDR locale `hu`) — source: `openspec/specs/contract/domain-recipe`, "The recipe collection is ordered by name".
- Test setup belongs to this change — source: `be-scaffolding-build` D14.
- The backend CI runs `./gradlew build` on GitHub's Ubuntu runners, which include Docker — source: `.github/workflows/backend.yml`.

## Out of scope

- Staging and production database connections, Supabase per environment, connection pooling mode (`infra-vps`).
- The security rule that keeps the health endpoint public once a filter chain exists, migration numbering and schema naming, the first migration (`be-common`).
- The Dockerfile (third `be-scaffolding` change) and Sentry (fourth `be-scaffolding` change).
- Virtual threads and open-in-view (D18).
- Not applicable: user flows, validation, screen states, households, dates, data lifecycle, Android/iOS differences, user-facing text; the contract does not change.

## Deferred

None
