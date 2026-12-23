# Backend scaffolding & architecture

| | |
|---|---|
| ID | `be-scaffolding` |
| Area | Backend (Spring Boot) |
| Size | M |
| Wave | 1 |
| Depends on | none |
| Unlocks | `be-common`, `infra-vps` |

## Goal
Spring Boot app as its own Gradle build in `backend/`, opened in IntelliJ IDEA: layering, config profiles (local/staging/prod), PostgreSQL connection (local Docker Postgres, Supabase for envs), Flyway migrations, error handling, logging, health endpoint, CI build + test.

## In scope
- `backend/` as a standalone Gradle build: `settings.gradle.kts` with `includeBuild("../contract")` and the shared version catalog
- Migrate the existing skeleton (one module, Spring Data JDBC) to the modular monolith of `backend/CLAUDE.md`: `:app`, `:common`, one module per capability with its own schema and migrations, on Spring Data JPA
- Config profiles: local, staging, prod
- PostgreSQL: a local Docker Postgres for dev (`backend/compose.yaml`, PostgreSQL 17), Supabase Postgres for environments
- Flyway migration tooling
- Structured logging, health endpoint
- CI: build + test for the backend (GitHub Actions or similar)

## Out of scope
- Security filter chain, JWT verification, users and households tables, error handling, OpenAPI setup (`be-common`)
- Sign-in and tokens (`be-auth`)
- Server provisioning and deployment (`infra-vps`)
- An error tracking service such as Sentry: none before the first production release; the user sets one up after the app goes live (decided 2026-12-23)

## Builds on
- The existing `backend/` skeleton
- Repo layout and shared version catalog from `contract` (this chunk creates `backend/` beside it; the contract dependency is wired once `contract/` exists)

## Provides
- A bootable, testable backend skeleton with DB access and migrations
- The deployable artifact `infra-vps` ships

## Done when
- Boots locally and in CI against Postgres
- Flyway runs at startup with no migration file yet (the first migration, its numbering and schemas come with `be-common`); health endpoint returns OK
- Integration test setup (e.g. Testcontainers) in place

## Decisions from the breakdown
- Kotlin Spring Boot; PostgreSQL hosted on Supabase (DB only, no Supabase Auth)
- CI folded in here; no separate CI/CD chunk
- Developed in IntelliJ IDEA; the build must not depend on the Android Gradle plugin
- Gradle project name `Csuporka-backend` (folder stays `backend/`)
- Package `com.prekogdevs.csuporka.backend`

## Changes
Split into three OpenSpec changes (decided 2026-12-21, `be-scaffolding-build` D1; a fourth, Sentry, was added on 2026-12-23 in `be-scaffolding-database` D2, D15 and dropped the same day):
1. `be-scaffolding-build`: `:app` + `:common` only (business modules come with their chunks), `csuporka.backend.*` convention plugins, shared catalog, Kotlin 2.5.0, Spring Data JPA, the contract as an `api` dependency of `:common`, daemon JDK 25, warnings as errors, no tests, CI on pushes touching `backend/**`, `contract/**`, the catalog or the workflow
2. `be-scaffolding-database`: OrbStack as the container runtime; a local PostgreSQL 17 (Debian image) in `backend/compose.yaml`, started with `docker compose up -d`; profiles `local`, `staging`, `prod` with no default; `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` with no defaults, overridden by the `local` profile; no `.env` import; Flyway at startup with no migration file; a public liveness check at `/actuator/health` answering `{"status":"UP"}` and no other actuator endpoint; Logstash JSON logs on `staging` and `prod`; JUnit 5, AssertK and a shared Testcontainers Postgres in `:common`'s test fixtures, with one end-to-end health test; the Supabase MCP rule in `backend/AGENTS.md` corrected
3. `be-scaffolding-container`: `backend/Dockerfile` built from the repository root (`docker build -f backend/Dockerfile .`): a build stage on `azul-zulu:25-jdk` runs `:app:bootJar` with a BuildKit cache for Gradle and no tests, the runtime stage runs the jar with `java -jar` on `azul-zulu:25-jre-headless` as a non-root user; no profile in the image; `backend/Dockerfile.dockerignore` keeps `.env` files and unrelated folders out; image name `csuporka-backend`; a CI `image` job after the build starts the image with the `local` profile against a throwaway PostgreSQL 17 and checks the health endpoint; registry, tags, platform, JVM memory and deployment are left to `infra-vps`

## Open questions for the deep-dive session
- ~~Persistence approach~~ Answered: Spring Data JPA, Flyway (`backend/CLAUDE.md`)
- ~~Java/Kotlin and Spring Boot versions~~ Answered: Spring Boot 4, Java 25 toolchain (`backend/CLAUDE.md`)
- ~~Containerization format (Dockerfile vs. buildpacks)~~ Answered: a Dockerfile, as the third change (`be-scaffolding-build` D1); its details are settled in `be-scaffolding-container`
- ~~Observability depth (error reporting service?)~~ Answered: no error tracking service before the first production release; the user sets one up after the app goes live (`be-scaffolding-database` D15, changed 2026-12-23); structured JSON logs come with the second change
