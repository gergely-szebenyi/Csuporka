# Proposal

## Why

`mobile/` is still the unmodified Compose Multiplatform template: it uses its own version catalog, its code sits outside the `com.prekogdevs.csuporka.mobile` package the breakdown fixes, it is not wired to `contract/`, and no automated check builds it. Every later app chunk builds on this build, so it comes first. This is the first of the three changes that make up `app-scaffolding` (D1).

## What Changes

- Rename the Gradle root project from `Csuporka` to `Csuporka-mobile`. Keep the modules `:shared` and `:androidApp` and the Xcode project in `iosApp/`, with no `build-logic/` (D6, D7).
- Move all code into `com.prekogdevs.csuporka.mobile` (`:shared`) and `com.prekogdevs.csuporka.mobile.android` (`:androidApp`), with matching Android namespaces. The applicationId and the bundle ID stay `com.prekogdevs.csuporka` (D13).
- Keep the template's demo screen and tests, moved into the new packages (D10).
- Move every mobile version into the shared `gradle/libs.versions.toml` under its current key, and delete `mobile/gradle/libs.versions.toml` (D14). Update every library and Gradle itself to its latest stable release that works with Kotlin 2.5.0, which stays (D17).
- Include `../contract` as a composite build, and add the contract as an `implementation` dependency of `:shared`'s `commonMain` (D8).
- Refer to modules through typesafe project accessors (`projects.shared`) (D15).
- Treat Kotlin warnings as errors in both modules. The Gradle daemon stays on JDK 21 and the bytecode at 11 (D11, D12).
- Set the minimum OS versions to Android 9 (API 28, unchanged) and iOS 17 (lowered from 18.2) (D5).
- Add a GitHub Actions workflow, `mobile.yml`, with two jobs. The Android job builds the app and runs the host tests on Ubuntu. The iOS job runs the Kotlin tests on the simulator and builds the Xcode app for the simulator on macOS. It runs when a push changes `mobile/**`, `contract/**`, the shared catalog or the workflow. Android device tests are not run (D9, D18).
- Record the chunk-level answers in the docs: Hungarian-only text from string resources (set up by the shell change), and no crash reporting before the first production release (D3, D4). Update `mobile/AGENTS.md`, `mobile/README.md`, the root `README.md`, the `app-scaffolding` chunk and `OVERVIEW.md` (D16).

The app looks and behaves as before: it still shows the template's demo screen. Nothing is breaking, because the app has not been released and no other build depends on `mobile/`.

## Capabilities

### New Capabilities

- `mobile/mobile-build`: how the app is built. It covers the modules, the app's identity and minimum OS versions, where its versions come from, how it consumes the contract, how strict compilation is, and which automated check guards it.

### Modified Capabilities

None.

## Shared Specs

- Implements `specs/contract/contract-build`, requirement "The backend and the app consume the contract from source", scenario "Android app resolves the contract": the app's shared module includes `contract/` and declares a dependency on it.
- Depends on `specs/contract/contract-build`, requirement "The contract serves the JVM and both iOS targets": the app builds for the same two iOS targets and uses the JVM output on Android.
- Depends on `specs/contract/contract-build`, requirement "Library versions come from the shared catalog": the app joins the same catalog, so the contract, the backend and the app build with one Kotlin version.

This change adds no `specs/contract/` requirement and changes none.

## Impact

- **Build**: `mobile/settings.gradle.kts`, `mobile/build.gradle.kts`, `mobile/shared/build.gradle.kts` and `mobile/androidApp/build.gradle.kts` change; `mobile/gradle/libs.versions.toml` is deleted; the Gradle wrapper may move to a newer version.
- **Code**: every Kotlin file in `mobile/shared/` and `mobile/androidApp/` moves to the new package. `AndroidManifest.xml` and the iOS Swift files change only if the move requires it.
- **iOS project**: `iosApp.xcodeproj/project.pbxproj` gets deployment target 17.0.
- **Shared catalog**: `gradle/libs.versions.toml` gains the mobile versions, libraries and plugins. If an update changes a shared entry, `contract/` and `backend/` build with it too.
- **CI**: new `.github/workflows/mobile.yml`. A push that changes `contract/**` or the catalog now starts the contract, backend and mobile workflows.
- **Docs**: `mobile/AGENTS.md`, `mobile/README.md`, `README.md`, `docs/breakdown/chunks/03-app-scaffolding.md`, `docs/breakdown/OVERVIEW.md`.
- **Developer machine**: Android Studio re-imports `mobile/` with the contract as an included build. Existing installs of the debug app are replaced, because the applicationId stays the same.
