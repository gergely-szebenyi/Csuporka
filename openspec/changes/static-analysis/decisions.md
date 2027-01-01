# Decisions: static-analysis

Chunk: none (tooling before wave 4)
The user asked on 2027-01-01 to take over what is needed from the bootcamp's branches `16-static-analysis-setup` (backend and mobile). The details were chosen by the agent and are open to correction.

## Summary

`./gradlew staticAnalysis` in the new build `static-analysis/` checks the Kotlin code of every build with detekt and with architecture tests. It works only on demand: the other builds and CI don't change.

## Decisions

### D1: Tools

- **Question**: Which of the bootcamp's tools do we take?
- **Decision**: detekt 2.0.0-alpha.6 and Konsist 1.0.0-beta.1. Not ktlint.
- **Alternatives**: ktlint 1.8.0 too
- **Why**: ktlint 1.8.0 cannot read Kotlin 2.5's `[a, b]` destructuring, so it always fails on three of our files. It would also reformat more than 100 files.
- **Depends on**: none

### D2: Place

- **Question**: Where does it live?
- **Decision**: In one build of its own that reads the files of the others.
- **Alternatives**: a plugin and a `:tooling` module in each build, as in the bootcamp
- **Why**: one set of rules and one command for three builds, and no change to them. The price is that detekt runs without type resolution and skips the rules that need it.
- **Depends on**: D1

### D3: Rules

- **Question**: What is checked?
- **Decision**: detekt's default rules, without the ones that mostly gave false alarms here (`config/detekt.yml` says why for each). Three architecture rules: no Spring or JPA in the backend's `domain` packages; no Ktor, Koin, AndroidX or Compose in the app's, except string and drawable resources; no Mockito or MockK.
- **Alternatives**: a custom detekt rule against mocking libraries, as in the bootcamp
- **Why**: the same check is a few lines in Konsist, without a rule plugin and its tests.
- **Depends on**: D1

### D4: Existing findings

- **Question**: What happens to what detekt finds today?
- **Decision**: The six findings are in a baseline file. Only new ones fail the command.
- **Alternatives**: fix them; leave the command failing, as in the bootcamp
- **Why**: a command that always fails hides new findings, and no product code changes here.
- **Depends on**: D3

### D5: Only on demand

- **Question**: When does it run?
- **Decision**: When somebody runs it. Not in `build` of the other builds, CI or a git hook.
- **Alternatives**: a CI step
- **Why**: bootcamp pattern; the same as coverage and mutation testing.
- **Depends on**: D2

## Facts

- The architecture rules found no violation in the existing code on 2027-01-01.
- detekt found about 600 issues with its default rules, nearly all of them names and line lengths.

## Out of scope

- Formatting, a CI step, and fixing the findings in the baseline.

## Deferred

- ktlint: settle when a version reads Kotlin 2.5 syntax.
