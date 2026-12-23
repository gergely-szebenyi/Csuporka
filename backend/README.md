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
`DB_URL`, `DB_USERNAME` and `DB_PASSWORD` from the environment, and it fails to start when they
are missing. The profiles are:

| Profile | Used on | Database | Log format |
|---|---|---|---|
| `local` | a developer machine | the compose database above | plain text |
| `staging` | the staging server | `DB_*` environment variables | JSON (Logstash) |
| `prod` | the production server | `DB_*` environment variables | JSON (Logstash) |

The backend does not read a `.env` file.

At startup Flyway logs `WARN ... No migrations found. Are your locations set up correctly?`.
That is expected until the first migration is added (chunk `be-common`); the backend still
starts.
