# Tasks

## 1. Baseline and versions

- [ ] 1.1 Verify the untouched template builds before any edit: `./gradlew build` in `mobile/` passes on this Mac (Xcode and the Android SDK present); note the result here, so later failures can be told apart from template problems
- [ ] 1.2 Look up the latest stable release of AGP, Compose Multiplatform, Compose material3, androidx lifecycle, androidx activity, androidx test runner and Gradle; check in each release's notes that it works with Kotlin 2.5.0 (and AGP with the chosen Gradle), and record the chosen versions in this task; if a stable Android API level newer than 37 exists, stop and ask the user (design, "Shared catalog")

## 2. Build files and catalog

- [ ] 2.1 Move the mobile entries into `gradle/libs.versions.toml` under their current keys with the versions from 1.2, without duplicating `kotlin`, `kotlin-test` or `kotlinMultiplatform`; delete `mobile/gradle/libs.versions.toml`; update the Gradle wrapper of `mobile/` to the version from 1.2 with `./gradlew wrapper --gradle-version <v>` (twice, so the wrapper jar and scripts update too); verify `./gradlew build` in `contract/` still passes with the extended catalog
- [ ] 2.2 Rewrite `mobile/settings.gradle.kts` per design ("Settings and root build"): `Csuporka-mobile`, the shared catalog as `libs`, typesafe project accessors, `includeBuild("../contract")`; switch `:androidApp` to `implementation(projects.shared)`; verify `./gradlew projects` in `mobile/` names the root project `Csuporka-mobile`, lists exactly `:shared` and `:androidApp`, and shows `contract` as an included build
- [ ] 2.3 Add `implementation("com.prekogdevs.csuporka:contract")` to `:shared`'s `commonMain`, and `allWarningsAsErrors = true` to both modules (design, "Contract dependency", "Compiler settings"); verify with `./gradlew :shared:dependencies --configuration androidRuntimeClasspath` that the contract resolves to the `contract/` project, and that `grep -rnE '"[0-9]+\.[0-9]+' mobile/*.kts mobile/*/build.gradle.kts` finds no library or plugin version

## 3. Packages, namespaces and iOS target

- [ ] 3.1 Move the `:shared` sources and tests to `com.prekogdevs.csuporka.mobile` and set its namespace to match; move `MainActivity` to `com.prekogdevs.csuporka.mobile.android` and set the `:androidApp` namespace to match; update the `Res` import in `App.kt` to the newly generated package (design, "Packages and namespaces"); verify `grep -rn "package com.prekogdevs.csuporka$\|package com.prekogdevs.csuporka.shared" mobile/shared/src mobile/androidApp/src` finds nothing and `./gradlew build` in `mobile/` passes with warnings as errors
- [ ] 3.2 Set `IPHONEOS_DEPLOYMENT_TARGET = 17.0` in both build configurations of `mobile/iosApp/iosApp.xcodeproj/project.pbxproj`; verify `grep -c "IPHONEOS_DEPLOYMENT_TARGET = 17.0" …/project.pbxproj` prints 2 and the `xcodebuild` command from design ("CI") succeeds locally in `mobile/`
- [ ] 3.3 Verify the store identity and minimums: `aapt2 dump badging` (or `apkanalyzer manifest print`) on the debug APK shows package `com.prekogdevs.csuporka` and `minSdkVersion` 28; the built iOS app's `Info.plist` shows `CFBundleIdentifier` `com.prekogdevs.csuporka` and `MinimumOSVersion` 17.0
- [ ] 3.4 Launch the app on an Android emulator or device and on an iOS simulator; verify on both (screenshot via `adb exec-out screencap -p` and `xcrun simctl io booted screenshot`, or the user's confirmation) that the template's demo screen appears and its button shows the greeting

## 4. CI

- [ ] 4.1 Create `.github/workflows/mobile.yml` per design ("CI"); verify the file parses as YAML (`ruby -ryaml -e 'YAML.load_file(ARGV[0])'`), its push paths are exactly `mobile/**`, `contract/**`, `gradle/libs.versions.toml` and the workflow file, the `android` job runs on `ubuntu-latest` and the `ios` job on `macos-latest` with the commands from design, and no job runs `androidDeviceTest`
- [ ] 4.2 After the user approves the commits and the push, verify on GitHub (`gh run list`, `gh run view`) that the mobile workflow's `android` and `ios` jobs both pass on that push, and that the contract and backend workflows also ran and passed if the push changed the catalog

## 5. Documentation

- [ ] 5.1 Update `mobile/AGENTS.md` §3 and §7, rewrite `mobile/README.md`, and update the root `README.md` per design ("Documentation"); verify every command in them runs as written and every path they name exists
- [ ] 5.2 Update `docs/breakdown/chunks/03-app-scaffolding.md` (a "Changes" section with the three changes; the minimum OS versions, localization and crash reporting questions answered) and `docs/breakdown/OVERVIEW.md` (the `mobile/` line; the localization global open question answered); verify every decision they cite exists in `openspec/changes/app-scaffolding-build/decisions.md`

## 6. Final checks

- [ ] 6.1 Verify `./gradlew build` passes in `mobile/`, `contract/` and `backend/` (the backend with a running container runtime), and `openspec validate app-scaffolding-build --strict` reports the change valid
- [ ] 6.2 Verify `git status` lists no `local.properties`, no secret file and no build output among the files to commit

## Workflow follow-up

- Archive the change and sync `mobile/mobile-build` into the main specs after the user's review.
