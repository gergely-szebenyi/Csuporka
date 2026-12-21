# Decisions: be-scaffolding-build

Chunk: be-scaffolding
Confirmed by the user on 2026-12-21.

## Summary

This change is the first of three that make up the `be-scaffolding` chunk. It replaces the single-module Initializr skeleton in `backend/` with a modular build: `:app` and `:common`, convention plugins in `build-logic/`, versions in the shared catalog, Kotlin 2.5.0, Spring Data JPA instead of JDBC, and the `contract/` build wired in as a dependency of `:common`. It adds a GitHub Actions workflow for the backend and updates the docs. It adds no runtime configuration, no tests and no product behavior; the backend does not boot until the second change configures the database.

## Decisions

### D1: Splitting the chunk

- **Question**: How many OpenSpec changes should `be-scaffolding` be split into?
- **Decision**: Three: (1) this change, the build and CI; (2) runtime: profiles, database connection, Flyway configuration, health endpoint, logging, Testcontainers test; (3) the Dockerfile. The names of the second and third changes are decided in their own interviews (candidates: `be-scaffolding-runtime`, `be-scaffolding-container`).
- **Alternatives**: Two changes (build + CI; everything else); one change, as the bootcamp's `scaffold-backend-architecture` did.
- **Why**: The user prefers small changes that can be reviewed in one session (same approach as the `contract` chunk).
- **Depends on**: none

### D2: Change name

- **Question**: What is this change called?
- **Decision**: `be-scaffolding-build`.
- **Alternatives**: `backend-build-setup`; `backend-modules`.
- **Why**: not given; the name starts with the chunk id, so the chunk it belongs to is visible.
- **Depends on**: D1

### D3: Gradle modules

- **Question**: Which Gradle modules does the backend skeleton create?
- **Decision**: Only `:app` (assembles the application) and `:common` (shared kernel). Each `be-*` chunk creates its own business module when it needs one. Which module owns the users and households tables stays an open question of `be-common`.
- **Alternatives**: Every planned business module now, empty (e.g. `:user`, `:household`, `:recipe`, `:plan`, `:shopping`, `:notification`); `:app` + `:common` + an identity module for users and households.
- **Why**: not given; the recommended option leaves module boundaries to the chunks that know them, as `contract-auth-recipe-api` D2 does for DTOs.
- **Depends on**: D1

### D4: Convention plugins

- **Question**: Should the build use convention plugins in `build-logic/`, and what id prefix do they get?
- **Decision**: Yes, an included `build-logic` build with four plugins, following `spring-module-structure`: `csuporka.backend.kotlin.jvm`, `csuporka.backend.spring.module`, `csuporka.backend.spring.jpa`, `csuporka.backend.spring.application`.
- **Alternatives**: Prefix `csuporka.*`; no `build-logic`, each module configures itself.
- **Why**: not given; the longer prefix stays unambiguous if `mobile/` gets its own build-logic later.
- **Depends on**: D3

### D5: Dependencies

- **Question**: Which dependencies change compared with the Initializr skeleton?
- **Decision**: Spring Data JDBC is replaced by Spring Data JPA. `spring-boot-starter-restclient` and its test starter are removed (`be-auth` brings the REST client back), and the `io.spring.dependency-management` plugin is removed; library versions come from the Spring Boot BOM as a Gradle platform. Web MVC, Actuator, Flyway with its PostgreSQL module, the PostgreSQL driver, `kotlin-reflect` and the Jackson 3 Kotlin module stay. Spring Security, springdoc and Spring Modulith are not added.
- **Alternatives**: Keep the REST client starter and drop only the plugin; keep both as they are.
- **Why**: not given; only what the skeleton needs now, and one source of versions instead of the plugin and the BOM side by side.
- **Depends on**: D4

### D6: Shared catalog and versions

- **Question**: Where do the backend's versions live, and which versions are used?
- **Decision**: Every backend version, library and plugin goes into the shared `gradle/libs.versions.toml`; no version string appears in any `build.gradle.kts`, `build-logic` included. Kotlin is 2.5.0, the catalog's existing version (`contract-build-setup` D2). Spring Boot is the latest stable 4.x release at implementation time, and other new libraries are looked up the same way. New keys follow the catalog's existing style.
- **Alternatives**: none offered; the shared catalog is required by `backend/AGENTS.md` §3 and `docs/breakdown/OVERVIEW.md`.
- **Why**: one catalog for all three builds.
- **Depends on**: D5

### D7: Wiring in the contract

- **Question**: Which backend module depends on the contract?
- **Decision**: `backend/settings.gradle.kts` includes `../contract` as a composite build, and `:common` declares `com.prekogdevs.csuporka:contract` as an `api` dependency, so every module that uses `:common` sees the contract types. This proves that the backend compiles the contract (`contract/contract-build`, "The backend and the app consume the contract from source").
- **Alternatives**: The `csuporka.backend.spring.module` plugin adds the dependency to every module; only `includeBuild` now, with `be-common` adding the dependency.
- **Why**: not given.
- **Depends on**: D3

