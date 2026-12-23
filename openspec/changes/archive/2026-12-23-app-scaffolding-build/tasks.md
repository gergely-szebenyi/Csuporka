# Tasks

## 1. Baseline and versions

- [x] 1.1 Verify the untouched template builds before any edit: `./gradlew build` in `mobile/` passes on this Mac (Xcode and the Android SDK present); note the result here, so later failures can be told apart from template problems
  - Result (2026-12-23): `BUILD SUCCESSFUL` in 5m 13s, Xcode 26.3, Gradle 9.9.3. The only compiler output is a Kotlin/Native linker warning on each of the 6 framework link tasks: "Cannot infer a bundle ID from packages of source files … use the bundle name instead: Shared". Gradle also reports deprecated features that make the build incompatible with Gradle 10.
- [x] 1.2 Look up the latest stable release of AGP, Compose Multiplatform, Compose material3, androidx lifecycle, androidx activity, androidx test runner and Gradle; check in each release's notes that it works with Kotlin 2.5.0 (and AGP with the chosen Gradle), and record the chosen versions in this task; if a stable Android API level newer than 37 exists, stop and ask the user (design, "Shared catalog")
  - Chosen (2026-12-23), from the Maven metadata on dl.google.com and repo1.maven.org and the Kotlin 2.5.0 compatibility table (Gradle 8.14–9.8.1, AGP 8.8.2–9.4.1):
    - AGP 9.2.1 → 9.4.1: the newest in Kotlin 2.5.0's range; 9.5.3 is the newest stable but outside it (D19). AGP 9.4 needs Gradle 9.6.0 or later and supports API level 37 at most.
    - Gradle: stays 9.9.3, equal to `contract/` and `backend/` (D19); 9.9.4 exists.
    - androidx activity 1.13.0 → 1.13.1.
    - Compose Multiplatform 1.13.0, material3 1.13.0, androidx lifecycle 2.11.1 and androidx test runner 1.7.0 are already the newest stable releases (the next ones are alpha or rc only).
    - Android 18 (API level 38) is in beta only, so `compileSdk` and `targetSdk` stay at 37.

## 2. Build files and catalog

- [x] 2.1 Move the mobile entries into `gradle/libs.versions.toml` under their current keys with the versions from 1.2, without duplicating `kotlin`, `kotlin-test` or `kotlinMultiplatform`; delete `mobile/gradle/libs.versions.toml`; leave the Gradle wrapper of `mobile/` at 9.9.3 (D19); verify `./gradlew build` in `contract/` still passes with the extended catalog
- [x] 2.2 Rewrite `mobile/settings.gradle.kts` per design ("Settings and root build"): `Csuporka-mobile`, the shared catalog as `libs`, typesafe project accessors, `includeBuild("../contract")`; switch `:androidApp` to `implementation(projects.shared)`; verify `./gradlew projects` in `mobile/` names the root project `Csuporka-mobile`, lists exactly `:shared` and `:androidApp`, and shows `contract` as an included build
- [x] 2.3 Add `implementation("com.prekogdevs.csuporka:contract")` to `:shared`'s `commonMain`, and `allWarningsAsErrors = true` to both modules (design, "Contract dependency", "Compiler settings"); verify with `./gradlew :shared:dependencies --configuration androidRuntimeClasspath` that the contract resolves to the `contract/` project, and that `grep -rnE '"[0-9]+\.[0-9]+' mobile/*.kts mobile/*/build.gradle.kts` finds no library or plugin version

## 3. Packages, namespaces and iOS target

- [x] 3.1 Move the `:shared` sources and tests to `com.prekogdevs.csuporka.mobile` and set its namespace to match; move `MainActivity` to `com.prekogdevs.csuporka.mobile.android` and set the `:androidApp` namespace to match; update the `Res` import in `App.kt` to the newly generated package (design, "Packages and namespaces"); verify `grep -rn "package com.prekogdevs.csuporka$\|package com.prekogdevs.csuporka.shared" mobile/shared/src mobile/androidApp/src` finds nothing and `./gradlew build` in `mobile/` passes with warnings as errors
- [x] 3.2 Set `IPHONEOS_DEPLOYMENT_TARGET = 17.0` in both build configurations of `mobile/iosApp/iosApp.xcodeproj/project.pbxproj`; verify `grep -c "IPHONEOS_DEPLOYMENT_TARGET = 17.0" …/project.pbxproj` prints 2 and the `xcodebuild` command from design ("CI") succeeds locally in `mobile/`
  - Done 2026-12-23: the link step's "Cannot infer a bundle ID" warning is fixed with the framework bundle ID `com.prekogdevs.csuporka.mobile.Shared` (D20). `xcodebuild` still warns that Compose's ICU data object targets iOS simulator 18.5; accepted, with a check on iOS 17 before the first release (D21).
- [x] 3.3 Verify the store identity and minimums: `aapt2 dump badging` (or `apkanalyzer manifest print`) on the debug APK shows package `com.prekogdevs.csuporka` and `minSdkVersion` 28; the built iOS app's `Info.plist` shows `CFBundleIdentifier` `com.prekogdevs.csuporka` and `MinimumOSVersion` 17.0
- [x] 3.4 Launch the app on an Android emulator or device and on an iOS simulator; verify on both (screenshot via `adb exec-out screencap -p` and `xcrun simctl io booted screenshot`, or the user's confirmation) that the template's demo screen appears and its button shows the greeting
  - Android (Pixel_8 emulator, API 35), 2026-12-23: the demo screen appears; after tapping "Click me!" it shows "Compose: Hello, Android 35!". iOS (iPhone 16 simulator, iOS 18.1; no iOS 17 runtime on this machine, D21): the demo screen appears, and the user confirmed that the tap shows the greeting.

## 4. CI

- [x] 4.1 Create `.github/workflows/mobile.yml` per design ("CI"); verify the file parses as YAML (`ruby -ryaml -e 'YAML.load_file(ARGV[0])'`), its push paths are exactly `mobile/**`, `contract/**`, `gradle/libs.versions.toml` and the workflow file, the `android` job runs on `ubuntu-latest` and the `ios` job on `macos-latest` with the commands from design, and no job runs `androidDeviceTest`
- [ ] 4.2 After the user approves the commits and the push, verify on GitHub (`gh run list`, `gh run view`) that the mobile workflow's `android` and `ios` jobs both pass on that push, and that the contract and backend workflows also ran and passed if the push changed the catalog

## 5. Documentation

- [x] 5.1 Update `mobile/AGENTS.md` §3 and §7, rewrite `mobile/README.md`, and update the root `README.md` per design ("Documentation"); verify every command in them runs as written and every path they name exists
- [x] 5.2 Update `docs/breakdown/chunks/03-app-scaffolding.md` (a "Changes" section with the three changes; the minimum OS versions, localization and crash reporting questions answered) and `docs/breakdown/OVERVIEW.md` (the `mobile/` line; the localization global open question answered); verify every decision they cite exists in `openspec/changes/app-scaffolding-build/decisions.md`

## 6. Final checks

- [x] 6.1 Verify `./gradlew build` passes in `mobile/`, `contract/` and `backend/` (the backend with a running container runtime), and `openspec validate app-scaffolding-build --strict` reports the change valid
- [x] 6.2 Verify `git status` lists no `local.properties`, no secret file and no build output among the files to commit

## Workflow follow-up

- Archive the change and sync `mobile/mobile-build` into the main specs after the user's review.
