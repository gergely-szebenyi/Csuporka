# Design

## Context

See proposal.md, "Why". The repo root holds only `backend/`, `mobile/`, planning folders and a `.gitignore` with `.DS_Store`. Both existing builds use Gradle 9.9.3. `mobile/` runs its Gradle daemon on JDK 21 through daemon JVM criteria (`mobile/gradle/gradle-daemon-jvm.properties`), uses Kotlin 2.5.0 and has its own catalog. `backend/` uses Kotlin 2.4.21 and a Java 25 toolchain. Neither depends on `contract/` yet.

## Goals / Non-Goals

**Goals:**
- A `contract/` build that `./gradlew build` builds on a Mac and that a Linux runner can build for the JVM, as the spec `contract/contract-build` requires.
- Early proof that both consumers can resolve it, before the scaffolding chunks depend on it.

**Non-Goals:**
- Any Kotlin source in `contract/`, or the serialization plugin and libraries.
- Editing `backend/` or `mobile/` files beyond the reverted check in D6.
- Convention plugins or a `build-logic/` build: one project has nothing to share them with.

## Decisions

### Layout (D5, D12, D15)

```
gradle/libs.versions.toml         shared catalog: kotlin = 2.5.0, plugin kotlinMultiplatform
contract/
  settings.gradle.kts             rootProject.name = "contract"; catalog "libs" from ../gradle/libs.versions.toml;
                                  pluginManagement and dependencyResolutionManagement use mavenCentral (+ plugin portal)
  build.gradle.kts                group = "com.prekogdevs.csuporka"; plugin alias(libs.plugins.kotlinMultiplatform)
  gradle.properties               configuration cache and build cache on, Kotlin code style official
  gradle/gradle-daemon-jvm.properties
  gradle/wrapper/, gradlew, gradlew.bat
  AGENTS.md, CLAUDE.md
```

The root project is the library, so the consumers' `includeBuild("../contract")` substitutes `com.prekogdevs.csuporka:contract` with no extra mapping. The catalog keys follow `mobile/gradle/libs.versions.toml` (`kotlin`, `kotlinMultiplatform`), so `app-scaffolding` can merge that catalog into the shared one by moving lines.

### Targets and compiler settings (D3, D4, D9)

- Targets: `jvm()`, `iosArm64()` and `iosSimulatorArm64()`. No framework binaries: `mobile/shared` builds the framework the iOS app links, and the contract reaches it as a dependency.
- JDK 21 comes from the daemon JVM criteria (`./gradlew updateDaemonJvm --jvm-version=21`, as in `mobile/`), not from a separate Java toolchain, so no toolchain resolver plugin is needed.
- `jvm { compilerOptions { jvmTarget = JVM_11 } }` sets the bytecode level. The JVM variant must also advertise Java 11 to Gradle's variant matching (`org.gradle.jvm.version`). The task that builds the contract checks what the published variant advertises, and sets it to 11 if it shows another value (see Risks).
- `kotlin { explicitApi() }` and `compilerOptions { allWarningsAsErrors = true }` apply to every target.

### Tests (D10)

There is no test source set. `./gradlew build` still runs the test tasks, which find no tests and pass.

### CI (D7, D8)

`.github/workflows/contract.yml`:
- Runs on `push` with a `paths` filter: `contract/**`, `gradle/libs.versions.toml` and `.github/workflows/contract.yml`.
- Runs on `ubuntu-latest`: check out the repo, set up JDK 21 and Gradle's caching action, then run `./gradlew jvmJar jvmTest` in `contract/`.

The workflow names the JVM tasks explicitly. On Linux, Kotlin skips the iOS targets with a warning, and `build` would suggest more is checked than is.

### Repo-level files (D11, D13, D14)

- The root `.gitignore` gains `.gradle/`, `build/`, `.kotlin/`, `.idea/`, `*.iml`, `local.properties` and `xcuserdata/`, next to `.DS_Store`.
- The root `README.md` covers the three sibling builds, `includeBuild("../contract")`, the shared catalog, which IDE opens which folder, and where the planning lives.
- `contract/AGENTS.md` is the rule file. `contract/CLAUDE.md` holds the same text, the same pairing `backend/` and `mobile/` use.

### Inclusion check (D6)

The check is done by hand, and reverted:
- **Backend:** add `includeBuild("../contract")` to `backend/settings.gradle.kts` and `implementation("com.prekogdevs.csuporka:contract")` to `backend/build.gradle.kts`. Then run `./gradlew dependencies --configuration compileClasspath` and `./gradlew compileKotlin` in `backend/`.
- **Mobile:** add the same `includeBuild` to `mobile/settings.gradle.kts` and the dependency to `commonMain` of `mobile/shared`. Then run `./gradlew :shared:compileAndroidMain :shared:compileKotlinIosSimulatorArm64` in `mobile/`.

The contract has no classes, so compiling proves only that each consumer resolves the right variant. Variant resolution is the risk being checked. Afterwards, `git status` must show no change under `backend/` or `mobile/`.

## Risks / Trade-offs

- [The JVM variant advertises the daemon's Java 21 instead of 11, and the Android variant of `mobile/shared` refuses it] → The D6 check shows it. The fix is to set the variant's Java level to 11 in `contract/build.gradle.kts`, without changing D3.
- [Compiling on JDK 21 with bytecode 11 lets code call JDK 12+ APIs that are missing at run time on older JVMs] → The contract holds plain data types and calls no JDK API. If that changes, add `-Xjdk-release=11`.
- [`backend/` is still on Kotlin 2.4.21 while the contract builds with 2.5.0] → The check passes because the contract is empty. `be-scaffolding` moves `backend/` to the shared catalog's 2.5.0 before it uses any contract type.
- [The iOS outputs are not checked in CI (D7)] → Run `./gradlew build` on the Mac before pushing a contract change. The `mobile/` CI from `app-scaffolding` covers the iOS outputs later.
- [`allWarningsAsErrors` can fail the build on a Kotlin upgrade that adds new warnings] → This is intended. Fix the warning, don't lower the setting.

## Migration Plan

Nothing to migrate: no build depends on `contract/` yet. To roll back, remove `contract/`, `gradle/libs.versions.toml`, `README.md` and the workflow, and restore the old `.gitignore`.
