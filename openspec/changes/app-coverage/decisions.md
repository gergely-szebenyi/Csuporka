# Decisions: app-coverage

Chunk: none (tooling before wave 4)
Confirmed by the user on 2026-12-31: a short version of the bootcamp's coverage setup, for the backend and the app.

## Summary

`./gradlew coverageReport` in `mobile/` shows which lines the tests run. `./gradlew coverageDiff` shows the same for only the changed lines. Both work only on demand: normal builds and CI don't change, and no minimum is enforced.

## Decisions

### D1: Tool

- **Question**: What measures the coverage?
- **Decision**: Kover 0.9.11, through its own report tasks.
- **Alternatives**: JaCoCo
- **Why**: chosen by the agent at the user's request; Kover supports Kotlin Multiplatform, so both builds use the same tool.
- **Depends on**: none

### D2: What counts

- **Question**: Which tests count?
- **Decision**: The Android host tests of `:shared`. The UI and resource tests, which run only on a device or simulator, don't count.
- **Alternatives**: add the device tests
- **Why**: chosen by the agent at the user's request
- **Depends on**: D1

### D3: What is left out

- **Question**: Which code is not in the report?
- **Decision**: The UI (`@Composable` functions, the design system, and files named `*Screen`, `*Sheet` or `*Navigation`), Android's own code, Koin modules and generated code. Logic must not sit in those UI files, because the report would not show it.
- **Alternatives**: keep the UI in and accept a low number; run the UI tests on the host
- **Why**: chosen by the agent at the user's request; the number then shows how well the logic is tested.
- **Depends on**: D2

### D4: Only on demand

- **Question**: When does Kover run?
- **Decision**: Only when `coverageReport` or `coverageDiff` is asked for by its full name. Otherwise the plugin is not applied and the tasks do not exist.
- **Alternatives**: always apply it, with the measuring switched off
- **Why**: chosen by the agent at the user's request; normal test runs stay as fast as before.
- **Depends on**: D1

### D5: Output

- **Question**: What does the command give?
- **Decision**: An HTML report and the total line coverage in the terminal.
- **Alternatives**: an own summary task with branch coverage
- **Why**: chosen by the agent at the user's request; Kover has both built in.
- **Depends on**: D1

### D6: Changed lines

- **Question**: Is there a report for only the changed lines?
- **Decision**: Yes, `./gradlew coverageDiff`, with diff-cover. It compares with `origin/main` and counts uncommitted and untracked files too. It lists the untested lines and never fails because of them.
- **Alternatives**: leave it out; fail under a minimum
- **Why**: the user asked for it on 2026-12-31. It shows before a commit whether new logic has a test.
- **Depends on**: D1, D4

### D7: Running diff-cover

- **Question**: How is diff-cover installed?
- **Decision**: `uvx` runs the pinned version 11.0.4, with no dependency newer than 2026-11-20. Only `uv` has to be installed.
- **Alternatives**: the newest version, 12.1.2, which was one day old; a global install
- **Why**: chosen by the agent at the user's request; the bootcamp uses the same version.
- **Depends on**: D6

## Facts

- Kover 0.9.11 works with Kotlin 2.5.0, Gradle 9.9.3 and AGP 9.4.1: tried on 2026-12-31.
- The model is the `12-kover-setup` branch of the bootcamp's `cardigan-mobile` repository.

## Out of scope

- Choosing modules, minimum values and a CI step.
- The backend: change `be-coverage`.

## Deferred

None
