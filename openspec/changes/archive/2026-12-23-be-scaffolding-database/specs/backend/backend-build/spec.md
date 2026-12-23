# Spec Delta

## MODIFIED Requirements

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

## ADDED Requirements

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
