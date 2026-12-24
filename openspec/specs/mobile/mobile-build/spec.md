# mobile-build Specification

## Purpose

Defines how the app is built: its modules, its identity and minimum OS versions, where its versions come from, how it consumes the shared contract, how strict compilation is, and which automated check guards it.

## Requirements

### Requirement: The app builds as its own build

The app SHALL build with `./gradlew build` inside `mobile/`, as a build separate from `contract/` and `backend/`, without the backend being present or built. Building the iOS targets needs a Mac with Xcode.

#### Scenario: Full build on a Mac
- **GIVEN** a Mac with Xcode and the Android SDK
- **WHEN** a developer runs `./gradlew build` inside `mobile/`
- **THEN** the build succeeds, compiles the Android and both iOS targets, and runs the tests

### Requirement: The app has one shared module and an Android shell

The app build SHALL consist of exactly two modules: `:shared`, which holds the UI and logic for both platforms, and `:androidApp`, the Android shell. The iOS shell SHALL be the Xcode project in `mobile/iosApp/`, which uses `:shared`.

#### Scenario: Listing the modules
- **WHEN** a developer lists the projects of the app build
- **THEN** the list holds `:shared` and `:androidApp` and no other module

#### Scenario: Dependency of the Android shell
- **WHEN** the project dependencies of `:androidApp` are listed
- **THEN** `:shared` appears among them

### Requirement: The app keeps its store identity

The Android app SHALL have the applicationId `com.prekogdevs.csuporka`, and the iOS app the bundle identifier `com.prekogdevs.csuporka`.

#### Scenario: Built Android app
- **WHEN** the debug Android app is built and its package name is inspected
- **THEN** the package name is `com.prekogdevs.csuporka`

#### Scenario: Built iOS app
- **WHEN** the iOS app is built and its bundle identifier is inspected
- **THEN** the bundle identifier is `com.prekogdevs.csuporka`

### Requirement: The app runs on Android 9 and iOS 17 or later

The app SHALL install and launch on Android 9 (API level 28) or later and on iOS 17 or later, and SHALL declare no lower minimum.

#### Scenario: Android minimum
- **WHEN** the built Android app's minimum SDK is inspected
- **THEN** it is 28

#### Scenario: iOS minimum
- **WHEN** the iOS app's minimum deployment target is inspected
- **THEN** it is 17.0

### Requirement: The app consumes the contract from source

The app's shared module SHALL compile the contract from the sibling `contract/` folder on Android and both iOS targets, as required by `specs/contract/contract-build`, requirement "The backend and the app consume the contract from source".

#### Scenario: Contract compiled as part of the app build
- **WHEN** a developer runs `./gradlew build` inside `mobile/`
- **THEN** the contract is compiled from `contract/` for the Android and iOS targets as part of that build

#### Scenario: A contract change reaches the app
- **WHEN** a contract type is renamed in `contract/` and code in `:shared` still uses the old name
- **THEN** the app build fails without any version being published

### Requirement: Library versions come from the shared catalog

The app SHALL take every library and plugin version from the shared version catalog at `gradle/libs.versions.toml` in the repository root. `mobile/` SHALL have no version catalog of its own, and no build file in `mobile/` SHALL state a library or plugin version.

#### Scenario: Kotlin version changes in one place
- **WHEN** the Kotlin version in `gradle/libs.versions.toml` is changed
- **THEN** the app builds with the new Kotlin version, with no edit inside `mobile/`

#### Scenario: No library or plugin version in a build file
- **WHEN** the build files in `mobile/` are searched for library and plugin version strings
- **THEN** none is found

### Requirement: App code compiles without warnings

The app's Kotlin code SHALL NOT compile with any compiler warning, on any target.

#### Scenario: Compiler warning
- **WHEN** Kotlin code in `:shared` or `:androidApp` produces a compiler warning
- **THEN** the app build fails

### Requirement: App changes are checked automatically

A push SHALL start an automated check of the app when it changes anything in `mobile/`, in `contract/`, in the shared version catalog or in the app's own workflow, and SHALL NOT start it otherwise. The check builds the Android app, builds the iOS app from its Xcode project for the simulator, and runs the app's tests on the Android host, on an Android emulator and on the iOS simulator.

#### Scenario: Push changing the app
- **WHEN** a push changes a file in `mobile/`
- **THEN** the automated app check runs and reports success or failure on that push

#### Scenario: Push changing the contract
- **WHEN** a push changes a file in `contract/`
- **THEN** the automated app check runs, and so do the automated contract and backend builds

#### Scenario: Broken iOS shell
- **WHEN** a push leaves the Swift code or the Xcode project of the iOS app unable to compile
- **THEN** the automated app check fails

#### Scenario: Failing test
- **WHEN** a push makes one of the app's tests fail on the Android host or on the iOS simulator
- **THEN** the automated app check fails

#### Scenario: Failing device test
- **WHEN** a push makes one of the app's device tests fail on the Android emulator
- **THEN** the automated app check fails

#### Scenario: Push changing only other files
- **WHEN** a push changes only files outside `mobile/`, `contract/`, the shared version catalog and the app's workflow
- **THEN** the automated app check does not run

### Requirement: A build belongs to one environment

Every build of the app SHALL belong to exactly one environment, `local`, `staging` or `production`, chosen at build time by the Gradle property `csuporka.environment`. Without the property the build SHALL belong to `local`. Any other value SHALL fail the build. Android and iOS builds SHALL read the same setting.

#### Scenario: No environment given
- **WHEN** a developer builds the app without setting `csuporka.environment`
- **THEN** the build belongs to the `local` environment

#### Scenario: Staging build
- **WHEN** a developer builds the app with `-Pcsuporka.environment=staging`
- **THEN** the build belongs to the `staging` environment on Android and on iOS

#### Scenario: Unknown environment
- **WHEN** a developer builds the app with `-Pcsuporka.environment=prod`
- **THEN** the build fails and names the allowed values `local`, `staging` and `production`

### Requirement: Xcode builds take the environment from the iOS configuration

A build of the iOS app from its Xcode project SHALL take its environment from the setting `CSUPORKA_ENVIRONMENT` in the iOS app's configuration file, which SHALL default to `local`. The setting SHALL be overridable on the `xcodebuild` command line.

#### Scenario: Default Xcode build
- **WHEN** the iOS app is built from Xcode without changing `CSUPORKA_ENVIRONMENT`
- **THEN** the build belongs to the `local` environment

#### Scenario: Override on the command line
- **WHEN** the iOS app is built with `xcodebuild ... CSUPORKA_ENVIRONMENT=staging`
- **THEN** the build belongs to the `staging` environment

### Requirement: The app does not show its environment

The app SHALL NOT show the user which environment its build belongs to.

#### Scenario: Staging build on a device
- **WHEN** a `staging` build of the app is launched
- **THEN** no screen shows the environment's name
