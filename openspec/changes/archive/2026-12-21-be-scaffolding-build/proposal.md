# Proposal

## Why

`backend/` is still the single-module Initializr skeleton on Spring Data JDBC. It does not use the shared catalog, it is not wired to `contract/`, and no change checks it automatically. Every later backend chunk builds on the modular layout in `backend/AGENTS.md`, so the build comes first. This is the first of the three changes that make up `be-scaffolding` (D1).

## What Changes

- Replace the single-module build with two modules, `:app` and `:common`, and no business modules (D3, D11). `CsuporkaApplication` and the unchanged `application.yaml` move to `:app`, and the old root `src/` is deleted.
- Add an included `build-logic` build with four convention plugins: `csuporka.backend.kotlin.jvm`, `csuporka.backend.spring.module`, `csuporka.backend.spring.jpa` and `csuporka.backend.spring.application` (D4).
- Swap Spring Data JDBC for Spring Data JPA. Remove the REST client starters and the `io.spring.dependency-management` plugin, and take versions from the Spring Boot BOM as a Gradle platform instead (D5).
- Move every backend version into the shared `gradle/libs.versions.toml`, on Kotlin 2.5.0 and the latest stable Spring Boot 4.x (D6).
- Include `../contract` as a composite build, with `:common` depending on the contract as an `api` dependency (D7).
- Pin the Gradle daemon to JDK 25, and turn on the configuration cache and the build cache (D8). Treat Kotlin warnings as errors in every module (D9).
- Delete the `contextLoads` test. This change adds no test (D10).
- Add a GitHub Actions workflow that runs `./gradlew build` in `backend/` on JDK 25 when a push changes `backend/**`, `contract/**`, the shared catalog or the workflow (D12).
- Update `backend/AGENTS.md`, the `be-scaffolding` chunk, `OVERVIEW.md` and the root `README.md`, and delete the git-ignored `backend/HELP.md` (D13).

After this change the backend compiles but does not start: no database is configured until the second `be-scaffolding` change. Nothing is breaking, because no client or deployment uses the backend yet.

## Capabilities

### New Capabilities

- `backend/backend-build`: how the backend is built. It covers which modules it has and how they depend on each other, where its versions come from, how it consumes the contract, how strict compilation is, and which automated check guards it.

### Modified Capabilities

None.

## Shared Specs

- Implements `specs/contract/contract-build`, requirement "The backend and the app consume the contract from source", scenario "Backend resolves the contract": the backend includes `contract/` and declares a dependency on it.
- Depends on `specs/contract/contract-build`, requirement "Library versions come from the shared catalog": the backend joins the same catalog, so the contract and the backend build with one Kotlin version.

This change adds no `specs/contract/` requirement and changes none.

## Impact

- **Build**: `backend/settings.gradle.kts` and `backend/build.gradle.kts` are replaced. New files: `backend/build-logic/`, `backend/app/build.gradle.kts`, `backend/common/build.gradle.kts`, `backend/gradle.properties`, `backend/gradle/gradle-daemon-jvm.properties`.
- **Code**: `CsuporkaApplication.kt` and `application.yaml` move to `backend/app/`. `backend/src/` is deleted, including `CsuporkaApplicationTests.kt`.
- **Shared catalog**: `gradle/libs.versions.toml` gains the backend's versions, libraries and plugins. The contract build is unaffected.
- **CI**: new `.github/workflows/backend.yml`. A push that changes `contract/**` or the catalog now starts both the contract and the backend workflows.
- **Docs**: `backend/AGENTS.md`, `docs/breakdown/chunks/02-be-scaffolding.md`, `docs/breakdown/OVERVIEW.md`, `README.md`.
- **Running locally**: `./gradlew :app:bootRun` cannot start the server until the second change configures the database. IntelliJ re-imports `backend/` with the contract and `build-logic` as included builds.
