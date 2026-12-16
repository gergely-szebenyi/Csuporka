# Csuporka

## Repository layout

Three sibling Gradle builds, joined as a composite build (not one multi-module build):

- `contract/` – shared contract (Kotlin Multiplatform, JVM + iOS targets) – not created yet
- `backend/` – Spring Boot backend (Kotlin), developed in IntelliJ IDEA
- `mobile/` – the app (Compose Multiplatform), developed in Android Studio

Planning lives in `docs/breakdown/` (start with `OVERVIEW.md`); design material in `docs/design/`.

Module-specific instructions and skills go in each build's own `CLAUDE.md` and `.claude/skills/`.

## Git

- Solo project: commit directly on `main`, no feature branches.
- Ask before pushing to origin unless told to push.
