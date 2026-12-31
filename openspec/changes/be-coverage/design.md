# Design

## Context

See `decisions.md`. The backend configures its modules through convention plugins in `build-logic/`.

## Goals / Non-Goals

**Goals:** two commands for readable results, with as little build code as possible.

**Non-Goals:** enforcing a minimum.

## Decisions

- A convention plugin, `csuporka.backend.coverage`, applied to the root project. When the task is asked for, it applies Kover to the root and to every module, and the root merges the results (D2, D4).
- `coverageReport` only depends on Kover's `koverHtmlReport` and `koverLog` (D5).
- `coverageDiff` runs diff-cover on Kover's XML report from the repository root, because git names the changed files from there (D6, D7).
- The check reads the requested task names, so an abbreviated name does not find the tasks. Gradle then fails instead of writing an empty report (D4).

## Risks / Trade-offs

- The command runs all tests, so it needs the container runtime and takes about a minute.
