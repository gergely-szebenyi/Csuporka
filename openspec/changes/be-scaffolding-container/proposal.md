# Proposal

## Why

The backend now boots against PostgreSQL, but only from Gradle on a developer machine. `infra-vps` needs a container image it can ship to the server and run, and a check that keeps that image working while the backend grows.

## What Changes

- A new `backend/Dockerfile`, built from the repository root with `docker build -f backend/Dockerfile .`. A build stage on the official `azul-zulu:25-jdk` runs `./gradlew :app:bootJar`, with a BuildKit cache for Gradle's downloads; the tests do not run in the image build. The runtime stage holds only `azul-zulu:25-jre-headless` and the jar, started with `java -jar`.
- The image sets no Spring profile: it is given when the container starts, so one image serves staging and production.
- The app runs as a dedicated non-root system user.
- A new `backend/Dockerfile.dockerignore` keeps `.env` files, `.git`, build output, Gradle and Kotlin caches, IDE files, `mobile/` and `docs/` out of the build.
- The image is called `csuporka-backend`.
- A new `image` job in the backend CI workflow runs after the build and tests pass. It builds the image, starts it with the `local` profile next to a throwaway PostgreSQL 17, and checks that `/actuator/health` answers exactly `{"status":"UP"}`. It pushes the image nowhere.
- Docs: `backend/README.md` (building and running the image locally), `backend/AGENTS.md` (§3, §8), the third change in the `be-scaffolding` chunk, and the backend line of `OVERVIEW.md`.

## Capabilities

### New Capabilities
- `backend/backend-container`: how the backend is packaged as a container image: what goes into it, which Java and user run it, how the profile reaches it, and the automated check that the image starts.

### Modified Capabilities
None. The CI job runs in the existing backend workflow, so it starts on the pushes `backend/backend-build`, "Backend changes are checked automatically", already names; `backend/Dockerfile` is inside `backend/`.

### Contract requirements

- Depends on `specs/contract/api-conventions`, "Endpoints outside the API": the image check calls the health endpoint without a token.
- No `specs/contract/` requirement is added or implemented. The container check relies on `specs/backend/backend-runtime`, "The health endpoint reports liveness" and "The local profile uses the local database".

## Impact

- New files: `backend/Dockerfile`, `backend/Dockerfile.dockerignore`.
- CI: `.github/workflows/backend.yml` gains the `image` job.
- Docs as listed above.
- No change to Gradle files, application configuration, the contract, the API or the database. Registry, version tags, build platform, JVM memory, health checks on the server and deployment stay with `infra-vps`; Sentry is the fourth `be-scaffolding` change.
