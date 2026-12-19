# Tasks

## 1. Repo-level files

- [x] 1.1 Add `gradle/libs.versions.toml` at the repo root with `kotlin = "2.5.0"` and the plugin `kotlinMultiplatform`, using the key names from `mobile/gradle/libs.versions.toml` (design, "Layout"); verify the file parses by completing task 2.2
- [x] 1.2 Extend the root `.gitignore` with the rules from design, "Repo-level files"; verify with `git status --ignored` after task 2.4 that `contract/.gradle/`, `contract/build/` and `contract/.kotlin/` are ignored and no build output is untracked

## 2. The `contract/` build

- [x] 2.1 Add the Gradle 9.9.3 wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/`) to `contract/`, and set the daemon JVM criteria to JDK 21 with `./gradlew updateDaemonJvm --jvm-version=21`; verify that `./gradlew --version` inside `contract/` reports Gradle 9.9.3 and a JDK 21 daemon
- [x] 2.2 Write `contract/settings.gradle.kts` (project name `contract`, catalog `libs` from `../gradle/libs.versions.toml`, repositories) and `contract/gradle.properties`; verify `./gradlew help` succeeds inside `contract/`
- [x] 2.3 Write `contract/build.gradle.kts`: group `com.prekogdevs.csuporka`, targets `jvm()` (bytecode 11), `iosArm64()` and `iosSimulatorArm64()`, `explicitApi()` and `allWarningsAsErrors`; verify `./gradlew tasks` lists `jvmJar`, `compileKotlinIosArm64` and `compileKotlinIosSimulatorArm64`
- [x] 2.4 Run `./gradlew build` inside `contract/` on the Mac and verify it succeeds with no Android SDK involved (spec `contract/contract-build`, "The contract builds on its own")
- [x] 2.5 Check the JVM variant's Java level with `./gradlew outgoingVariants` and verify `org.gradle.jvm.version` is 11 on the JVM API and runtime variants; if it is not, set it to 11 in `build.gradle.kts` and repeat 2.4 (design, "Risks")
  - Result: the JVM variants carry no `org.gradle.jvm.version` attribute at all, so Gradle rejects them for no consumer's Java level; nothing to set. The daemon JVM criteria were copied from `mobile/gradle/gradle-daemon-jvm.properties` (2.1), because `updateDaemonJvm` needs a toolchain download repository, which the design leaves out
- [x] 2.6 Verify the bytecode level and the strictness settings. Temporarily add a source file with one class: `javap -v` must show major version 55 on its compiled class. Leave out the class's visibility modifier, and the build must fail. Then delete the file, and verify `git status` shows no source under `contract/src/` (spec, "The contract serves the JVM and both iOS targets" and "The contract's public surface is explicit")

## 3. Rule files and README

- [x] 3.1 Write `contract/AGENTS.md` and an identical `contract/CLAUDE.md` with only what holds now: purpose, targets, bytecode 11 on JDK 21, explicit API and warnings as errors, package `com.prekogdevs.csuporka.contract`, versions from the shared catalog, consumers `backend/` and `mobile/`, and that a breaking change affects both; verify each statement against `contract/build.gradle.kts` and `contract/settings.gradle.kts`
- [x] 3.2 Write the root `README.md` in English: the three sibling builds, `includeBuild("../contract")`, the shared catalog, which IDE opens which folder (IntelliJ IDEA: `backend/` and `contract/`; Android Studio: `mobile/`), and where planning lives; verify every path it names exists and every command it gives runs as written

## 4. CI

- [x] 4.1 Add `.github/workflows/contract.yml` as in design, "CI" (push with the `paths` filter, `ubuntu-latest`, JDK 21, Gradle caching, `./gradlew jvmJar jvmTest` in `contract/`); verify the same command succeeds locally in `contract/`, and that the `paths` filter lists `contract/**`, `gradle/libs.versions.toml` and the workflow file

## 5. Inclusion check (not committed)

- [x] 5.1 In `backend/`, temporarily add `includeBuild("../contract")` and `implementation("com.prekogdevs.csuporka:contract")`. Verify that `./gradlew dependencies --configuration compileClasspath` shows the contract substituted by the included build, and that `./gradlew compileKotlin` succeeds. Then revert, and verify `git status backend/` is clean
- [x] 5.2 In `mobile/`, temporarily add `includeBuild("../contract")` and the contract dependency to `commonMain` of `mobile/shared`. Verify that `./gradlew :shared:compileAndroidMain :shared:compileKotlinIosSimulatorArm64` succeeds, and that the Android variant resolves the contract's JVM output. Then revert, and verify `git status mobile/` is clean (spec, "The backend and the app consume the contract from source")

## Workflow follow-up

- After the user approves a push, confirm the first run of the contract workflow on GitHub is green.
- Review the change, then archive it and sync `contract/contract-build` into `openspec/specs/`.
