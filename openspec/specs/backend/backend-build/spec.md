# backend-build Specification

## Purpose

Defines how the backend is built: its modules and the dependencies allowed between them, where its versions come from, how it consumes the shared contract, how strict compilation is, and which automated check guards it.

## Requirements

### Requirement: The backend builds as its own build

The backend SHALL build with `./gradlew build` inside `backend/`, as a build separate from `contract/` and `mobile/`, without the app being present or built and without any Android SDK.

#### Scenario: Build on a machine without an Android SDK
- **GIVEN** a machine with JDK 25, a running container runtime and no Android SDK
- **WHEN** a developer runs `./gradlew build` inside `backend/`
- **THEN** the build succeeds

#### Scenario: Build without a database
- **GIVEN** a running container runtime, no external database reachable and no database setting provided
- **WHEN** a developer runs `./gradlew build` inside `backend/`
- **THEN** the build succeeds

### Requirement: The backend has an application module and a shared module

The backend SHALL consist of exactly two modules: `:app`, which assembles the runnable application, and `:common`, the shared kernel. A business module SHALL be added only by the chunk that needs it.

#### Scenario: Listing the modules
- **WHEN** a developer lists the projects of the backend build
- **THEN** the list holds `:app` and `:common` and no other module

### Requirement: Modules depend only on the shared module

`:common` SHALL NOT depend on any other backend module. `:app` SHALL be the only module that assembles the application.

#### Scenario: Dependencies of the shared module
- **WHEN** the project dependencies of `:common` are listed
- **THEN** no backend module appears among them

#### Scenario: Dependencies of the application module
- **WHEN** the project dependencies of `:app` are listed
- **THEN** `:common` appears among them

### Requirement: The backend consumes the contract from source

The backend SHALL compile the contract from the sibling `contract/` folder, and every backend module that depends on `:common` SHALL see the contract's types, as required by `specs/contract/contract-build`, requirement "The backend and the app consume the contract from source".

#### Scenario: Contract compiled as part of the backend build
- **WHEN** a developer runs `./gradlew build` inside `backend/`
- **THEN** the contract's JVM output is compiled from `contract/` as part of that build

#### Scenario: A contract change reaches the backend
- **WHEN** a contract type is renamed in `contract/` and a backend module still uses the old name
- **THEN** the backend build fails without any version being published

### Requirement: Library versions come from the shared catalog

The backend SHALL take every library and plugin version from the shared version catalog at `gradle/libs.versions.toml` in the repository root. No build file in `backend/` SHALL state a library or plugin version; the backend's own project version is not one.

#### Scenario: Kotlin version changes in one place
- **WHEN** the Kotlin version in `gradle/libs.versions.toml` is changed
- **THEN** the backend builds with the new Kotlin version, with no edit inside `backend/`

#### Scenario: No library or plugin version in a build file
- **WHEN** the build files in `backend/` are searched for library and plugin version strings
- **THEN** none is found

### Requirement: Backend code compiles without warnings

Backend Kotlin code SHALL NOT compile with any compiler warning.

#### Scenario: Compiler warning
- **WHEN** backend code in any module produces a Kotlin compiler warning
- **THEN** the backend build fails

### Requirement: Backend changes are checked automatically

A push SHALL start an automated `./gradlew build` of the backend when it changes anything in `backend/`, in `contract/`, in the shared version catalog or in the backend's own workflow, and SHALL NOT start it otherwise.

#### Scenario: Push changing the backend
- **WHEN** a push changes a file in `backend/`
- **THEN** the automated backend build runs and reports success or failure on that push

#### Scenario: Push changing the contract
- **WHEN** a push changes a file in `contract/`
- **THEN** the automated backend build runs, and so does the automated contract build

#### Scenario: Push changing only other files
- **WHEN** a push changes only files outside `backend/`, `contract/`, the shared version catalog and the backend's workflow
- **THEN** the automated backend build does not run

### Requirement: Backend tests run against a throwaway database

The backend build SHALL run its tests, and every test that needs a database SHALL use a PostgreSQL 17 started in a container for the test run, never Supabase, the local development database or any configured database setting.

#### Scenario: Database test during the build
- **GIVEN** a running container runtime
- **WHEN** `./gradlew build` runs a test that needs a database
- **THEN** the test uses a PostgreSQL 17 started for the test run, and the container is gone after the build

#### Scenario: Database variables are set
- **GIVEN** `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` point at another database
- **WHEN** `./gradlew build` runs a test that needs a database
- **THEN** the test does not connect to that database

#### Scenario: Automated build
- **WHEN** the automated backend build runs on a push
- **THEN** it runs the same tests against a PostgreSQL 17 started on the build machine

### Requirement: The backend has an end-to-end health test

The backend build SHALL include a test that starts the whole application on a throwaway database, with its migrations applied, and checks the answer of the health endpoint over HTTP, as defined in `specs/backend/backend-runtime`, "The health endpoint reports liveness".

#### Scenario: Health answer changes
- **WHEN** the health endpoint answers anything other than status 200 with exactly `{"status":"UP"}`
- **THEN** the backend build fails
