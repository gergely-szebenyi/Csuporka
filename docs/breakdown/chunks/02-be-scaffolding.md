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
- PostgreSQL: local Docker Postgres for dev, Supabase Postgres for environments
- Flyway migration tooling
- Structured logging, health endpoint
- CI: build + test for the backend (GitHub Actions or similar)

## Out of scope
- Security filter chain, JWT verification, users and households tables, error handling, OpenAPI setup (`be-common`)
- Sign-in and tokens (`be-auth`)
- Server provisioning and deployment (`infra-vps`)

## Builds on
- The existing `backend/` skeleton
- Repo layout and shared version catalog from `contract` (this chunk creates `backend/` beside it; the contract dependency is wired once `contract/` exists)

## Provides
- A bootable, testable backend skeleton with DB access and migrations
- The deployable artifact `infra-vps` ships

## Done when
- Boots locally and in CI against Postgres
- Empty migration applied, health endpoint returns OK
- Integration test setup (e.g. Testcontainers) in place

## Decisions from the breakdown
- Kotlin Spring Boot; PostgreSQL hosted on Supabase (DB only, no Supabase Auth)
- CI folded in here; no separate CI/CD chunk
- Developed in IntelliJ IDEA; the build must not depend on the Android Gradle plugin
- Gradle project name `Csuporka-backend` (folder stays `backend/`)
- Package `com.prekogdevs.csuporka.backend`

## Changes
Split into three OpenSpec changes (decided 2026-12-21, `be-scaffolding-build` D1):
1. `be-scaffolding-build`: `:app` + `:common` only (business modules come with their chunks), `csuporka.backend.*` convention plugins, shared catalog, Kotlin 2.5.0, Spring Data JPA, the contract as an `api` dependency of `:common`, daemon JDK 25, warnings as errors, no tests, CI on pushes touching `backend/**`, `contract/**`, the catalog or the workflow
2. Runtime: profiles, database connection, Flyway configuration, health endpoint, logging, Testcontainers test and the build's test setup. Open: there is no container runtime on the development machine yet
3. Dockerfile

## Open questions for the deep-dive session
- ~~Persistence approach~~ Answered: Spring Data JPA, Flyway (`backend/CLAUDE.md`)
- ~~Java/Kotlin and Spring Boot versions~~ Answered: Spring Boot 4, Java 25 toolchain (`backend/CLAUDE.md`)
- ~~Containerization format (Dockerfile vs. buildpacks)~~ Answered: a Dockerfile, as the third change (`be-scaffolding-build` D1); its details are settled there
- Observability depth (error reporting service?)
