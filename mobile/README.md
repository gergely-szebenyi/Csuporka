# Csuporka mobile

The Csuporka app for Android and iOS, built with Kotlin Multiplatform and Compose Multiplatform.
The UI and the logic are shared; the platform shells only start the app.

## Layout

| Path | What it is |
|---|---|
| `shared/` | The shared module `:shared`: UI and logic for both platforms, code package `com.prekogdevs.csuporka.mobile`. `src/commonMain` holds the shared code; `androidMain` and `iosMain` hold the few platform parts. |
| `androidApp/` | The Android shell `:androidApp` (applicationId `com.prekogdevs.csuporka`). |
| `iosApp/` | The iOS shell, an Xcode project (bundle ID `com.prekogdevs.csuporka`). It builds `:shared` as the framework `Shared` through Gradle. |

The build is not self-contained. It needs two things from the repository around it:

- `../contract`, the shared request and response types, built from source through
  `includeBuild("../contract")`;
- `../gradle/libs.versions.toml`, the version catalog shared by all three builds.

## Requirements

- JDK: Gradle downloads the daemon JDK (Azul 21) itself, following `gradle/gradle-daemon-jvm.properties`.
- Android Studio 2026.1.4 (Quail 4) or later: older versions cannot sync AGP 9.4.
- Android SDK, with `sdk.dir` in the git-ignored `local.properties` (Android Studio writes it).
- For iOS: a Mac with Xcode. The minimum versions are Android 9 (API 28) and iOS 17.0.

## Build and test

Run from `mobile/`:

```sh
./gradlew build                          # compile all targets and run all tests (iOS targets need a Mac)
./gradlew :androidApp:assembleDebug      # build the Android app
./gradlew :shared:testAndroidHostTest    # tests on the JVM (Android host)
./gradlew :shared:iosSimulatorArm64Test  # tests on the iOS simulator
```

Build the iOS app for the simulator without opening Xcode:

```sh
xcodebuild -project iosApp/iosApp.xcodeproj -target iosApp -configuration Debug \
  -sdk iphonesimulator -arch arm64 CODE_SIGNING_ALLOWED=NO build
```

Kotlin compiler warnings fail the build.

## Run

- Android: open `mobile/` in Android Studio and run the `androidApp` configuration on an emulator
  or a device.
- iOS: open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` target on a simulator.

## CI

`.github/workflows/mobile.yml` checks every push that changes `mobile/`, `contract/`, the shared
catalog or the workflow: it builds the Android app and runs the host tests on Linux, and runs the
iOS simulator tests and builds the iOS app on macOS.

## Rules for coding agents

See [AGENTS.md](AGENTS.md).
