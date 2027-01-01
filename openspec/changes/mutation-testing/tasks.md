# Tasks

## 1. Plugin

- [x] 1.1 Add PIT to the shared catalog and the `mutation-testing/` build as in `design.md` (D2, D4, D5). Verify that its tests pass.

## 2. Wiring

- [x] 2.1 Wire it into `contract/` and `mobile/` (D1, D3). Verify that `./gradlew mutationReport` passes in both and prints the scores.
- [x] 2.2 Verify that `mutation.threads=0` and `mutation.minScore=120` fail before any test, and that a score below the minimum fails after the report (D5).
- [x] 2.3 Verify that `./gradlew build --dry-run` has no mutation task and `./gradlew mR` fails (D6).

## 3. Finish

- [x] 3.1 Describe the command in both `AGENTS.md` files.
- [x] 3.2 Verify that `./gradlew build` passes in `contract/`, `mobile/` and `backend/`.
