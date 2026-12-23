# backend-container Specification

## Purpose

Defines how the backend is packaged as a container image: how the image is built, what goes into it, which Java and which user run the backend in it, how the profile reaches it, and the automated check that the image starts.

## Requirements

### Requirement: The image builds with only a container runtime

The backend image SHALL build from the repository root with `docker build -f backend/Dockerfile .`, on a machine that has a container runtime and no JDK, without any database or database setting. The image build SHALL compile the backend and the contract from source and SHALL run no test; the tests run in the backend build.

#### Scenario: Build on a machine without a JDK
- **GIVEN** a machine with a running container runtime and no JDK
- **WHEN** a developer runs `docker build -f backend/Dockerfile -t csuporka-backend .` in the repository root
- **THEN** the image `csuporka-backend` is built

#### Scenario: Build without a database
- **GIVEN** no database is reachable and no `DB_URL`, `DB_USERNAME` or `DB_PASSWORD` is set
- **WHEN** the image is built
- **THEN** the build succeeds

#### Scenario: No test runs in the image build
- **WHEN** the image is built
- **THEN** no backend test runs during the build

### Requirement: The image build sees no local secrets or unrelated folders

The image build SHALL NOT receive any `.env` file, the git history, local build output, IDE files, `mobile/` or `docs/`, and none of them SHALL end up in the image.

#### Scenario: A local `.env` file exists
- **GIVEN** a `.env` file in the repository root or in `backend/`
- **WHEN** the image is built
- **THEN** the file is not available to the build and is not in the image

#### Scenario: App and docs files
- **WHEN** the image is built
- **THEN** no file from `mobile/` or `docs/` is available to the build

### Requirement: The image runs the backend on a Java 25 runtime

The image SHALL run the backend on a Java 25 runtime of the same distribution the backend build and its automated check use, and SHALL hold no Java compiler.

#### Scenario: Java in the image
- **WHEN** the Java version inside the image is printed
- **THEN** it reports Java 25 of that distribution

#### Scenario: No compiler
- **WHEN** `javac` is looked up inside the image
- **THEN** it is not found

### Requirement: The profile is chosen when the container starts

The image SHALL set no Spring profile. The profile SHALL be given when the container starts, so the same image serves `local`, `staging` and `prod`, as defined in `specs/backend/backend-runtime`, "The backend has local, staging and prod profiles".

#### Scenario: Start without a profile
- **GIVEN** no profile and no `DB_URL`, `DB_USERNAME` or `DB_PASSWORD` is given to the container
- **WHEN** the container starts
- **THEN** the backend stops at startup and the container exits with a failure

#### Scenario: Start with the local profile
- **GIVEN** the local development database is reachable at the `local` profile's address
- **WHEN** the container starts with the `local` profile
- **THEN** the backend starts and `GET /actuator/health` answers 200 with exactly `{"status":"UP"}`

### Requirement: The backend in the container does not run as root

The backend process in the container SHALL run as a dedicated system user that is not root and cannot log in.

#### Scenario: User of the backend process
- **WHEN** the user of the running backend process is checked inside the container
- **THEN** it is not root

### Requirement: The image is checked automatically

When the automated backend build passes on a push, an automated check SHALL build the image, start it with the `local` profile next to a PostgreSQL 17 started for the check, and require `GET /actuator/health` to answer 200 with exactly `{"status":"UP"}`. The check SHALL NOT run when the build fails, SHALL push the image nowhere and SHALL never connect to Supabase.

#### Scenario: Image starts
- **GIVEN** the automated backend build passed on a push
- **WHEN** the image check runs
- **THEN** it builds the image, starts it against a PostgreSQL 17 started for the check, and passes when the health endpoint answers 200 with exactly `{"status":"UP"}`

#### Scenario: Image does not start
- **WHEN** the image fails to build, or the container does not answer the health endpoint with exactly `{"status":"UP"}` in time
- **THEN** the check fails and reports the failure on that push

#### Scenario: Backend build fails
- **WHEN** the automated backend build fails on a push
- **THEN** the image check does not run

#### Scenario: Nothing is published
- **WHEN** the image check finishes
- **THEN** the image has not been pushed to any registry
