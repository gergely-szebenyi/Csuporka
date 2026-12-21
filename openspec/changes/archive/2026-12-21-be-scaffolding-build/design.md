# Design

## Context

`backend/` is one Gradle project with versions written in `build.gradle.kts`, the `io.spring.dependency-management` plugin, Spring Data JDBC and one test (`decisions.md`, Facts). The shared catalog `gradle/libs.versions.toml` holds only the contract's entries. `contract/` builds on its own with a daemon pinned to Azul JDK 21. See `proposal.md` for the motivation.

The build has to follow `spring-module-structure` where `decisions.md` agrees with it. Where they differ, `decisions.md` wins: no catalog aliases for convention plugins (D16), no test setup (D14), only `-Xjsr305=strict` (D18), and `:app` + `:common` only (D3).

## Goals / Non-Goals

**Goals:**
- A layout every `be-*` chunk can add a module to by writing one build file and one `include` line.
- One place for versions shared by all three builds, without backend-internal names in it.
- The backend build compiles `contract/` from source on every run.

**Non-Goals:**
- A bootable application. JPA and Flyway are on the classpath without a datasource, so starting `:app` fails until the second change.
- Any Spring configuration, bean or source file other than the moved `CsuporkaApplication`.

## Decisions

### Layout (D3, D11)

```
backend/
├── settings.gradle.kts        includes build-logic, ../contract, :app, :common
├── build.gradle.kts           plugins `apply false`, group/version for all projects
├── gradle.properties
├── gradle/gradle-daemon-jvm.properties
├── build-logic/
│   ├── settings.gradle.kts    imports ../../gradle/libs.versions.toml as `libs`
│   └── convention/
│       ├── build.gradle.kts   `kotlin-dsl`, plugin registrations
│       └── src/main/kotlin/   ProjectExt.kt + four plugin classes
├── app/
│   ├── build.gradle.kts
│   └── src/main/{kotlin/com/prekogdevs/csuporka/backend/CsuporkaApplication.kt, resources/application.yaml}
└── common/
    └── build.gradle.kts
```

`group` (`com.prekogdevs`) and `version` (`0.0.1-SNAPSHOT`) keep their current values, set once in the root `build.gradle.kts`. Repositories are declared only in the two `settings.gradle.kts` files.

### Convention plugins (D4, D9, D14, D16, D18)

| Plugin id | Applies | Adds |
|---|---|---|
| `csuporka.backend.kotlin.jvm` | `org.jetbrains.kotlin.jvm` | Java toolchain from the catalog, `allWarningsAsErrors`, `-Xjsr305=strict`. No test configuration (D14). |
| `csuporka.backend.spring.module` | the Kotlin JVM plugin above, `org.jetbrains.kotlin.plugin.spring`, `java-library` | `implementation(platform(spring-boot-bom))`, `kotlin-reflect`, `jackson-module-kotlin`, `spring-boot-starter`; `implementation(project(":common"))` for every module except `:common` |
| `csuporka.backend.spring.jpa` | `org.jetbrains.kotlin.plugin.jpa` | all-open for `@Entity`, `@MappedSuperclass`, `@Embeddable`; Data JPA starter, Flyway starter, `flyway-database-postgresql`, `postgresql` as `runtimeOnly` |
| `csuporka.backend.spring.application` | the Spring module plugin above, `org.springframework.boot` | nothing else |

Module build files apply them with `id("…")`, never through the catalog (D16). `build-logic/convention` puts the Kotlin, all-open, no-arg and Spring Boot Gradle plugin artifacts on its `compileOnly` classpath. The root `build.gradle.kts` loads the real plugins with `alias(libs.plugins.…) apply false`, so every project sees one copy of each.

The dependency on `:common` lives in the Spring module plugin, as in the skill. The typesafe accessors (D19) are therefore first used when a `be-*` chunk adds `implementation(projects.<module>)` to `:app`. They are turned on now so that line works from the start.

### Module build files (D5, D7, D15)

- `common/build.gradle.kts`: `csuporka.backend.spring.module`, plus `api("com.prekogdevs.csuporka:contract")`. The included build substitutes those coordinates with the `contract/` project, and Gradle picks the contract's JVM variant.
- `app/build.gradle.kts`: `csuporka.backend.spring.application` and `csuporka.backend.spring.jpa`, plus `spring-boot-starter-webmvc` and `spring-boot-starter-actuator`.

