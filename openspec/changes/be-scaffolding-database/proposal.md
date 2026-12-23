# Proposal

## Why

The backend builds since `be-scaffolding-build`, but it cannot start: no database, profile or health endpoint is configured, and the build has no test setup. This change makes it boot against PostgreSQL locally and on servers, so `infra-vps` and `be-common` have a running, testable skeleton to build on.

## What Changes

- A local PostgreSQL 17 (Debian image) in `backend/compose.yaml`, started by the developer with `docker compose up -d`, with data kept in a Docker volume. The developer machine gets OrbStack as its container runtime.
- Profiles `local`, `staging` and `prod`, with no default profile. The base configuration reads `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` with no defaults; the `local` profile points at the compose database (`csuporka` / `csuporka` / `csuporka` on `localhost:5432`).
- **BREAKING** (local setup only): `application.yaml` no longer imports `.env`.
- Flyway runs at startup with no migration file yet; the first migration comes with `be-common`.
- A public liveness endpoint at `/actuator/health` answering `{"status":"UP"}`; no other actuator endpoint is exposed.
- Logstash JSON logs on `staging` and `prod`, plain text locally.
- Test setup: JUnit 5, AssertK, a shared Testcontainers Postgres in the test fixtures of `:common`, and one end-to-end health test in `:app`. `./gradlew build` now needs a container runtime.
- `backend/AGENTS.md` §6 is corrected: the Supabase MCP points at the project's only branch, which becomes production; data may be changed freely until the first launch, read only afterwards.
- Docs: `backend/AGENTS.md`, a new `backend/README.md`, the root `README.md`, the `be-scaffolding` chunk (now four changes: build, database, Dockerfile, Sentry) and `OVERVIEW.md`.

## Capabilities

### New Capabilities
- `backend/backend-runtime`: how the backend runs: its profiles, where its database settings come from, the local database, migrations at startup, the health endpoint and the log format.

### Modified Capabilities
- `backend/backend-build`: the build now runs tests against a throwaway PostgreSQL in a container, so building needs a container runtime but still no external database or database setting.

### Contract requirements

- Implements `specs/contract/api-conventions`, "Endpoints outside the API": this change defines the health check's answer and that it needs no token.
- Depends on `specs/contract/api-auth-tokens`, "Logs hold no tokens or personal data": the log setup must not turn on request or SQL parameter logging.
- Depends on `specs/contract/domain-recipe`, "The recipe collection is ordered by name": the reason the local and test databases use the Debian image, whose Hungarian collation matches Supabase's.

## Impact

- `backend/app`: `application.yaml` rewritten, new `application-local.yaml`, `application-staging.yaml`, `application-prod.yaml`; actuator configuration; a new test source set with the health test.
- `backend/common`: new `testFixtures` with the shared Postgres test configuration.
- `backend/build-logic`: test dependencies and JUnit Platform in the convention plugins.
- `gradle/libs.versions.toml`: AssertK, Spring Boot test and Testcontainers libraries.
- New `backend/compose.yaml`.
- CI: the existing `./gradlew build` starts a Postgres container on GitHub's Ubuntu runner; no workflow change.
- Docs as listed above. No contract change, no API endpoint, no migration file.
