# Tasks

Run Gradle from `backend/`.

## 1. Report

- [x] 1.1 Add Kover to the shared catalog and wire `coverageReport` as in `design.md` (D1, D2, D3, D5). Verify that the command passes, prints the line coverage and writes the HTML report.
- [x] 1.2 Verify that a normal build has no Kover task (`./gradlew build --dry-run`) and that `./gradlew cR` fails (D4).

- [x] 1.3 Add `coverageDiff` (D6, D7). Verify with a temporary untested function that it lists exactly its lines, then delete the function.

## 2. Finish

- [x] 2.1 Describe the commands in `backend/AGENTS.md`.
- [x] 2.2 Verify that `./gradlew build` passes.
