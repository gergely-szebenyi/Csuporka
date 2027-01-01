# Design

## Context

See `decisions.md`. `contract/` and `mobile/` are separate builds without build logic of their own.

## Goals / Non-Goals

**Goals:** one command with the same name and options in both builds.

**Non-Goals:** enforcing a score, removing every compiler-made mutant.

## Decisions

- One included build, `mutation-testing/`, so both builds share the plugin. `plugin` holds the task, `pitest-filters` the Compose filter that runs inside PIT (D2, D4).
- The plugin copies the classpath, tests and JVM arguments of the existing test task, so PIT runs the same tests (D3).
- The settings files include the build, and the build files apply the plugin, only when the requested task names contain `mutationReport` (D6).
- The task is never up to date: each run tests every mutant.

## Risks / Trade-offs

- Mutants that turn `MutableStateFlow.update` into an endless loop time out and count as killed, so the app's score is slightly too high (D4).
- The list of left-out classes repeats the one in `mobile/shared/build.gradle.kts` and has to change with it (D4).