### Catalog entries (D6, D16)

New entries follow the file's existing style: versions and plugins in camelCase, libraries in kebab-case. Expected additions:

- **Versions**: `springBoot` (latest stable 4.x, looked up at implementation), and `backendJava = "25"` for the toolchain. The name says whose it is, because `contract/` targets Java 11.
- **Plugins**: `kotlinJvm`, `kotlinSpring`, `kotlinJpa`, `springBoot`.
- **Libraries**:
  - Gradle plugin artifacts for `build-logic`: `kotlin-gradle-plugin`, `kotlin-allopen`, `kotlin-noarg`, `spring-boot-gradle-plugin`.
  - The BOM: `spring-boot-dependencies`.
  - Starters without versions: `spring-boot-starter`, `-webmvc`, `-actuator`, `-data-jpa`, `-flyway`.
  - Also without versions: `kotlin-reflect`, `jackson-module-kotlin`, `flyway-database-postgresql`, `postgresql`.

Libraries that the BOM manages carry no version in the catalog.

### Contract wiring (D7)

`backend/settings.gradle.kts` adds `includeBuild("../contract")`. In a composite build the root's daemon runs everything, so `contract/` compiles under the backend's JDK 25 daemon. Its bytecode stays 11, because the contract's build script sets `jvmTarget`.

### JDK and Gradle settings (D8, D17)

`backend/gradle/gradle-daemon-jvm.properties` is generated with `./gradlew updateDaemonJvm --jvm-version=25 --jvm-vendor=azul`, not written by hand. `backend/gradle.properties` copies the contract's file: the configuration cache, the build cache, `-Xmx2048M` and the official code style.

### CI (D12)

`.github/workflows/backend.yml` mirrors `contract.yml`:
- **Steps**: checkout, `setup-java` with Zulu 25, `setup-gradle`, then `./gradlew build` with working directory `backend`. The action versions match `contract.yml`, unless a newer major release exists at implementation.
- **Triggers**: push `paths` for `backend/**`, `contract/**`, `gradle/libs.versions.toml` and `.github/workflows/backend.yml`.

### Docs (D13)

- **`backend/AGENTS.md`**:
  - §3 "Current state" describes `:app` + `:common`, `build-logic`, and that business modules arrive with their chunks.
  - §8 commands use `:app:bootRun`, and note that it cannot start until the runtime change.
  - §9 points at `app/src/main/resources/application.yaml`.
- **The chunk file**: records the three-change split and strikes through the answered questions.
- **`OVERVIEW.md`**: its `backend/` line (now "one module, Spring Data JDBC") describes the new layout.
- **`README.md`**: drops "Not wired in yet" for the backend and says that `backend/` now uses the shared catalog.

## Risks / Trade-offs

- [The Spring Boot BOM as a `platform()` also constrains `kotlinx-serialization-json` and the Kotlin standard library, which the contract brings in.] → A `platform()` only adds constraints, and Gradle picks the highest version, so nothing is downgraded. Check with `./gradlew :common:dependencyInsight` that the contract's versions resolve as expected; an unexpected upgrade gets reported, not silently accepted.
- [Kotlin 2.5.0 may be newer than the Kotlin version Spring Boot 4.x is tested with.] → Check the Boot release notes when looking up the version. Report a stated incompatibility before going on.
- [Two Kotlin plugin variants (JVM in the backend, Multiplatform in the contract) are loaded in one composite build.] → Both come from the same catalog version. If Gradle reports a plugin classpath conflict, stop and report it.
- [`allWarningsAsErrors` can turn a dependency's deprecation into a build failure on upgrade.] → Accepted in D9.
- [The backend has no test, and its first CI run is a compile-only check.] → Accepted in D10. The runtime change adds the first test.
- [IntelliJ keeps the old single-module import.] → Re-import `backend/` after the change. The included `contract` and `build-logic` builds then appear in the Gradle tool window.

## Migration Plan

Nothing is deployed and no client uses the backend, so there is no rollout. Rollback is reverting the commit.
