# contract-build Specification

## Purpose

Defines how the shared contract is built: which platforms it serves, how the backend and the app consume it from source, and which checks guard it before either side sees a change.

## Requirements

### Requirement: The contract builds on its own

The contract SHALL build as a standalone build in its own folder, without the backend or the app being present or built, and without any Android SDK.

#### Scenario: Full build on a Mac
- **WHEN** a developer runs `./gradlew build` inside `contract/` on a Mac with Xcode
- **THEN** the build succeeds and produces the JVM output and the output for both iOS targets

#### Scenario: Build on a machine without an Android SDK
- **GIVEN** a machine with no Android SDK installed
- **WHEN** the JVM output of the contract is built there
- **THEN** the build succeeds

### Requirement: The contract serves the JVM and both iOS targets

The contract SHALL produce a JVM output usable by Java 11 or later, and iOS outputs for physical devices and for the simulator on Apple silicon. It SHALL have no Android-specific output; the Android app uses the JVM output.

#### Scenario: JVM output runs on Java 11
- **WHEN** the classes in the contract's JVM output are inspected
- **THEN** their bytecode version is Java 11 (major version 55)

#### Scenario: iOS outputs match the app
- **WHEN** the app builds for an iPhone or for the simulator on an Apple-silicon Mac
- **THEN** the contract provides an output for that target

### Requirement: The backend and the app consume the contract from source

The backend and the app SHALL be able to depend on the contract by its coordinates `com.prekogdevs.csuporka:contract` while compiling it from the sibling `contract/` folder, with no published version in between.

#### Scenario: Backend resolves the contract
- **WHEN** the backend includes the `contract/` folder and declares a dependency on the contract
- **THEN** the backend compiles against the contract's JVM output

#### Scenario: Android app resolves the contract
- **WHEN** the app's shared module includes the `contract/` folder and declares a dependency on the contract
- **THEN** its Android variant compiles against the contract's JVM output, and its iOS variants against the matching iOS outputs

### Requirement: The contract's public surface is explicit

Every public declaration in the contract SHALL state its visibility explicitly, and the contract SHALL NOT compile with any compiler warning.

#### Scenario: Missing visibility modifier
- **WHEN** a declaration in the contract has no explicit visibility modifier
- **THEN** the contract build fails

#### Scenario: Compiler warning
- **WHEN** contract code produces a compiler warning
- **THEN** the contract build fails

### Requirement: Library versions come from the shared catalog

The contract SHALL take its library and plugin versions from the shared version catalog at `gradle/libs.versions.toml` in the repository root, not from versions written in its own build files.

#### Scenario: Kotlin version changes in one place
- **WHEN** the Kotlin version in `gradle/libs.versions.toml` is changed
- **THEN** the contract builds with the new Kotlin version, with no edit inside `contract/`

### Requirement: Contract changes are checked automatically

A push SHALL start an automated build of the contract's JVM output when it changes anything in `contract/`, the shared version catalog or the contract's own workflow, and SHALL NOT start it otherwise.

#### Scenario: Push changing the contract
- **WHEN** a push changes a file in `contract/`
- **THEN** the automated contract build runs and reports success or failure on that push

#### Scenario: Push changing only other files
- **WHEN** a push changes only files outside `contract/`, the shared version catalog and the contract's workflow
- **THEN** the automated contract build does not run
