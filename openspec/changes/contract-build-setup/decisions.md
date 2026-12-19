# Decisions: contract-build-setup

Chunk: `contract` (first slice: the `contract/` build and repo-level files; the Kotlin contract types follow in a separate change)
Confirmed by the user on 2026-12-19.

## Summary

This change creates `contract/` as a standalone Kotlin Multiplatform Gradle build with JVM and iOS targets and no types yet, the shared version catalog `gradle/libs.versions.toml`, the repo-level `.gitignore` and README, the build's own `AGENTS.md` and `CLAUDE.md`, and a Linux CI job for the JVM side. A temporary, uncommitted check proves that `backend/` and `mobile/` can include the build. Serialization, DTOs, endpoint definitions and round-trip tests belong to the next `contract` change.

## Decisions

### D1: Scope

- **Question**: What does this change cover?
- **Decision**: The `contract/` build without types, the shared catalog, the root `.gitignore`, the root README, `contract/AGENTS.md` and `contract/CLAUDE.md`, and a CI workflow for `contract/`. No serialization library, DTOs, endpoint definitions or tests of contract types.
- **Alternatives**: The whole `contract` chunk in one change.
- **Why**: Smaller changes are preferred; the user asked to split the chunk, with this slice first so `be-scaffolding` and `app-scaffolding` have a `contract/` build to include.
- **Depends on**: none

### D2: Kotlin version

- **Question**: Which Kotlin version goes into the shared catalog, used by all three builds? `mobile/` uses 2.5.0, `backend/` uses 2.4.21.
- **Decision**: Kotlin 2.5.0. `backend/` moves to it in `be-scaffolding`.
- **Alternatives**: 2.4.21, with `mobile/` moving back.
- **Why**: not given. 2.5.0 matches `mobile/` and its Compose compiler plugin.
- **Depends on**: none

### D3: JVM bytecode and JDK

