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
./gradlew :shared:testAndroidHostTest    # tests on the JVM (Android host), without the UI tests
./gradlew :shared:iosSimulatorArm64Test  # tests on the iOS simulator, with the UI tests
./gradlew :shared:connectedAndroidDeviceTest  # tests on a running Android emulator or device, with the UI tests
```

Build the iOS app for the simulator without opening Xcode:

```sh
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug \
  -destination 'generic/platform=iOS Simulator' -derivedDataPath iosApp/build \
  CODE_SIGNING_ALLOWED=NO build
```

Kotlin compiler warnings fail the build.

## Environment

Every build belongs to one environment: `local` (the default), `staging` or `production`. Any other
value fails the build.

- Gradle: pass `-Pcsuporka.environment=staging` for one build. Avoid setting it in
  `~/.gradle/gradle.properties`: the tests expect a `local` build.
- Xcode: the build phase passes `CSUPORKA_ENVIRONMENT` from `iosApp/Configuration/Config.xcconfig`
  (`local`). Override it for one build on the command line:
  `xcodebuild … CSUPORKA_ENVIRONMENT=staging build`.

### Local backend

A `local` build calls the backend on port 8080 of this computer (`backend/README.md` tells how to
start it). The emulator and the simulator find it without any setting. A phone needs the host:

- Android phone on USB: run `adb reverse tcp:8080 tcp:8080` and build with
  `-Pcsuporka.localHost=localhost`.
- iPhone on the same Wi-Fi: set `CSUPORKA_LOCAL_HOST` in `Config.xcconfig` to the Mac's name, such as
  `my-mac.local` (System Settings, General, Sharing), and allow the local network access iOS asks
  for. Don't commit the value.

The app logs no requests. If every request fails with "no connection", check that the backend runs,
that the host is right, and that it is `10.0.2.2`, `localhost` or a `.local` name: plain HTTP to
anything else is blocked.

### Sign-in providers

Without client IDs a `local` build signs in with a sample account, and a `staging` or `production`
build cannot sign in. The IDs are not committed:

- Android: `csuporka.googleClientId` in `~/.gradle/gradle.properties` or with `-P`. It is the ID of
  the **web** client in Google Cloud. An Android client with the package `com.prekogdevs.csuporka`
  and the SHA-1 of the signing key must exist beside it.
- iOS: `iosApp/Configuration/Local.xcconfig`, which git ignores:

  ```
  CSUPORKA_GOOGLE_CLIENT_ID=<iOS client ID>
  CSUPORKA_GOOGLE_URL_SCHEME=<the same ID with its parts reversed>
  CSUPORKA_APPLE_CLIENT_ID=com.prekogdevs.csuporka
  CODE_SIGN_ENTITLEMENTS=iosApp/iosApp.entitlements
  ```

  Sign in with Apple also needs the capability on the app ID in the Apple Developer account.

### Push messages

Without Firebase's files the app builds and runs, but gets no push messages. The files are not
committed; git ignores them:

- Android: `androidApp/google-services.json`, for the package `com.prekogdevs.csuporka`.
- iOS: `iosApp/iosApp/GoogleService-Info.plist`, for the bundle ID `com.prekogdevs.csuporka`. It also
  needs an APNs key in the Firebase console, the Push Notifications capability on the app ID, and
  the entitlements in `Local.xcconfig` (see above). The simulator and a build without signing get no
  messages.

## Run

- Android: open `mobile/` in Android Studio and run the `androidApp` configuration on an emulator
  or a device.
- iOS: open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` target on a simulator.

## CI

`.github/workflows/mobile.yml` checks every push that changes `mobile/`, `contract/`, the shared
catalog or the workflow: on Linux it builds the Android app, runs the host tests and runs the
device tests on an API 35 emulator; on macOS it runs the iOS simulator tests and builds the iOS
app.

## Rules for coding agents

See [AGENTS.md](AGENTS.md).
