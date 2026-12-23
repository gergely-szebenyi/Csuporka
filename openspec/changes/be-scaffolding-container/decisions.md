# Decisions: be-scaffolding-container

Chunk: be-scaffolding
Confirmed by the user on 2026-12-23.

## Summary

This is the third of four `be-scaffolding` changes. It adds `backend/Dockerfile`, which builds the backend jar inside Docker and packages it on an Azul Zulu 25 JRE as a non-root image named `csuporka-backend`, with no Spring profile built in. A new CI job builds the image after the tests pass, starts it with the `local` profile against a throwaway PostgreSQL 17 and checks the health endpoint. Registry, tags, platform, memory settings and deployment stay with `infra-vps`.

## Decisions

### D1: Change name

- **Question**: What is this change called?
- **Decision**: `be-scaffolding-container`.
- **Alternatives**: `be-scaffolding-docker`; `be-scaffolding-image`.
- **Why**: not given; it is the candidate `be-scaffolding-build` D1 named, and it names what the change produces.
- **Depends on**: none

### D2: Where the jar is built

- **Question**: Is the jar built inside Docker, or on the host and copied in?
- **Decision**: Inside Docker, in a two-stage build. The build context is the repository root, because the backend build includes `../contract` and reads `../gradle/libs.versions.toml`. The build stage runs only `./gradlew :app:bootJar`. The tests do not run in the image build; they need a container runtime and already run in the CI `build` job. The runtime stage holds only the JRE and the jar.
- **Alternatives**: `./gradlew bootJar` on the host or in CI, with the Dockerfile copying the finished jar.
- **Why**: not given; `docker build` alone produces the image on any machine, without a JDK on it.
- **Depends on**: none

### D3: Base images

- **Question**: Which Java runtime is the image based on, and how exactly is its version pinned?
- **Decision**: The Docker Official Image `azul-zulu`, on major version 25: `25-jdk` for the build stage and `25-jre-headless` for the runtime stage, both on Debian 13. The tag names only the major version, so each build picks up the latest Java 25 patch.
- **Alternatives**: Eclipse Temurin 25 JRE, as the bootcamp uses; BellSoft Liberica 25, as the Spring Boot 4.2 docs use; Azul's own repository `azul/zulu-openjdk`; an exact patch version such as `25.0.5-jre`; the full `25-jre` with the graphics libraries.
- **Why**: The Gradle daemon and CI already run Azul Zulu 25 (`be-scaffolding-build` D17), so build, tests and production use the same Java. The official image is vetted and rebuilt with security fixes by Docker. The major-version tag brings security fixes without manual bumps. A server backend needs no graphics libraries, and the headless image is smaller with fewer packages to patch.
- **Depends on**: D2
- **Changed**: 2026-12-23, while writing the design: the runtime tag is `25-jre-headless` instead of `25-jre`, after the tag list showed the headless variant. Confirmed by the user.

### D4: Jar layout in the image

- **Question**: How does the backend go into the image?
- **Decision**: As one executable jar, started with `java -jar`. No layered extraction and no AOT cache.
- **Alternatives**: Spring Boot's layered extraction (`-Djarmode=tools extract --layers`); layers plus a JDK 25 AOT cache, whose training run starts the app at build time and so would need a database, because Flyway connects at startup.
- **Why**: not given; the simplest form, as the bootcamp does.
- **Depends on**: D2

### D5: Spring profile in the image

- **Question**: Does the image set a Spring profile?
- **Decision**: No. The profile is given when the container starts (`SPRING_PROFILES_ACTIVE`), so the same image runs on staging and production. Without a profile the app fails to start, as everywhere else (`be-scaffolding-database`).
- **Alternatives**: `prod` built in, as the bootcamp does, overridden on staging.
- **Why**: not given; it keeps the no-default-profile rule and one image for both environments.
- **Depends on**: none

### D6: User in the container

- **Question**: Which user runs the app inside the container?
- **Decision**: A dedicated system user without login or home directory, not root.
- **Alternatives**: root, the image default.
- **Why**: not given; someone who breaks into the app does not get root in the container.
- **Depends on**: none

### D7: Location of the Dockerfile and its ignore file

- **Question**: Where does the Dockerfile live?
- **Decision**: `backend/Dockerfile`, built from the repository root with `docker build -f backend/Dockerfile .`. Its ignore list is `backend/Dockerfile.dockerignore`, next to it. The list always excludes `.env` files, `.git`, build output, Gradle and Kotlin caches, IDE files, `mobile/` and `docs/`.
- **Alternatives**: `Dockerfile` and `.dockerignore` in the repository root.
- **Why**: not given; the file stays with the backend and the root stays clean.
- **Depends on**: D2

### D8: Gradle cache in the image build

- **Question**: Does the Docker build keep Gradle's downloads between builds?
- **Decision**: Yes, through a BuildKit cache mount on the Gradle home. The cache never ends up in the image.
- **Alternatives**: no cache, so every build downloads Gradle and all dependencies again.
- **Why**: not given; builds after the first are much faster.
- **Depends on**: D2

### D9: Image name

- **Question**: What is the locally built image called?
- **Decision**: `csuporka-backend`. The registry prefix and the version tags belong to `infra-vps`.
- **Alternatives**: `csuporka`.
- **Why**: not given; it matches the Gradle project name `Csuporka-backend` and the compose project `csuporka`.
- **Depends on**: none

### D10: Image check in CI

