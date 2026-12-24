# Spec Delta

## ADDED Requirements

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

## MODIFIED Requirements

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