- **Question**: Which bytecode level does the contract's JVM target emit, and which JDK compiles it?
- **Decision**: JVM bytecode 11, compiled with JDK 21. The Gradle daemon also runs on JDK 21.
- **Alternatives**: Bytecode 17 with JDK 21 (`mobile/` would have to raise its target); bytecode 21 with JDK 25 (`mobile/` would have to raise its target, and Android's support for it would need checking).
- **Why**: not given. Bytecode 11 matches the lowest consumer, the Android part of `mobile/`, so Gradle accepts the JVM variant there; the contract holds plain data types and needs no newer API. JDK 21 matches the `mobile/` daemon.
- **Depends on**: none

### D4: iOS targets

- **Question**: Which iOS targets does the contract build?
- **Decision**: `iosArm64` and `iosSimulatorArm64`, the targets `mobile/shared` builds. No `iosX64` and no Android target.
- **Alternatives**: none offered; derived from `mobile/shared/build.gradle.kts` and the chunk's decision on targets, and confirmed with the summary.
- **Why**: The contract must provide every iOS target its consumer builds, and no more.
- **Depends on**: none

### D5: Build structure and coordinates

- **Question**: How is the `contract/` Gradle build structured?
- **Decision**: A single-project build: the root project of `contract/` is the KMP library. Coordinates `com.prekogdevs.csuporka:contract`, package `com.prekogdevs.csuporka.contract`.
- **Alternatives**: A root project with a `:contract` subproject, leaving room for further modules.
- **Why**: not given. It is the simplest layout; consumers refer to it in one line.
- **Depends on**: none

### D6: Proof that the consumers can include the build

- **Question**: Does this change check that `backend/` and `mobile/` can include `contract/`?
- **Decision**: Yes, as a manual task: temporarily add `includeBuild("../contract")` and a dependency on the contract to `backend/` and to `mobile/shared`, compile both (including the Android variant of `mobile/shared`), then revert. Nothing of it is committed. The permanent wiring stays with `be-scaffolding` and `app-scaffolding`.
- **Alternatives**: Wire both builds permanently now; leave the check to the scaffolding chunks.
- **Why**: not given. It tests the riskiest point early, Android consuming the JVM variant, without touching the scaffolding chunks' files.
- **Depends on**: D3, D5

### D7: CI

- **Question**: Does `contract/` get CI, and on which runner?
- **Decision**: A GitHub Actions workflow on a Linux runner that builds the JVM side of `contract/`. The iOS targets are checked locally on a Mac, and later by the `mobile/` CI.
- **Alternatives**: A macOS runner building JVM and iOS; no CI until the next `contract` change.
- **Why**: not given. A Linux runner is cheap; a macOS runner costs about ten times as much per minute.
- **Depends on**: none

### D8: CI trigger

- **Question**: When does the contract workflow run?
- **Decision**: On push, when `contract/**`, `gradle/libs.versions.toml` or the workflow file itself changed.
- **Alternatives**: On every push.
- **Why**: not given. Spec, docs and other builds' commits don't start it.
- **Depends on**: D7

### D9: Compiler strictness

- **Question**: How strict is the contract's compilation?
- **Decision**: Explicit API mode (`explicitApi()`) and warnings treated as errors (`allWarningsAsErrors`).
- **Alternatives**: Warnings as errors only; compiler defaults.
- **Why**: not given. The contract is a library used by two other builds, so nothing should become public by accident.
- **Depends on**: none

### D10: Tests

- **Question**: Does this change, which has no types, add a test?
- **Decision**: No test. This change is done when `./gradlew build` inside `contract/` succeeds for JVM and iOS. Tests arrive with the next `contract` change.
- **Alternatives**: One smoke test in `commonTest`, run on JVM and the iOS simulator, to prove the test setup works.
- **Why**: not given
- **Depends on**: none

### D11: Ignore rules

- **Question**: Where do the ignore rules for `contract/` go?
- **Decision**: In the root `.gitignore`, which gains common Gradle, IDE and OS rules that apply to every build. `backend/.gitignore` and `mobile/.gitignore` stay as they are.
- **Alternatives**: A separate `contract/.gitignore`, like the other two builds.
- **Why**: not given
- **Depends on**: none

### D12: Contents of the shared catalog

- **Question**: What goes into the root `gradle/libs.versions.toml` now?
- **Decision**: Only what `contract/` needs: the Kotlin version and the Kotlin Multiplatform plugin, under the key names `mobile/gradle/libs.versions.toml` uses today (`kotlin`, `kotlinMultiplatform`), so the catalogs merge easily later. Moving the `mobile/` and `backend/` versions into it belongs to their scaffolding chunks.
- **Alternatives**: Move the whole `mobile/` catalog into the root now.
- **Why**: not given. It keeps this change out of the `app-scaffolding` chunk's files.
- **Depends on**: D2

### D13: README language and content

- **Question**: In which language is the root README written?
- **Decision**: English. It describes the three sibling builds, the composite-build wiring, the shared catalog, and which IDE opens which folder.
- **Alternatives**: Hungarian.
- **Why**: not given. It matches the other docs and the code.
- **Depends on**: none

### D14: Rule files for `contract/`

- **Question**: Does `contract/` get its own rule files now?
- **Decision**: Yes, a short `contract/AGENTS.md` and `contract/CLAUDE.md`, stating only what is true after this change: targets, bytecode level and JDK, explicit API mode, package, that `backend/` and `mobile/` consume the build, and that a breaking change affects both sides. Rules about contract types come with the next `contract` change.
- **Alternatives**: Write them in the next change, once there are types to describe.
- **Why**: not given. The repo's `CLAUDE.md` says each build has its own rule files.
- **Depends on**: D3, D4, D5, D9

### D15: Smaller build settings

- **Question**: Gradle wrapper version and `gradle.properties` for `contract/`.
- **Decision**: Gradle wrapper 9.9.3, and a `gradle.properties` with the configuration cache and the build cache on, as in `mobile/`.
- **Alternatives**: none offered.
- **Why**: Chosen by the agent to match the other two builds, and confirmed with the summary.
- **Depends on**: none

## Facts

- `backend/` uses Kotlin 2.4.21, Spring Boot 4.2.0 and a Java 25 toolchain. — source: `backend/build.gradle.kts`
- `mobile/` uses Kotlin 2.5.0, Compose Multiplatform 1.13.0 and AGP 9.2.1, with its own catalog. — source: `mobile/gradle/libs.versions.toml`
- `mobile/shared` builds `iosArm64` and `iosSimulatorArm64`, and its Android target uses `jvmTarget` 11. — source: `mobile/shared/build.gradle.kts`
- The `mobile/` Gradle daemon runs on Azul JDK 21. — source: `mobile/gradle/gradle-daemon-jvm.properties`
- Both existing builds use Gradle 9.9.3. — source: `backend/gradle/wrapper/gradle-wrapper.properties`, `mobile/gradle/wrapper/gradle-wrapper.properties`
- The root `.gitignore` holds only `.DS_Store`; there is no root README. — source: repo root
- Three sibling builds with no root build; `backend/` and `mobile/` include `../contract`; one shared catalog at `gradle/libs.versions.toml`; `contract` creates the repo layout and the catalog. — source: `docs/breakdown/OVERVIEW.md`, "Structural approach"
- Contract targets JVM and iOS only; Android consumes the JVM variant; no Android Gradle plugin in `contract/`. — source: `docs/breakdown/chunks/01-contract.md`, "Decisions from the breakdown"
- Each build has its own `CLAUDE.md` and `.claude/skills/`. — source: `CLAUDE.md`
- CI for `backend/` and `mobile/` lives in their scaffolding chunks. — source: `docs/breakdown/OVERVIEW.md`, "Structural approach"

## Out of scope

- Serialization library, DTOs, endpoint definitions, error model types and serialization round-trip tests: the next `contract` change.
- Permanent `includeBuild("../contract")` in `backend/` and moving the backend's versions into the shared catalog: `be-scaffolding`.
- Permanent `includeBuild("../contract")` in `mobile/` and moving the `mobile/` catalog into the shared one: `app-scaffolding`.
- CI for `backend/` and `mobile/`: their scaffolding chunks.
- Product behavior, screens, user-facing text, dates, household data and data lifecycle: not applicable, this change adds no behavior.

## Deferred

None. The chunk's remaining open questions (serialization library, variety chips computed client- or server-side, shopping list regeneration) are settled in the next `contract` change.
