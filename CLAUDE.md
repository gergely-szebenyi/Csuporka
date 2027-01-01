# Csuporka

## Repository layout

Three sibling Gradle builds, joined as a composite build (not one multi-module build):

- `contract/` – shared contract (Kotlin Multiplatform, JVM + iOS targets) – not created yet
- `backend/` – Spring Boot backend (Kotlin), developed in IntelliJ IDEA
- `mobile/` – the app (Compose Multiplatform), developed in Android Studio

`mutation-testing/` holds the Gradle plugin behind `mutationReport` in `contract/` and `mobile/`. It is
part of a build only when that task is asked for.

`static-analysis/` is a build of its own that checks the Kotlin code of all the others. Run
`./gradlew staticAnalysis` in it before suggesting a commit with Kotlin changes; it takes seconds. CI
and the other builds don't run it.

- `./gradlew detekt` looks for likely bugs and overly complex code. Its settings are in
  `config/detekt.yml`. Findings accepted earlier are in `config/detekt-baseline.xml`: fix a new one, and
  ask before adding it there (`./gradlew detekt -Pdetekt.updateBaseline`) or turning a rule off.
- `./gradlew test` runs the architecture rules in `ArchitectureTest`: no Spring or JPA in the backend's
  `domain` packages, no Ktor, Koin or Compose UI in the app's, and no mocking library in any test. A new
  rule of an `AGENTS.md` file that shows in the imports goes there.

Planning lives in `docs/breakdown/` (start with `OVERVIEW.md`); design material in `docs/design/`.

Module-specific instructions and skills go in each build's own `CLAUDE.md` and `.claude/skills/`.

## Test-first changes

New OpenSpec changes use the `decisions-first-tdd` schema: one agent plans the tests from the specs, one
writes them before the code exists, and one implements without being allowed to change them. Apply such
a change with the `openspec-apply-tdd` skill, from the main session. A change with nothing a test could
observe (build, CI, docs, tooling) switches to `decisions-first`. Commands and conventions for the
agents are in `.claude/tdd/project.md`.

## Git

- Solo project: commit directly on `main`, no feature branches.
- Ask before pushing to origin unless told to push.
