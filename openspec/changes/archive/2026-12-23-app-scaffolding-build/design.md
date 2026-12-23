# Design

## Context

`mobile/` is the JetBrains Compose Multiplatform template on the AGP 9 KMP setup: `:shared` uses `com.android.kotlin.multiplatform.library`, and `:androidApp` is a separate `com.android.application` module (`decisions.md`, Facts). Versions sit in `mobile/gradle/libs.versions.toml`, which Gradle imports automatically as `libs`. The Xcode project builds `:shared` through a run script that calls `./gradlew :shared:embedAndSignAppleFrameworkForXcode` from `mobile/`. `contract/` and `backend/` already import the shared catalog explicitly. See `proposal.md` for the motivation and `specs/mobile/mobile-build/spec.md` for the requirements.

The `kmp-module-structure` skill prescribes `:composeApp` and convention plugins. `decisions.md` overrides both (D6, D7), so the template layout stays and only its settings change.

## Goals / Non-Goals

**Goals:**
- The smallest edit to the template that meets the spec: same modules and the same demo app, with new names, the shared catalog, the contract and CI.
- Every later app chunk can add code to `:shared` under `com.prekogdevs.csuporka.mobile` with no build change.

**Non-Goals:**
- New libraries (Koin, navigation, Ktor) and any change to what the app shows: the shell change.
- A fixed package for the generated Compose resource class (`Res`): the shell change sets up string resources (D4) and decides it there.
- Android device tests in CI (D18).

## Decisions

### Settings and root build (D6, D14, D15, D8)

`mobile/settings.gradle.kts`:

- `rootProject.name = "Csuporka-mobile"`.
- `dependencyResolutionManagement.versionCatalogs { create("libs") { from(files("../gradle/libs.versions.toml")) } }`, as in `contract/` and `backend/`. Deleting `mobile/gradle/libs.versions.toml` is required, not just tidy: Gradle would otherwise import that file as `libs` automatically, and the explicit `create("libs")` would clash with it.
- `enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")`; `:androidApp` then depends on `projects.shared`.
- `includeBuild("../contract")`. The repositories stay as in the template: the `google()` content filters plus `mavenCentral()` and `gradlePluginPortal()`.

The root `build.gradle.kts` keeps its `apply false` plugin block unchanged.

### Shared catalog (D14, D17)

The template's `[versions]`, `[libraries]` and `[plugins]` entries move into a `# Mobile` part of each section of `gradle/libs.versions.toml`, keeping their keys (`agp`, `android-compileSdk`, `composeMultiplatform`, `compose-material3`, `androidApplication`, …). `kotlin`, `kotlin-test` and `kotlinMultiplatform` already exist there with the same keys and values, so they are not added twice.

At the start of implementation each mobile version moves to its latest stable release that works with Kotlin 2.5.0: AGP, Compose Multiplatform, material3, androidx lifecycle, androidx activity, and androidx test runner. Each new version is checked against its release notes (Kotlin and Gradle compatibility). `compileSdk` 37.1 and `targetSdk` 37 are not library versions and stay. If a newer stable API level is out by then, it is brought to the user as a question, not raised silently. AGP stays inside the range Kotlin 2.5.0 officially supports, and the Gradle wrapper of `mobile/` stays at 9.9.3, equal to `contract/` and `backend/` (D19).

### Contract dependency (D8)

`shared/build.gradle.kts` adds `implementation("com.prekogdevs.csuporka:contract")` to `commonMain`. The included build substitutes these coordinates with the `contract/` project. The Android variant of `:shared` then resolves the contract's JVM output, and the iOS variants its `iosArm64` and `iosSimulatorArm64` outputs. `contract-build-setup` D6 verified this temporarily; this change makes it permanent. No mobile code uses a contract type yet. The dependency is there so every build, and CI, compiles the contract for the app.

### Packages and namespaces (D13, D10)

| Module | Android namespace | Kotlin package | Files |
|---|---|---|---|
| `:shared` | `com.prekogdevs.csuporka.mobile` | `com.prekogdevs.csuporka.mobile` | `App`, `Greeting`, `GreetingUtil`, `Platform` (+ actuals), `MainViewController`, the three template tests |
| `:androidApp` | `com.prekogdevs.csuporka.mobile.android` | `com.prekogdevs.csuporka.mobile.android` | `MainActivity` |

- The source folders move to match (`…/kotlin/com/prekogdevs/csuporka/mobile/…`). `applicationId` stays `com.prekogdevs.csuporka`.
- The manifest's `.MainActivity` resolves against the new namespace, so it needs no edit.
- Swift sees Kotlin top-level functions by file name (`MainViewControllerKt`), not by package, so `ContentView.swift` needs no edit either.
- The framework's `baseName` stays `Shared`; it gets the explicit bundle ID `com.prekogdevs.csuporka.mobile.Shared`, so the link step has no warning (D20).
- The generated `Res` class's package is derived from the root project name. Renaming the project to `Csuporka-mobile` therefore changes it, and the import in `App.kt` follows the new generated package.

