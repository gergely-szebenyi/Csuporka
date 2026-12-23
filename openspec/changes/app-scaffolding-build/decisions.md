# Decisions: app-scaffolding-build

Chunk: app-scaffolding
Confirmed by the user on 2026-12-23.

## Summary

This change is the first of three that make up the `app-scaffolding` chunk. It aligns the `mobile/` template with the breakdown: project name `Csuporka-mobile`, code under `com.prekogdevs.csuporka.mobile`, versions moved into the shared catalog and updated to the latest stable releases, the `contract/` build wired in, Kotlin warnings as errors, Android 9 and iOS 17 as the minimum OS versions, and a GitHub Actions workflow that builds and tests both targets, including the Xcode app. It adds no new screens, libraries or product behavior: the template's demo screen and tests stay until the shell change replaces them.

## Decisions

### D1: Splitting the chunk

- **Question**: How many OpenSpec changes should `app-scaffolding` be split into?
- **Decision**: Three, in this order: (1) this change, the build and CI; (2) the shell: Koin, presentation pattern, navigation with the bottom bar and placeholder screens, environment configuration, string resources; (3) the domain: app-wide result and error types, the core domain models with unit tests. The names of the second and third changes are decided in their own interviews.
- **Alternatives**: Four changes (environment configuration separate from the shell); the same three with the domain before the shell; two changes (build; everything else).
- **Why**: not given; the user prefers small changes that can be reviewed in one session, as in `be-scaffolding`.
- **Depends on**: none

### D2: Change name

- **Question**: What is this change called?
- **Decision**: `app-scaffolding-build`.
- **Alternatives**: `mobile-build-setup`.
- **Why**: not given; the name starts with the chunk id, like `be-scaffolding-build`.
- **Depends on**: D1

### D3: Crash reporting

- **Question**: Does the app get crash reporting (open question of the chunk)?
- **Decision**: No crash reporting before the first production release; the user sets it up after the app goes live. The `app-scaffolding` chunk does not deal with it.
- **Alternatives**: Yes, in this chunk with its own interview; decide later.
- **Why**: Same as the backend: on 2026-12-23 the user dropped Sentry from `be-scaffolding` for the same reason (`be-scaffolding-database` D15, changed).
- **Depends on**: none

### D4: Language of the user-facing text

- **Question**: In which language is the app's text (open question of the chunk and global open question of the breakdown)?
- **Decision**: Hungarian only, but every user-facing string comes from Compose string resources, not from code, so an English translation can be added later without changing code. The shell change sets up the mechanism.
- **Alternatives**: Hungarian and English from the start; Hungarian only, written in code.
- **Why**: not given; the recommended option keeps one language now and leaves translation open.
- **Depends on**: none

### D5: Minimum OS versions

