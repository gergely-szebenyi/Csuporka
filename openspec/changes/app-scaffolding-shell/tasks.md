# Tasks

## 1. Versions and catalog

- [x] 1.1 Look up the latest stable release of each library in design ("Catalog entries") and check in its release notes that it works with Kotlin 2.5.0 and Compose Multiplatform 1.13.0. For the androidx ui-test artifacts, pick the release that matches the Jetpack Compose version Compose Multiplatform 1.13.0 is based on. Record the chosen versions in this task. If a library has no stable release that fits, stop and ask the user.
  - Chosen on 2026-12-23, from Maven Central, Google Maven and the Compose Multiplatform 1.13.0 changelog ("Components" table):
    - `navigation-compose` 2.10.0: the version the Compose Multiplatform 1.13.0 table lists, and the newest stable.
    - `koin-bom` 4.2.2: newest stable; 4.3.0-Beta1 is a beta. Its release notes list no compatibility limit.
    - `material3-adaptive-navigation-suite` 1.13.0: the same version as `material3`. Its module metadata requires `adaptive` 1.2.0 (stable), which provides `currentWindowAdaptiveInfo()`, so no `compose-material3-adaptive` entry is added. The Compose Multiplatform 1.13.0 table lists `adaptive` 1.4.0-alpha01, which is not stable and not used.
    - `compose-uiTest` 1.13.0: the Compose Multiplatform version.
    - `ui-test-junit4-android` and `ui-test-manifest` 1.13.0: Compose Multiplatform 1.13.0 is based on Jetpack Compose UI 1.13.0.
    - `reactivecircus/android-emulator-runner` v2 (latest release v2.38.0), for task 4.1.
- [x] 1.2 Add the entries from 1.1 to the `# Mobile` parts of `gradle/libs.versions.toml`. Verify that `./gradlew build` still passes in `contract/` and that `./gradlew help` passes in `backend/` with the extended catalog.

## 2. Environment and Koin

- [x] 2.1 Add `config/Environment.kt` and the `generateBuildEnvironment` task in `shared/build.gradle.kts`, wired into `commonMain` (design, "Environment"). Verify all of the following:
  - `./gradlew :shared:compileKotlinIosSimulatorArm64` writes `BuildEnvironment.kt` with `LOCAL`;
  - with `-Pcsuporka.environment=staging` it writes `STAGING`;
  - with `-Pcsuporka.environment=prod` the build fails with a message naming `local`, `staging` and `production`.
- [x] 2.2 Add the Koin BOM, `koin-core` and `koin-compose` to `:shared`, then `config/ConfigModule.kt` and `app/Koin.kt` with `appModules` and `initKoin()`, plus `app/KoinModulesTest.kt` (design, "Koin", "Tests"). Verify `KoinModulesTest` passes in `./gradlew :shared:testAndroidHostTest :shared:iosSimulatorArm64Test`.
- [x] 2.3 Add `CsuporkaApplication` to `:androidApp` with `koin-android`, and register it in the manifest. Add `init()` to `iOSApp.swift` calling the generated `doInitKoin`, with the signature confirmed from the framework header. Add `CSUPORKA_ENVIRONMENT=local` to `Config.xcconfig` and `-Pcsuporka.environment="$CSUPORKA_ENVIRONMENT"` to the Xcode build phase (design, "Koin", "Environment"). Verify all of the following:
  - `./gradlew :androidApp:assembleDebug` passes;
  - the `xcodebuild` command from `mobile/AGENTS.md` §7 succeeds;
  - the same command with `CSUPORKA_ENVIRONMENT=staging` regenerates `BuildEnvironment.kt` with `STAGING`.

## 3. Navigation shell and strings

- [x] 3.1 Delete the demo code listed in design ("Demo code removal"). Add `composeResources/values/strings.xml` with the three tab labels, and set `packageOfResClass` to `com.prekogdevs.csuporka.mobile.resources` (D24). Verify the generated `Res` is in that package and `grep -rn "Greeting\|getPlatform\|compose_multiplatform" mobile/shared/src mobile/androidApp/src` finds nothing.
- [x] 3.2 Add the serialization plugin, Navigation Compose and the material3-adaptive navigation suite to `:shared`. Then add the tab graphs and placeholder screens in `.planner`, `.shopping` and `.profile`, and `TopLevelTab`, `AppNavigation` and `App()` in `.app` (design, "Navigation structure", "Bar or rail", "Placeholder screens"). `MainViewController` and `MainActivity` call the new `App()`. Verify that `./gradlew build` in `mobile/` passes with warnings as errors, and that `grep -rn 'Text("' mobile/shared/src/commonMain` finds no hard-coded user-facing text.
- [x] 3.3 Add the UI test libraries and the `*UiTest` host exclusion to `shared/build.gradle.kts`. Then add `app/AppNavigationUiTest.kt` with the cases listed in design ("Tests") (D22, D25). Verify the test passes in `./gradlew :shared:iosSimulatorArm64Test` and `./gradlew :shared:connectedAndroidDeviceTest` (the local `Pixel_8` emulator), and is not run by `:shared:testAndroidHostTest`.
- [x] 3.4 Launch the app on the Android emulator, on the iOS simulator and on a window 600dp or wider (a tablet AVD or an iPad simulator). Take screenshots, or get the user's confirmation, to verify all of the following:
  - the app starts on Tervező;
  - the bar shows Bevásárlás, Tervező, Profil, and the rail shows Tervező, Bevásárlás, Profil;
  - switching tabs shows each placeholder;
  - on Android, the system back button from Profil goes to Tervező and then leaves the app;
  - rotating keeps the selected tab.

## 4. CI

- [x] 4.1 Add the emulator step to the `android` job of `.github/workflows/mobile.yml` (design, "CI"). Verify the file parses as YAML (`ruby -ryaml -e 'YAML.load_file(ARGV[0])'`), and that the new step runs `:shared:connectedAndroidDeviceTest` on API 35 x86_64 after KVM is enabled.
- [x] 4.2 After the user approves the commits and the push, verify on GitHub (`gh run list`, `gh run view`) that the mobile workflow's `android` job, including the emulator step, and its `ios` job pass on that push. If a job is cancelled because no runner was available, re-run it. Also verify that the contract and backend workflows ran and passed, since the push changes the catalog.

## 5. Documentation

- [x] 5.1 Update `mobile/AGENTS.md` §3 and §7 and `mobile/README.md` per design ("Documentation"). Verify that every command in them runs as written and every path they name exists.
- [x] 5.2 Update `docs/breakdown/chunks/03-app-scaffolding.md`, `docs/breakdown/chunks/05-app-api-client.md` and `docs/breakdown/OVERVIEW.md` (D20). Verify `grep -rn "Csupor (centre" docs/breakdown` finds nothing, and every decision the docs cite exists in `openspec/changes/app-scaffolding-shell/decisions.md`.

## 6. Final checks

- [x] 6.1 Verify that `./gradlew build` passes in `mobile/` and `contract/`, and that `openspec validate app-scaffolding-shell --strict` reports the change valid.
- [x] 6.2 Verify that `git status` lists no `local.properties`, no secret file and no build output among the files to commit.

## Workflow follow-up

- Archive the change and sync `mobile/app-navigation`, `mobile/app-localization` and `mobile/mobile-build` into the main specs after the user's review.