### D8: JDK and Gradle settings

- **Question**: Which JDK runs the Gradle daemon?
- **Decision**: JDK 25, pinned in `backend/gradle/gradle-daemon-jvm.properties`; the Java toolchain stays 25. The Gradle wrapper stays 9.9.3, and `backend/gradle.properties` turns on the configuration cache and the build cache, as `contract/` does (`contract-build-setup` D15).
- **Alternatives**: JDK 21 pinned, as in `contract/`; not pinned.
- **Why**: not given; one JDK is enough locally and in CI, and the daemon matches the toolchain.
- **Depends on**: none

### D9: Compiler strictness

- **Question**: Are Kotlin warnings treated as errors in the backend?
- **Decision**: Yes, `allWarningsAsErrors` in every backend module, set by the `csuporka.backend.kotlin.jvm` plugin. `-Xjsr305=strict` stays.
- **Alternatives**: No.
- **Why**: not given; warnings do not pile up, at the cost of fixing a deprecation right away.
- **Depends on**: D4

### D10: Tests

- **Question**: What is tested in this change, given that JPA and Flyway are on the classpath but no database is configured?
- **Decision**: No test. The existing `CsuporkaApplicationTests.contextLoads` is deleted. The change is done when `./gradlew build` in `backend/` passes, `./gradlew projects` lists exactly `:app` and `:common`, and the contract compiles as part of the build. The first test is the second change's Testcontainers smoke test.
- **Alternatives**: A temporary context-load test with DataSource, JPA and Flyway auto-configuration turned off.
- **Why**: not given; same approach as `contract-build-setup` D10, with no throwaway test.
- **Depends on**: D1, D5

### D11: Contents of the modules

- **Question**: What do `:app` and `:common` contain besides their build files?
- **Decision**: `:common` holds only its build file: no `.gitkeep` files and no placeholder packages. `CsuporkaApplication` moves to `:app` in its current package `com.prekogdevs.csuporka.backend`, and `application.yaml` moves unchanged to `app/src/main/resources/`. The old root `src/` is deleted.
- **Alternatives**: `.gitkeep` files in the layer packages (`api`, `service`, `domain`, `infra`), as the bootcamp's D14 did.
- **Why**: not given; `be-common` creates the packages when it adds code to them.
- **Depends on**: D3

### D12: CI

- **Question**: What does the backend's CI run, and when?
- **Decision**: A GitHub Actions workflow runs `./gradlew build` in `backend/` on JDK 25 (Zulu, as in the contract workflow), with Gradle caching. It runs on pushes that change `backend/**`, `contract/**`, `gradle/libs.versions.toml` or the workflow file itself.
- **Alternatives**: Only `backend/**`, the catalog and the workflow; every push.
- **Why**: not given; a contract change can break the backend's compilation, so it starts the backend build too.
- **Depends on**: D8

### D13: Documentation

- **Question**: Which documents does this change update?
- **Decision**: `backend/AGENTS.md` (the current state in §3, and the commands in §8 for the modular layout); `docs/breakdown/chunks/02-be-scaffolding.md` (the three-change split and the answered questions) and the `backend/` line in `docs/breakdown/OVERVIEW.md`; the root `README.md` (the backend is wired to the contract and uses the shared catalog). `backend/HELP.md` is deleted; it is git-ignored, so this is a local deletion only.
- **Alternatives**: Any subset of these.
- **Why**: not given; later sessions would otherwise read outdated rules.
- **Depends on**: D1, D3, D7

### D14: Test setup in the build

- **Question**: When do the test libraries (JUnit 5, an assertion library, the JUnit platform launcher), `useJUnitPlatform()` and the `java-test-fixtures` setup of `:common` enter the convention plugins?
- **Decision**: In the second `be-scaffolding` change, together with the first test. The assertion library is chosen there. This change configures no test task and adds no test dependency.
- **Alternatives**: Now, as `spring-module-structure` shows (JUnit 5, AssertK, launcher; test fixtures in `:common`).
- **Why**: not given; nothing in this change would use them. Added 2026-12-21, while writing the design.
- **Depends on**: D10

### D15: Placement of the web and actuator starters

- **Question**: Which module declares Spring Web MVC and Actuator?
- **Decision**: Only `:app`. `:common` gets Web MVC when `be-common` writes code that needs it.
- **Alternatives**: Both `:app` and `:common`.
- **Why**: not given; `:app` builds the runnable application, and `:common` holds no code yet. The running application is the same either way. Added 2026-12-21, while writing the design.
- **Depends on**: D3, D5

### D16: How modules apply the convention plugins

- **Question**: Do the convention plugin ids go into the shared catalog?
- **Decision**: No. Module build files apply them by id, e.g. `id("csuporka.backend.spring.module")`. The shared catalog holds only real libraries and plugins.
- **Alternatives**: Catalog aliases with version `unspecified`, as `spring-module-structure` shows.
- **Why**: not given; the shared catalog is also read by `contract/` and `mobile/`, which have no use for backend-internal names. Added 2026-12-21, while writing the design.
- **Depends on**: D4, D6