### Compiler settings (D11, D12)

- Both modules set `allWarningsAsErrors = true` in their Kotlin `compilerOptions`. In `:shared` this goes at the `kotlin {}` level, so it covers every target (Android, `iosArm64`, `iosSimulatorArm64`) and the test compilations.
- `jvmTarget = JVM_11` and `compileOptions` 11 stay.
- `gradle/gradle-daemon-jvm.properties` (Azul 21) stays unchanged.

### Minimum OS versions (D5)

- `android-minSdk` stays `28`.
- Both build configurations in `iosApp.xcodeproj/project.pbxproj` (Debug and Release) change `IPHONEOS_DEPLOYMENT_TARGET` from `18.2` to `17.0`.
- Kotlin/Native has its own minimum iOS version, below 17, so the framework needs no setting.

### CI (D9, D18)

`.github/workflows/mobile.yml` has the same trigger shape as `backend.yml`: push with paths `mobile/**`, `contract/**`, `gradle/libs.versions.toml` and `.github/workflows/mobile.yml`. Both jobs start with `actions/checkout@v7`, `actions/setup-java@v6` (Zulu 21, which matches the daemon criteria) and `gradle/actions/setup-gradle@v6`.

| Job | Runner | Steps (working directory `mobile/`) |
|---|---|---|
| `android` | `ubuntu-latest` | `./gradlew :androidApp:assembleDebug :shared:testAndroidHostTest` |
| `ios` | `macos-latest` | `./gradlew :shared:iosSimulatorArm64Test`, then `xcodebuild -project iosApp/iosApp.xcodeproj -target iosApp -configuration Debug -sdk iphonesimulator -arch arm64 CODE_SIGNING_ALLOWED=NO build` |

- Both jobs name their tasks explicitly instead of running `./gradlew build`. On Linux `build` would skip the iOS targets, and on macOS it would also run the Android tasks twice over.
- The project has no shared Xcode scheme, so `xcodebuild` uses `-target` and not `-scheme`.
- The Xcode run script calls Gradle itself, which compiles `:shared` (and the contract) for the simulator, so the framework is built again there. The Gradle cache keeps that cheap.
- No job runs `androidDeviceTest` (D18).

Locally, `./gradlew build` on a Mac stays the definition of done (`mobile/AGENTS.md` §6), together with launching the app on both platforms.

### Documentation (D16, D3, D4, D5)

- **`mobile/AGENTS.md`**:
  - §3 gets the new current state: module names, packages, catalog, contract.
  - The "Still open" line shrinks to the navigation library and the state-management pattern.
  - The minimum OS versions, Hungarian-only text from string resources, and no crash reporting before release are recorded as decided.
  - §7 gets the CI note, and its "module names change" remark is removed.
- **`mobile/README.md`** replaces the template text: what the build is, how to build, run and test on Android and iOS, and that it needs `../contract` and the shared catalog.
- **Root `README.md`** drops "`mobile/` gets its `includeBuild` in the app scaffolding work" and the matching catalog sentence.
- **`docs/breakdown/chunks/03-app-scaffolding.md`** gets a "Changes" section with the three changes, and marks the minimum OS versions, localization and crash reporting questions as answered.
- **`docs/breakdown/OVERVIEW.md`**: the `mobile/` line in "Existing foundations" describes the new state, and the global localization question is struck through as answered.

## Risks / Trade-offs

- [The latest AGP or Compose Multiplatform release needs a newer Kotlin than 2.5.0] → Take the newest release whose notes support Kotlin 2.5.0, and record the chosen versions in `tasks.md`.
- [Warnings as errors fail the build on deprecations brought in by the version updates, also in template code] → Fix the code. Suppressing a warning needs the user's approval.
- [The `ubuntu-latest` image lacks the Android 37 platform] → AGP downloads missing SDK platforms on GitHub's runners, where the licenses are accepted. If it does not, install the platform in the workflow with `sdkmanager`.
- [`xcodebuild` on the runner picks an Xcode whose simulator SDK does not match] → The build targets the generic simulator SDK with no destination, so any installed Xcode with an iOS 17+ SDK works.
- [A push that changes `contract/**` or the catalog now starts three workflows] → Intended: each consumer has to prove that it still builds.
- [The macOS job is slower (several minutes)] → Accepted (D9). The repository is public, so it costs nothing.

## Migration Plan

No deployment. The change lands as a few commits on `main`. Rollback is a revert: no other build depends on `mobile/`, and the shared catalog only gains entries, unless an update changes the shared `kotlin` key, which D17 rules out. After pulling, Android Studio re-syncs `mobile/` and shows `contract` as an included build. Xcode needs no action beyond building again.
