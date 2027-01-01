# Test-first workflow: project facts

The `tdd-*` agents and the `openspec-apply-tdd` skill read this file for everything that depends on
this codebase. Keep it current when the build or the test setup changes. Where test code lives is set
in `tdd.conf` next to this file; the hook and the scripts use that.

The repository holds three sibling Gradle builds: `contract/`, `backend/` and `mobile/`. There is no
root build: run each command from the folder of its build.

## Schemas

- Test-first schema: `decisions-first-tdd`
- Plain schema (changes with nothing a test could observe): `decisions-first`
- The `Workflow` line of a change (test-first or plain, and which parts) is in its `decisions.md`.

## Project rules

- `contract/AGENTS.md`, `backend/AGENTS.md`, `mobile/AGENTS.md`: read the file of each build you touch.
  They win over every skill. Each has its own testing and commands sections.
- Test skills, backend: `backend/.claude/skills/spring-unit-testing/SKILL.md` and
  `spring-integration-testing`. Mobile: `mobile/.claude/skills/kmp-unit-testing/SKILL.md`,
  `kmp-integration-testing` and `kmp-ui-testing`. The unit testing skills hold the method for
  adversarial tests and its break vectors.
- The other skills in those two folders cover production code; the skills map at the end of each
  `AGENTS.md` says which one fits a task.
- Rules both sides must agree on are in `openspec/specs/contract/`.

## Test code

| Build | Where | Tools |
|---|---|---|
| `contract` | `src/commonTest` | `kotlin.test`, as the existing tests do |
| `backend` | `<module>/src/test`, shared fixtures in `common/src/testFixtures` and `identity/src/testFixtures` | JUnit, AssertK, hand-written fakes, Testcontainers Postgres (never Supabase, never the compose database) |
| `mobile` | `shared/src/commonTest`; platform-only tests in `androidHostTest`, `androidDeviceTest`, `iosTest` | `kotlin.test`, AssertK, hand-written fakes, Ktor `MockEngine`, Compose UI test |

Test levels, cheapest first:

- `contract`: unit. Every JSON type has a test with its exact text, in both directions.
- `backend`: unit (fakes, `MutableClock`, no Spring) → persistence and concurrency (the module's own
  `*TestApplication`, Testcontainers) → end to end (`:app`).
- `mobile`: unit (ViewModels, mappers, validators) → integration (`MockEngine`) → UI (`*UiTest`).
  A test that reads Compose resources without rendering is named `*ResourceTest`. The Android host run
  skips both kinds; they run on the iOS simulator and on an Android emulator.

No test writes expected-value files (snapshots or golden files), so no flag is needed to prevent it.

## Commands

| Purpose | `contract/` | `backend/` | `mobile/` |
|---|---|---|---|
| Full check | `./gradlew build` | `./gradlew build` (needs a running container runtime) | `./gradlew build` |
| Compile the tests | `./gradlew compileTestKotlinJvm` | `./gradlew testClasses` | `./gradlew :shared:compileAndroidHostTest :shared:compileTestKotlinIosSimulatorArm64` |
| Tests of one area | `./gradlew jvmTest` | `./gradlew :<module>:test` | `./gradlew :shared:testAndroidHostTest`; for `*UiTest` and `*ResourceTest`: `./gradlew :shared:iosSimulatorArm64Test` |

Narrow a test run with `--tests '<fully qualified class>'`. A change in `contract/` compiles into the
other two builds: run the full check of all three.

`./gradlew staticAnalysis` in `static-analysis/` checks the code of every build in seconds. Run it with
the last full check.

## Areas

- `contract/...` → `contract`
- `backend/<module>/...` → the module: `app`, `common`, `identity`, `recipes` and the ones added later
- `mobile/shared/...` → `shared`. `mobile/androidApp` is a thin shell; `mobile/iosApp` is checked with
  the `xcodebuild` command in `mobile/AGENTS.md`

## Scaffold

- A scaffold body is `TODO()`, for every function and getter that holds logic. Data classes, enums,
  interfaces, State/Action types, constants and Spring annotations are written in full. A composable
  scaffold is an empty body with the full parameter list. A Flyway migration is not a scaffold; it
  belongs to a `[green]` task, unless the application context needs it to start.
- Calling it fails with `kotlin.NotImplementedError: An operation is not implemented.` Over HTTP this
  is a 500 problem response.
- Warnings fail the `contract` and `backend` builds. Don't suppress one to get a scaffold through.

## Acceptance tests

- `contract`: none. It is a library; `C` tests cover its scenarios.
- `backend`: the whole app over HTTP, as `<Feature>EndToEndTest` in `:app` with `@EndToEndTest`. Use the
  existing helpers (`authenticatedClient`, `expectProblem`, `IdentityFixtures`). Write requests and
  responses as JSON, not with the change's DTO classes.
- `mobile`: the screen with its real ViewModel and fake repositories, as `*UiTest` in
  `shared/src/commonTest`. Drive it through the UI and assert what the user sees. Find elements by the
  text, content description or test tag the design names; if it names none, that is an open question.
  A flow across screens goes through the app's navigation, as in the `*NavigationUiTest` classes.
- They use only the public interface of that level, never types or functions the change adds. On
  mobile, the scaffolded screen and ViewModel needed to open the screen are the exception.

## Mutation testing

- `contract` and `mobile`: `./gradlew mutationReport` (PIT; full task name). `backend` has none: the
  adversary works from the code there.
- Report: `contract/build/reports/pitest/mutations.xml` and
  `mobile/shared/build/reports/pitest/mutations.xml`, one `<mutation>` element per mutant. The HTML is
  `index.html` next to it.
- Survived: status `SURVIVED` or `NO_COVERAGE`.
- UI code is left out. Many survivors in `suspend` code and inlined lambdas come from the Kotlin
  compiler: read the line before writing a test for one.

## Git

- No agent commits or pushes. After the last check the coordinator proposes the commits, and the user
  approves each one. Pushing needs its own approval.
- Never propose a commit while anything fails to compile or a test fails.
- Work happens on `main`. Messages: imperative mood, capitalized, no type prefix, no trailing period,
  a subject of at most about 72 characters (`Add`, `Fix`, `Update`, `Test`, ...).
- Never commit secrets, and leave `mobile/iosApp/iosApp.xcodeproj/project.pbxproj` out unless the
  change is about it.
