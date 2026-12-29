# Csuporka backend

Spring Boot backend (Kotlin) for Csuporka. Rules for coding agents are in [AGENTS.md](AGENTS.md);
this file is the how-to for running the backend on a developer machine.

All commands run from `backend/`.

## Prerequisites

- **JDK 25** is not installed by hand. Gradle downloads it (Azul Zulu 25) for its daemon and the
  Kotlin toolchain on the first build (`gradle/gradle-daemon-jvm.properties`); any JDK that can
  start the Gradle wrapper is enough to begin.
- **A container runtime: [OrbStack](https://orbstack.dev)** (`brew install --cask orbstack`, then
  start the app once). The local database runs in a container, and `./gradlew build` starts a
  throwaway PostgreSQL container for the tests, so the build fails while OrbStack is not running.
  Check it with `docker info`.

## Local database

A PostgreSQL 17 database for local runs is described in `compose.yaml`: database, user and
password are all `csuporka`, on `localhost:5432`. These are not secrets: they only work against
this local container.

| What | Command |
|---|---|
| Start it (in the background) | `docker compose up -d` |
| Stop it, keeping the data | `docker compose down` |
| Reset it: stop and delete all data | `docker compose down -v` |
| Open a SQL shell | `docker compose exec postgres psql -U csuporka -d csuporka` |

The data lives in the Docker volume `csuporka_postgres-data` and survives `docker compose down`
and restarts of OrbStack; only `down -v` deletes it. Any database client (IntelliJ's Database
tool, DBeaver, pgAdmin, Postico) connects with the values above.

Tests never use this database: each test run starts its own PostgreSQL container.

## Running the backend

Start the local database first, then the backend with the `local` profile:

```sh
docker compose up -d
./gradlew :app:bootRun --args='--spring.profiles.active=local'
```

It listens on `http://localhost:8080`; `GET /actuator/health` answers `{"status":"UP"}`. Stop it
with Ctrl+C.

In IntelliJ IDEA, run `CsuporkaApplication` with a Spring Boot run configuration whose
**Active profiles** field is `local` (or add `--spring.profiles.active=local` to its program
arguments).

The profile is required. Without one, the backend uses the server configuration, which reads
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `ACCESS_TOKEN_KEY` (the access-token signing key,
Base64, at least 32 bytes: `openssl rand -base64 32`) from the environment, plus `GOOGLE_CLIENT_IDS` and
`APPLE_CLIENT_IDS` (comma-separated, not secret), and it fails to start when any of them is missing. The `local` profile has its own development key. The profiles are:

| Profile | Used on | Database | Log format |
|---|---|---|---|
| `local` | a developer machine | the compose database above | plain text |
| `staging` | the staging server | `DB_*` environment variables (plus `ACCESS_TOKEN_KEY`, `GOOGLE_CLIENT_IDS`, `APPLE_CLIENT_IDS`) | JSON (Logstash) |
| `prod` | the production server | `DB_*` environment variables (plus `ACCESS_TOKEN_KEY`, `GOOGLE_CLIENT_IDS`, `APPLE_CLIENT_IDS`) | JSON (Logstash) |

The backend does not read a `.env` file.

## Container image

`Dockerfile` packages the backend as the image `csuporka-backend`, the artifact the servers run.
Unlike the other commands, the build runs **from the repository root**, because the backend build
also needs `contract/` and the shared version catalog:

```sh
# in the repository root
docker build -f backend/Dockerfile -t csuporka-backend .
```

The build compiles the backend inside Docker (no local JDK needed) and runs no tests. The first
build downloads Gradle and every dependency and takes a few minutes; later builds reuse them.
Which files the build may see is set in `Dockerfile.dockerignore` (`.env` files never).

The image sets no profile: give one every time it starts. To try it against the local database,
start the database first (`docker compose up -d` in `backend/`), then:

```sh
docker run --rm --network host -e SPRING_PROFILES_ACTIVE=local csuporka-backend
```

`--network host` makes `localhost` inside the container the Mac itself, so the `local` profile
finds the database on `localhost:5432` and the backend answers on `http://localhost:8080`
(`GET /actuator/health` gives `{"status":"UP"}`). OrbStack supports this; Docker Desktop may not.
Stop it with Ctrl+C. Without a profile, the container stops at startup.
