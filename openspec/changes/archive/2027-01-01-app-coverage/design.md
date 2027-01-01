# Design

## Context

See `decisions.md`. All shared code and its tests are in `:shared`.

## Goals / Non-Goals

**Goals:** two commands for readable results, with as little build code as possible.

**Non-Goals:** enforcing a minimum.

## Decisions

- A block in `shared/build.gradle.kts`, because `mobile/` has one module and no build logic of its own (D2, D4).
- `coverageReport` only depends on Kover's `koverHtmlReport` and `koverLog` (D5).
- `coverageDiff` runs diff-cover on Kover's XML report from the repository root, because git names the changed files from there (D6, D7).
- The check reads the requested task names, so an abbreviated name does not find the tasks. Gradle then fails instead of writing an empty report (D4).

## Risks / Trade-offs

- The exclusions go by name: logic in a file named like a screen is not measured (D3).
