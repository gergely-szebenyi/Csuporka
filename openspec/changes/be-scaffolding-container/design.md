# Design

## Context

See proposal.md, "Why". The backend is a Gradle build in `backend/` that pulls `../contract` in as an included build and reads the version catalog from `../gradle/libs.versions.toml`, so any build of it needs those three paths of the repository. Its Gradle daemon is pinned to Azul JDK 25; `bootJar` writes `backend/app/build/libs/app-0.0.1-SNAPSHOT.jar` next to a non-runnable `-plain` jar. The `local` profile connects to `localhost:5432` as `csuporka`/`csuporka`. The backend CI workflow has one job, `build`, which runs `./gradlew build` in `backend/` on pushes touching the backend, the contract, the catalog or the workflow. Nothing in the repository builds or runs a container image of the backend yet.

## Goals / Non-Goals

**Goals:**
- One Dockerfile that builds the image from a clean checkout on any machine with a container runtime (amd64 or arm64).
- An automated check that the built image starts and answers the health check.
- The same `docker run` shape locally and in CI, with no change to the application configuration.

**Non-Goals:**
- Fast CI image builds: the CI image build starts with an empty Gradle cache every run.
- A small image at any cost: no distroless, Alpine or jlink runtime.
- Anything that runs the image on a server (see decisions.md, "Out of scope").

## Decisions

### Dockerfile (D2, D3, D4, D6, D8)

```
FROM azul-zulu:25-jdk AS build
WORKDIR /workspace
COPY gradle/libs.versions.toml gradle/
COPY contract contract
COPY backend backend
WORKDIR /workspace/backend
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :app:bootJar --no-daemon --console=plain \
 && find app/build/libs -name '*.jar' ! -name '*-plain.jar' -exec cp {} /workspace/app.jar \;

FROM azul-zulu:25-jre-headless
RUN useradd --system --no-create-home --shell /usr/sbin/nologin csuporka
WORKDIR /opt/csuporka
COPY --from=build /workspace/app.jar app.jar
USER csuporka
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

- **Explicit copies.** The build stage copies only the three paths the backend build needs, not the whole context. The ignore file (below) still matters: it keeps secrets and bulk out of what is sent to the builder at all, and keeps build output from the host out of the copied folders.
- **Jar selection.** `bootJar` writes the runnable jar plus a `-plain` jar. The `find` picks the one that is not `-plain` and copies it to a fixed name, so a version bump in `backend/build.gradle.kts` does not break the Dockerfile and no Gradle file has to change. If a later change adds another jar to that folder, the build fails at `COPY` or copies the wrong file; the CI image check catches both.
- **Gradle daemon JDK.** `gradle-daemon-jvm.properties` asks for Azul 25. The build stage's own JDK is Azul Zulu 25, so Gradle should take it instead of downloading one; if it does download, the build still works through the pinned Linux links, only slower. Checked during implementation (task 2.2).
- **Cache mount.** `/root/.gradle` holds the wrapper distribution, the dependency cache and the downloaded toolchains. The mount keeps them between local builds and never lands in an image layer. The project's own `.gradle/` (configuration cache) lives under `/workspace/backend` and is thrown away with the build stage.
- **No tests.** `:app:bootJar` compiles the contract, `:common` and `:app` but runs no test task (spec: "The image builds with only a container runtime").
- **User.** A system user `csuporka` without home or login shell (D6). The jar belongs to root and is read only for that user, so the backend cannot change its own code.
- **Port.** `EXPOSE 8080` only documents Spring Boot's default port, which the backend does not change. Publishing it is the job of whoever runs the container.
- **No `ENV`.** No `SPRING_PROFILES_ACTIVE` (D5) and no `JAVA_TOOL_OPTIONS` (D13). Without a profile, `DB_URL` stays unresolved and the backend stops at startup, as everywhere else.

### Ignore file (D7)

`backend/Dockerfile.dockerignore` sits next to the Dockerfile; BuildKit uses it in place of a root `.dockerignore` when the build is started with `-f backend/Dockerfile`. It lists:

```
**/.env
**/.env.*
.git
**/.gradle
**/.kotlin
**/build
**/.idea
**/*.iml
**/.DS_Store
mobile
docs
openspec
project-breakdown
**/.claude
**/.agents
```

`openspec`, `project-breakdown`, `.claude` and `.agents` are not in D7's list, but they are planning and agent files no build needs, in the same class as `docs/`. `.idea`, `.claude` and `.agents` match at any depth, because `backend/` and `contract/` have their own (found during implementation, 2026-12-23).

### Running the image (D9, D11)

Locally and in CI the container shares the host's network:

```
docker build -f backend/Dockerfile -t csuporka-backend .
docker run --rm --network host -e SPRING_PROFILES_ACTIVE=local csuporka-backend
```

With `--network host`, `localhost` inside the container is the host, so the `local` profile reaches the compose PostgreSQL on `localhost:5432` unchanged, and the backend answers on `localhost:8080`. OrbStack supports host networking on macOS; GitHub's Ubuntu runners are Linux, where it is native. `backend/README.md` documents these two commands, and that the compose database must be running first.

### CI `image` job (D10)

A second job in `.github/workflows/backend.yml`:

- `needs: build`, `runs-on: ubuntu-latest`, no `working-directory` default: it builds from the repository root.
- A `postgres:17` service container with `POSTGRES_DB`, `POSTGRES_USER` and `POSTGRES_PASSWORD` all `csuporka`, port `5432:5432`, and a `pg_isready` health check so the job waits for the database.
- Steps: checkout; `docker build -f backend/Dockerfile -t csuporka-backend .`; `docker run -d --name backend --network host -e SPRING_PROFILES_ACTIVE=local csuporka-backend`; then a shell loop that calls `curl -fsS http://localhost:8080/actuator/health` every 2 seconds for up to 120 seconds and passes only when the body is exactly `{"status":"UP"}`. On failure it prints `docker logs backend` and fails the job.
- No registry login, no push, no Supabase variable.
- The workflow's `on.push.paths` stay as they are: `backend/Dockerfile` and its ignore file are under `backend/**`.