### D17: Daemon JDK vendor

- **Question**: Which vendor's JDK 25 does `gradle-daemon-jvm.properties` pin?
- **Decision**: Azul, as `contract/` pins for JDK 21 and as CI installs (Zulu). Locally Gradle downloads it once.
- **Alternatives**: Any vendor (the local JBR 25 would be used).
- **Why**: not given; the same JDK locally and in CI. Added 2026-12-21, while writing the design.
- **Depends on**: D8, D12

### D18: Kotlin compiler flags

- **Question**: Which compiler flags do the convention plugins set?
- **Decision**: Only `-Xjsr305=strict` (D9), next to `allWarningsAsErrors`. `-Xannotation-default-target=param-property` is added by the first change that writes code annotating constructor properties.
- **Alternatives**: Add `-Xannotation-default-target=param-property` now, as `spring-module-structure` does.
- **Why**: not given; no code needs it yet. Added 2026-12-21, while writing the design.
- **Depends on**: D9

### D19: Referring to modules

- **Question**: How does a build file refer to another backend module?
- **Decision**: Through Gradle's typesafe project accessors, e.g. `projects.common`, turned on in `backend/settings.gradle.kts`.
- **Alternatives**: `project(":common")`.
- **Why**: not given; a typo fails at configuration time and the IDE completes the name, which helps as `be-*` chunks add modules. Added 2026-12-21, while writing the design.
- **Depends on**: D3

## Facts

- `backend/` is a single-module Initializr skeleton: Kotlin 2.4.21, Spring Boot 4.2.0, `io.spring.dependency-management` 1.1.7, Spring Data JDBC, Flyway, the REST client starter, Web MVC, Actuator, Java toolchain 25. Source: `backend/build.gradle.kts`.
- Both `backend/` and `contract/` use Gradle wrapper 9.9.3. Source: `*/gradle/wrapper/gradle-wrapper.properties`.
- `contract/` pins its daemon to Azul JDK 21 and compiles JVM bytecode 11. It imports the shared catalog as `libs`. Sources: `contract/gradle/gradle-daemon-jvm.properties`, `contract/build.gradle.kts`, `contract/settings.gradle.kts`.
- The shared catalog holds only the contract's entries: Kotlin 2.5.0, kotlinx-datetime, kotlinx-serialization-json, `kotlin-test` and the two Kotlin plugins. Source: `gradle/libs.versions.toml`.
- The contract's CI uses `actions/checkout@v7`, `actions/setup-java@v6` with Zulu 21 and `gradle/actions/setup-gradle@v6`, triggered by path filters. Source: `.github/workflows/contract.yml`.
- `backend/settings.gradle.kts` holds only `rootProject.name = "Csuporka-backend"`. Source: file.
- `application.yaml` sets the application name and imports `optional:file:.env[.properties]`, a path relative to the working directory. Source: `backend/src/main/resources/application.yaml`.
- `backend/HELP.md` is listed in `backend/.gitignore`. Source: `backend/.gitignore`.
- The local machine has JBR 25 and JBR 21, and no container runtime (`docker` not found; no Colima, Podman, OrbStack or Rancher). Sources: `/usr/libexec/java_home -V`, `command -v`.
- `spring-module-structure` describes four convention plugins (Kotlin JVM; Spring module with the Spring Boot BOM as a `platform()`, `kotlin-reflect` and the Jackson Kotlin module; JPA with `kotlin-jpa`, all-open for entities, Data JPA, Flyway and the PostgreSQL driver; application with the Spring Boot plugin), and applies the JPA plugin to `:app`. Source: `backend/.claude/skills/spring-module-structure/SKILL.md`, "Convention Plugin Architecture".
- `backend/AGENTS.md` §3 sets the target layout (`:app`, `:common`, one module per capability, JPA, Flyway) and says which business modules exist is a decision to ask about. Source: `backend/AGENTS.md`.
- The bootcamp's equivalent change, `scaffold-backend-architecture` (branch `08-scaffolding-and-architecture` of `philipplackner/cardigan-backend`), did the whole chunk in one change with `:app`, `:common`, `:user` and `:board`. Source: `gh api` on that branch.

## Out of scope

- Profiles, database connection, `.env` handling and the `bootRun` working directory, Flyway configuration, health endpoint, logging, Testcontainers and the smoke test: the second `be-scaffolding` change.
- The Dockerfile: the third `be-scaffolding` change.
- Spring Security, springdoc and the OpenAPI test, error handling, the users and households tables, which module owns them: `be-common`.
- Business modules: the `be-*` chunk that needs each one.
- The REST client starter: `be-auth`.
- Any change to `contract/`.

## Deferred

- Local container runtime: there is no Docker on this machine, and Testcontainers and a local Postgres need one. Settle in the second `be-scaffolding` change's interview.
- Names of the second and third changes: settle in their interviews.
