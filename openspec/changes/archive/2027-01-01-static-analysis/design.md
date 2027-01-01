# Design

## Context

See `decisions.md`. The three product builds are separate and share only the version catalog.

## Goals / Non-Goals

**Goals:** one fast command for the whole repository.

**Non-Goals:** formatting, type-aware detekt rules.

## Decisions

- detekt runs as its command line tool over the folders of the builds, so it needs no Kotlin plugin of theirs (D2).
- The architecture rules are ordinary tests that read the files with Konsist. A rule fails when it finds no files, so a moved folder cannot switch it off silently (D3).
- `org.gradle.continue` lets one run show the findings of both tools.

## Risks / Trade-offs

- detekt and Konsist are pre-release versions. Nothing else depends on them (D1).
- A baseline entry names the function, not the line: a second problem of the same kind in that function stays hidden (D4).
