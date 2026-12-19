# Csuporka contract – agent instructions

The shared Kotlin Multiplatform contract of Csuporka: the request and response types that the
backend and the mobile app both use. Base package: `com.prekogdevs.csuporka.contract`. Project
context: `../docs/breakdown/OVERVIEW.md` and `../docs/breakdown/chunks/01-contract.md`.

## 1. Decisions: never assume, always ask

- Never fill a gap with a "sensible default". If a type, a field, a name or a rule is not specified
  by me, by this file, by the chunk docs or by the specs in `../openspec/specs/contract/`, stop and
  ask.
- The behavior both sides must agree on (field limits, error codes, wire formats) lives in
  `../openspec/specs/contract/`. The Kotlin code here defines paths, field names and types. Don't
  restate one in the other.

## 2. What this build is

- A standalone Gradle build, one of three sibling builds (`contract/`, `backend/`, `mobile/`).
  There is no root build.
- It is a library, not an application. `backend/` and `mobile/` depend on
  `com.prekogdevs.csuporka:contract` and compile it from this folder through
  `includeBuild("../contract")`, with no published version in between.
- Single-project build: the root project is the library. No Android Gradle plugin, so the folder
  opens in IntelliJ IDEA.
- Current state: build setup only, with no source code yet. The types come in the next `contract`
  change. Neither `backend/` nor `mobile/` includes this build yet; their scaffolding chunks
  (`be-scaffolding`, `app-scaffolding`) wire it in.

## 3. Build settings

- Kotlin Multiplatform, Kotlin version from the shared catalog `../gradle/libs.versions.toml`
  (imported as `libs`). Don't write versions in this build's own files.
- Targets: `jvm()` (used by the backend and by the Android app), `iosArm64()` and
  `iosSimulatorArm64()`. No Android target.
- JVM bytecode 11. The Gradle daemon runs on JDK 21 (`gradle/gradle-daemon-jvm.properties`).
- Explicit API mode: every public declaration states its visibility.
- Warnings are errors: fix a warning, don't suppress it or lower the setting.

## 4. Changing the contract

- A change here is cross-build: it compiles into both `backend/` and `mobile/`.
- A breaking change (removing or renaming a field, or making it required) breaks both sides at
  once. It is a decision: propose it and ask first.

## 5. Commands

Run from `contract/`:

- `./gradlew build` – compile every target and run the tests (needs a Mac with Xcode for iOS)
- `./gradlew jvmJar jvmTest` – the JVM side only, as CI runs it

## 6. CI

`../.github/workflows/contract.yml` builds the JVM side on Linux on every push that changes
`contract/`, `gradle/libs.versions.toml` or the workflow itself. The iOS targets are not built in
CI: run `./gradlew build` on the Mac before pushing a contract change.

## 7. Git workflow

- Solo project: commit directly on `main`, no feature branches.
- Ask before pushing to origin.
