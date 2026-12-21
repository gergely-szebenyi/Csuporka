# Tasks

Run Gradle from `backend/` unless a task says otherwise. Never read, print or commit `backend/.env`. After each group whose `./gradlew build` passes, suggest a commit naming only that group's paths, following `backend/AGENTS.md` §10, and commit only once the user approves it. Never push.

## 1. Catalog, JDK and Gradle settings

- [x] 1.1 Look up the latest stable Spring Boot 4.x release and check its release notes for the Kotlin versions it supports; if Kotlin 2.5.0 is stated as unsupported, stop and tell the user. Add the backend's versions, plugins and libraries from `design.md`, "Catalog entries", to `gradle/libs.versions.toml` (D6, D16). Verify that every new key follows the file's existing style, that no convention plugin id is in it, and that `./gradlew jvmJar` inside `contract/` still passes.
- [x] 1.2 Generate `backend/gradle/gradle-daemon-jvm.properties` with `./gradlew updateDaemonJvm --jvm-version=25 --jvm-vendor=azul`, and add `backend/gradle.properties` with the same settings as `contract/gradle.properties` (D8, D17). Verify that the generated file names version 25 and vendor Azul, and that `./gradlew --version` reports a JDK 25 daemon.

## 2. Convention plugins

- [x] 2.1 Add `backend/build-logic/` (`settings.gradle.kts` importing `../../gradle/libs.versions.toml`, `convention/build.gradle.kts`, `ProjectExt.kt`) and the four plugins `csuporka.backend.kotlin.jvm`, `csuporka.backend.spring.module`, `csuporka.backend.spring.jpa` and `csuporka.backend.spring.application`, as described in `design.md`, "Convention plugins": `allWarningsAsErrors` and only `-Xjsr305=strict`, and no test configuration (D4, D9, D14, D18). Verify with `./gradlew -p build-logic build`.

## 3. Modules, dependencies and the contract

- [x] 3.1 Replace `backend/settings.gradle.kts` and `backend/build.gradle.kts` as described in `design.md`, "Layout" (`includeBuild("build-logic")` in `pluginManagement`, the shared catalog, typesafe project accessors, `includeBuild("../contract")`, `:app` and `:common`). Add `app/build.gradle.kts` and `common/build.gradle.kts` with only the dependencies from `design.md`, "Module build files" (D3, D5, D7, D15, D19). Verify that `./gradlew projects` lists exactly `:app` and `:common`, and that no `build.gradle.kts` or `settings.gradle.kts` under `backend/` contains a library or plugin version string (the project's own `0.0.1-SNAPSHOT` is not one).
- [x] 3.2 Move `CsuporkaApplication.kt` unchanged to `backend/app/src/main/kotlin/com/prekogdevs/csuporka/backend/` and `application.yaml` unchanged to `backend/app/src/main/resources/`, then delete `backend/src/` including `CsuporkaApplicationTests.kt` (D10, D11). Verify that `git status` shows both files as renames, and that `backend/common/` holds only its build file.
- [x] 3.3 Check the dependency graph. Verify:
  - `./gradlew :common:dependencies --configuration runtimeClasspath` shows `com.prekogdevs.csuporka:contract` substituted by the `contract/` project and no backend module;
  - the same report for `:app` shows `:common`, Web MVC, Actuator, Data JPA and Flyway, and no Spring Data JDBC and no REST client;
  - `./gradlew :common:dependencyInsight --dependency kotlinx-serialization-json` resolves to the catalog's 1.13.0, or report the resolved version to the user if the Spring Boot BOM raised it.
- [x] 3.4 Run `./gradlew build`. Verify that it passes and that the contract's JVM classes are compiled as part of it (`contract/build/classes/kotlin/jvm` is refreshed). Temporarily add a call to a `@Deprecated` function in `CsuporkaApplication.kt` and verify that the build fails on the warning, then remove it. (An unused variable does not work: the Kotlin 2.5 compiler does not report it.)
- [x] 3.5 Prove that the contract types reach the backend: in a local, uncommitted edit, reference a contract type (e.g. `com.prekogdevs.csuporka.contract.json.ContractJson`) from a file in `:app`. Verify that `./gradlew :app:compileKotlin` passes, then revert the edit and verify that `git status` shows no trace of it.

## 4. CI

- [x] 4.1 Add `.github/workflows/backend.yml` as described in `design.md`, "CI" (D12). Check whether newer major versions of the actions used in `contract.yml` exist. Verify that the YAML parses, that its `paths` are exactly `backend/**`, `contract/**`, `gradle/libs.versions.toml` and `.github/workflows/backend.yml`, and that `git ls-files -s backend/gradlew` shows mode `100755`.

## 5. Documentation

- [x] 5.1 Update `backend/AGENTS.md` §3 (current state: `:app` + `:common`, `build-logic` with `csuporka.backend.*` plugins applied by id, business modules added by their chunks), §8 (commands, with `:app:bootRun` not starting until the runtime change) and §9 (path of `application.yaml`) (D13). Verify that a search for `Spring Data JDBC`, `single Gradle module` and `src/main/resources` in `backend/AGENTS.md` finds no outdated statement.
- [x] 5.2 Update `docs/breakdown/chunks/02-be-scaffolding.md` (the three-change split with `be-scaffolding-build` first, the answered questions struck through or noted), the `backend/` line under "Existing foundations" in `docs/breakdown/OVERVIEW.md`, and the root `README.md` (backend wired to the contract and on the shared catalog) (D1, D13). Verify with `git diff` on those three files.
- [x] 5.3 Delete `backend/HELP.md` (D13). Verify that the file is gone; `git status` shows no change, because it is git-ignored.

## 6. Final check

- [x] 6.1 Run `./gradlew clean build` in `backend/` and `openspec validate be-scaffolding-build --strict` from the repo root. Verify that both pass and that `git status` shows no `.env`, no leftover edit from 3.4 or 3.5, and no build output.

## Workflow follow-up

- The user pushes. That is the first run of the backend workflow; confirm it passes on GitHub, and that the contract workflow also runs, since the catalog changed.
- Plan the second `be-scaffolding` change (runtime) with the careful-planning skill, starting with the deferred question about a local container runtime.
- Archive the change after review.