- **Question**: Does CI build the image, and how far does it check it?
- **Decision**: A new `image` job in the backend workflow runs only after the `build` job passes (`needs: build`). It builds the image, starts it with the `local` profile next to a throwaway PostgreSQL 17 that has the `local` profile's database, user and password, and checks that `/actuator/health` answers exactly `{"status":"UP"}`. It pushes the image nowhere. It never touches Supabase.
- **Alternatives**: for the job: a parallel job, or extra steps in the `build` job. For the check: building only. For the profile: `prod` or `staging` with `DB_*` variables. For pushing: build and push to GHCR.
- **Why**: The user develops locally and nothing goes to production for one or two months, so the `local` profile is enough until then; a `prod` check comes before the release (see Deferred). Pushing is part of deployment, which `infra-vps` owns.
- **Depends on**: D5, D9

### D11: Trying the image locally

- **Question**: How can the image be tried on the development machine?
- **Decision**: `backend/README.md` gives the `docker build` and `docker run` commands, with the `local` profile against the compose PostgreSQL. `compose.yaml` does not change, and daily development stays on `bootRun`.
- **Alternatives**: a `backend` service in `compose.yaml` behind a compose profile.
- **Why**: not given; `infra-vps` solves running the container on the server anyway.
- **Depends on**: D5, D9

### D12: Documentation

- **Question**: Which documents change?
- **Decision**: `backend/README.md` (building and running the image), `backend/AGENTS.md` (§3 current state, §8 commands), the third change in `docs/breakdown/chunks/02-be-scaffolding.md`, and the backend line of `docs/breakdown/OVERVIEW.md` if it needs it.
- **Alternatives**: any subset of these.
- **Why**: not given.
- **Depends on**: D10, D11

### D13: Settings left to `infra-vps`

- **Question**: Does the image set JVM memory, a HEALTHCHECK, or a target CPU architecture?
- **Decision**: None of them. `infra-vps` sets JVM memory (for example through `JAVA_TOOL_OPTIONS`) once the server size is known, decides where health is checked on the server, and chooses the build platform (`--platform`) once the VPS is chosen. The Dockerfile works on amd64 and arm64; CI builds for its own amd64.
- **Alternatives**: `-XX:MaxRAMPercentage=75` in the image; a `HEALTHCHECK` with curl or wget added to the image; always building a multi-arch image with buildx.
- **Why**: not given; each depends on the server, which is not chosen yet.
- **Depends on**: none

## Facts

- The backend build includes the contract build and reads the shared catalog from the repository root: `includeBuild("../contract")` and `from(files("../gradle/libs.versions.toml"))` — source: `backend/settings.gradle.kts`.
- The Gradle daemon is pinned to Azul JDK 25, with download links for Linux on amd64 and arm64; the Kotlin toolchain is 25 — source: `backend/gradle/gradle-daemon-jvm.properties`, `KotlinJvmConventionPlugin.kt`.
- `./gradlew bootJar` writes `backend/app/build/libs/app-0.0.1-SNAPSHOT.jar` (and a `-plain` jar that is not runnable) — source: `backend/build.gradle.kts` (`version = "0.0.1-SNAPSHOT"`), `backend/app/build/libs/`.
- The backend build works on Linux: on GitHub's Ubuntu runner it passes, with only a warning that the contract's iOS test tasks cannot run there — source: backend CI run 51332614224 and 51334258387 logs.
- The backend tests need a container runtime (Testcontainers) — source: `backend/AGENTS.md` §7.
- The `local` profile connects to `jdbc:postgresql://localhost:5432/csuporka` as `csuporka`/`csuporka` — source: `backend/app/src/main/resources/application-local.yaml`.
- The health endpoint answers `{"status":"UP"}` and is the only exposed actuator endpoint — source: `openspec/specs/backend/backend-runtime/spec.md`.
- The bootcamp's Dockerfile builds `:app:bootJar` on `eclipse-temurin:25-jdk`, runs on `eclipse-temurin:25-jre` as a non-root system user with `SPRING_PROFILES_ACTIVE=prod` built in, exposes 8080 and starts with `java -jar`; its `.dockerignore` excludes `.env`, `.git`, `**/.gradle`, `.idea`, `**/.kotlin` and `**/build` — source: `philipplackner/cardigan-backend`, branch `dev`, `Dockerfile` and `.dockerignore`.
- Azul Zulu is a Docker Official Image (`azul-zulu`); Azul's own repository `azul/zulu-openjdk` also exists — source: Docker Hub and Azul's tag documentation (web search, 2026-12-23). Its Java 25 tags `25-jdk`, `25-jre` and `25-jre-headless` are Debian 13 images for amd64 and arm64 (Zulu 25.0.5 on 2026-12-23); Alpine and AlmaLinux variants exist too — source: `library/azul-zulu` in `docker-library/official-images`.
- On Java 25 the Spring Boot docs recommend an AOT cache, built by a training run of the app, over CDS; layered extraction uses `-Djarmode=tools extract --layers` — source: docs.spring.io, Spring Boot 4.2 "Dockerfiles" and "AOT Cache".
- BuildKit reads `<name>.dockerignore` next to a Dockerfile given with `-f` in place of the context's `.dockerignore` — source: Docker build documentation.

## Out of scope

- Pushing the image to a registry, version tags, the build platform, JVM memory, health checks on the server, running the container on the VPS and the deploy script: `infra-vps`.
- Sentry error tracking: the fourth `be-scaffolding` change.
- Running the backend in `compose.yaml` (D11).

## Deferred

- Checking the image with the `prod` profile and `DB_*` variables: before the first production release (the app in the stores, with real users), at the latest in `infra-vps` or the release preparation.