### Documentation (D12)

- `backend/README.md`: a section "Container image" with the build and run commands above, the note that the compose database must run first, and that the profile is always given at `docker run`.
- `backend/AGENTS.md`: §3 notes the Dockerfile and the CI `image` job; §8 adds the `docker build` and `docker run` commands.
- `docs/breakdown/chunks/02-be-scaffolding.md`: the third change spelled out like the first two. `docs/breakdown/OVERVIEW.md`: the backend line under "Existing foundations" mentions the image if it lists what exists.

## Risks / Trade-offs

- [The CI image build downloads Gradle and every dependency on each run, a few minutes] → Accepted for now; the job runs after `build` and fails nothing else. A BuildKit cache backed by GitHub's cache can be added later without changing the Dockerfile.
- [`25-jdk` and `25-jre-headless` move to new patch releases on their own, so two builds can differ] → Intended (D3). Build, tests and production all stay on Java 25.
- [`--network host` behaves differently on Docker Desktop] → The project uses OrbStack (`be-scaffolding-database` D3) and Linux runners. The README states the OrbStack assumption.
- [The CI check uses the `local` profile, so the `prod` path (JSON logs, `DB_*` variables) is not exercised in a container] → Deferred in decisions.md until before the first production release.
- [Gradle downloads its own Azul JDK in the build stage] → Only slower; task 2.2 checks the build log and records which happened.
- [The image builds the contract's KMP project on Linux and warns that its iOS tasks cannot run] → Harmless, as in the existing CI build.

## Migration Plan

Additive. Nothing runs the image yet; `infra-vps` is the first consumer. Rolling back means deleting the two files and the CI job.