- **Question**: What are the minimum Android and iOS versions (open question of the chunk)?
- **Decision**: Android 9 (API 28, `minSdk` 28, as in the template) and iOS 17 (the Xcode deployment target moves from the template's 18.2 to 17.0).
- **Alternatives**: The template's API 28 and iOS 18.2; Android 8 (API 26) and iOS 16.
- **Why**: not given; iOS 17 keeps older but still updated iPhones (XS/XR and later) in.
- **Depends on**: none

### D6: Gradle modules

- **Question**: Which Gradle modules does the mobile build have?
- **Decision**: The template's modules stay: `:shared` (the one Compose Multiplatform module for UI and logic) and `:androidApp` (the Android shell). The iOS shell stays the Xcode project in `iosApp/`.
- **Alternatives**: Rename `:shared` to `:composeApp`, as the skill and the JetBrains wizard do.
- **Why**: not given; AGP 9's KMP setup needs a separate Android app module anyway, and renaming would change every path and the Xcode build script.
- **Depends on**: none

### D7: Convention plugins

- **Question**: Does the mobile build get convention plugins in `build-logic/`, like the backend?
- **Decision**: No. The settings stay in `shared/build.gradle.kts` and `androidApp/build.gradle.kts`.
- **Alternatives**: A `build-logic/` included build, as in `backend/`.
- **Why**: The breakdown fixes one shared module and two thin shells, so nothing is repeated across modules. The backend differs because each `be-*` chunk adds a business module (asked by the user during the interview).
- **Depends on**: D6

### D8: Wiring in the contract

- **Question**: How far is the `contract/` build wired in now?
- **Decision**: `includeBuild("../contract")` in `mobile/settings.gradle.kts`, and the contract as an `implementation` dependency of `:shared`'s `commonMain`, so every build compiles it for Android and iOS.
- **Alternatives**: Only `includeBuild` now; the dependency comes with `app-api-client`.
- **Why**: not given; CI then checks on every contract change that the contract still compiles in the app, as it does for the backend.
- **Depends on**: D6

### D9: CI

- **Question**: What does the mobile CI run, and when?
- **Decision**: A GitHub Actions workflow `.github/workflows/mobile.yml` with two jobs. The Android job, on Ubuntu, builds the app and runs the Android host tests. The iOS job, on macOS, runs the Kotlin tests on the iOS simulator and builds `iosApp` for the simulator with `xcodebuild`. It runs on pushes that change `mobile/**`, `contract/**`, `gradle/libs.versions.toml` or the workflow file itself.
- **Alternatives**: Android and iOS without the Xcode build; Android only, iOS checked locally.
- **Why**: not given; the repo is public, so macOS runners cost nothing, and the Xcode build also catches errors in the Swift shell and the Xcode project.
- **Depends on**: D6, D8

### D10: The template's demo screen and tests

- **Question**: What happens to the template's demo screen (greeting, button, Compose logo) and its tests?
- **Decision**: They stay, moved into the new package. The shell change replaces them.
- **Alternatives**: Remove them and leave an empty screen with no tests.
- **Why**: not given; the app still launches with something visible, and the tests show that CI runs tests.
- **Depends on**: D13

### D11: Compiler strictness

- **Question**: How strict is Kotlin compilation in the mobile build?
- **Decision**: Warnings are errors (`allWarningsAsErrors`) in both modules. No explicit API mode.
- **Alternatives**: Warnings as errors plus explicit API mode, as in `contract/`; the defaults.
- **Why**: not given; warnings do not pile up, as in `backend/` and `contract/`. Explicit API mode is meant for libraries, not an app.
- **Depends on**: D6

### D12: JDK and bytecode

- **Question**: Which JDK runs the mobile Gradle daemon, and which JVM bytecode does the Android side emit?
- **Decision**: The daemon stays on JDK 21 (Azul), and the bytecode stays at 11, as in the template and in `contract/`.
- **Alternatives**: Daemon JDK 21 with bytecode 17.
- **Why**: not given; no change, and the contract's JVM side (bytecode 11, JDK 21) fits it.
- **Depends on**: none

### D13: Namespaces and code packages

- **Question**: Which Android namespace and code package does each module get?
- **Decision**: `:shared` gets the namespace and code package `com.prekogdevs.csuporka.mobile`; `:androidApp` gets `com.prekogdevs.csuporka.mobile.android`, where `MainActivity` lives. The Android applicationId and the iOS bundle ID stay `com.prekogdevs.csuporka`.
- **Alternatives**: `:androidApp` keeps the template's namespace `com.prekogdevs.csuporka`, equal to the applicationId.
- **Why**: not given; all code then lives under `.mobile`, as the breakdown asks, and the two namespaces differ, as AGP requires.
- **Depends on**: D6

### D14: Moving the versions into the shared catalog

- **Question**: How do the mobile versions move into the shared `gradle/libs.versions.toml`?
- **Decision**: Every entry of `mobile/gradle/libs.versions.toml` moves with its current key into a "Mobile" section of the shared catalog, and `mobile/gradle/libs.versions.toml` is deleted. `mobile/settings.gradle.kts` imports the shared catalog as `libs`. `kotlin` and `kotlinMultiplatform` are already in the shared catalog under the same keys.
- **Alternatives**: Keys with a `mobile-` prefix.
- **Why**: not given; no reference in the build files changes, and `contract-build-setup` D12 chose the shared keys so the catalogs would merge this way.
- **Depends on**: none

### D15: Referring to modules

- **Question**: How does a build file refer to another mobile module?
- **Decision**: Through Gradle's typesafe project accessors (`projects.shared`), turned on in `mobile/settings.gradle.kts`.
- **Alternatives**: `project(":shared")`, as now.
- **Why**: not given; the same as `backend/` (`be-scaffolding-build` D19): a typo fails at configuration time and the IDE completes the name.
- **Depends on**: D6

### D16: Documentation

- **Question**: Which documents does this change update?
- **Decision**: `mobile/AGENTS.md` (current state, commands, and the questions now settled: minimum OS versions, language, crash reporting), `mobile/README.md` (replacing the template README with how to build and run on Android and iOS), the root `README.md` (the mobile build's name, catalog and contract wiring), and in `docs/breakdown/` the `app-scaffolding` chunk (the three changes and the answered open questions) and `OVERVIEW.md` (the state of `mobile/`, and the localization global open question closed).
- **Alternatives**: Any subset of these.
- **Why**: not given.
- **Depends on**: D1, D3, D4, D5

### D17: Library and Gradle versions

- **Question**: Are the template's versions (AGP 9.2.1, Compose Multiplatform 1.13.0, material3 1.13.0, lifecycle 2.11.1, activity 1.13.0, androidx test runner 1.7.0, Gradle 9.9.3) updated in this change?
- **Decision**: Yes. At the start of implementation each one moves to its latest stable release that works with Kotlin 2.5.0. Kotlin stays at 2.5.0, because `backend/` and `contract/` use it from the same catalog.
- **Alternatives**: Keep the template's versions.
- **Why**: not given; updating is cheapest now, while there is almost no code.
- **Depends on**: D14

### D18: Android device tests in CI

- **Question**: Does CI run the Android device tests (`androidDeviceTest`, on an emulator)?
- **Decision**: Not in this change. They are turned on when the first Compose UI tests arrive.
- **Alternatives**: Yes, already now.
- **Why**: not given; there is no device test yet, and an emulator makes every CI run several minutes longer.
- **Depends on**: D9

### D19: Which AGP and Gradle count as "works with Kotlin 2.5.0"

- **Question**: The latest stable AGP (9.5.3) is outside the range Kotlin 2.5.0 officially supports (AGP 8.8.2–9.4.1, Gradle 8.14–9.8.1), and all three builds already run Gradle 9.9.3. Which AGP and Gradle does D17 pick?
- **Decision**: AGP 9.4.1, the newest one in Kotlin 2.5.0's official range. The Gradle wrapper of `mobile/` stays at 9.9.3, the same as `contract/` and `backend/`, which already build with Kotlin 2.5.0 on it.
- **Alternatives**: AGP 9.5.3 (newest stable, outside the official range) or keeping 9.2.1; Gradle 9.9.4 for `mobile/` only, or 9.8.1 (the official maximum).
- **Why**: AGP stays in the officially supported range; Gradle stays equal across the three builds, and the repository already shows 9.9.3 works with Kotlin 2.5.0.
- **Depends on**: D17
- Decided 2026-12-23, during implementation (task 1.2).
- Consequence (2026-12-23): Android Studio 2026.1 (Quail 1) syncs AGP 9.2.1 at most; the user updates Android Studio instead of lowering AGP. Quail 4 (2026.1.4) and later support AGP 9.4.

### D20: Bundle ID of the iOS framework

- **Question**: Linking the `Shared` framework warns "Cannot infer a bundle ID from packages of source files and exported dependencies, use the bundle name instead: Shared" (already in the template). `allWarningsAsErrors` does not cover the link step, so the build still passes. Is the warning fixed?
- **Decision**: Yes. The framework gets the explicit bundle ID `com.prekogdevs.csuporka.mobile.Shared` (`binaryOption("bundleId", …)`). The app's bundle ID `com.prekogdevs.csuporka` does not change.
- **Alternatives**: Leave the warning, reading "no compiler warning" as covering compilation only.
- **Why**: The build output stays free of warnings.
- **Depends on**: D11, D13
- Decided 2026-12-23, during implementation.

### D21: Checking the app on iOS 17

- **Question**: `xcodebuild` warns that an ICU data object inside Compose (`libicu.icudtl_dat.o`) was built for iOS simulator 18.5 while the app links for 17.0. The machine has no iOS 17 simulator runtime (only 18.1 and 26.x). How is iOS 17 verified?
- **Decision**: This change accepts the launch on iOS 18.1. Before the first production release the app is tried on an iOS 17 device or simulator.
- **Alternatives**: Download the iOS 17 simulator runtime now and try it.
- **Why**: The object holds embedded data, not code, so it most likely runs on 17; a multi-GB download is not worth it for the template screen.
- **Depends on**: D5
- Decided 2026-12-23, during implementation.

## Facts

- The template uses Kotlin 2.5.0, Compose Multiplatform 1.13.0, AGP 9.2.1, compileSdk 37.1, targetSdk 37, minSdk 28, and Gradle 9.9.3; the Gradle daemon runs on Azul JDK 21 — source: `mobile/gradle/libs.versions.toml`, `mobile/gradle/wrapper/gradle-wrapper.properties`, `mobile/gradle/gradle-daemon-jvm.properties`.
- The template's root project is `Csuporka`, its code package `com.prekogdevs.csuporka`, the `:shared` namespace `com.prekogdevs.csuporka.shared`, and the `:androidApp` namespace and applicationId `com.prekogdevs.csuporka`; JVM target 11 in both modules — source: `mobile/settings.gradle.kts`, `mobile/shared/build.gradle.kts`, `mobile/androidApp/build.gradle.kts`.
- The iOS app's deployment target is 18.2, its bundle ID `com.prekogdevs.csuporka`; `:shared` builds a static framework `Shared` for `iosArm64` and `iosSimulatorArm64` — source: `mobile/iosApp/iosApp.xcodeproj/project.pbxproj`, `mobile/iosApp/Configuration/Config.xcconfig`, `mobile/shared/build.gradle.kts`.
- The contract builds for JVM (bytecode 11, JDK 21) and `iosArm64` + `iosSimulatorArm64`, with coordinates `com.prekogdevs.csuporka:contract` — source: `contract-build-setup` D3–D5, `openspec/specs/contract/contract-build`.
- The shared catalog already holds `kotlin` and `kotlinMultiplatform`, and `contract/` and `backend/` import it as `libs` — source: `gradle/libs.versions.toml`, `contract/settings.gradle.kts`, `backend/settings.gradle.kts`.
- Gradle project name `Csuporka-mobile`, code package `com.prekogdevs.csuporka.mobile`, applicationId and bundle ID `com.prekogdevs.csuporka`, one shared CMP module, no offline cache — source: `docs/breakdown/chunks/03-app-scaffolding.md`, "Decisions from the breakdown".
- The GitHub repository is public, so GitHub-hosted runners, macOS included, are free for it — source: `gh repo view` (visibility `PUBLIC`).
- The contract and backend workflows use `actions/checkout@v7`, `actions/setup-java@v6` with Zulu, and `gradle/actions/setup-gradle@v6` — source: `.github/workflows/contract.yml`, `.github/workflows/backend.yml`.

## Out of scope

- Koin, the presentation pattern, navigation with the bottom bar and placeholder screens, environment configuration, the string resource setup: the second `app-scaffolding` change.
- App-wide result and error types, the core domain models and their tests: the third `app-scaffolding` change.
- Visual design and components (`app-design-system`); the HTTP client (`app-api-client`).
- Crash reporting (D3), signing and store release (excluded from v1 by the breakdown).
- Not applicable: user flows, validation, screen states, households, dates, data lifecycle, new user-facing text; the contract does not change.

## Deferred

- Android device tests in CI: when the first Compose UI tests arrive (D18).
- Trying the app on iOS 17: before the first production release (D21).
