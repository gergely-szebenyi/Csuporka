# Tasks

Run the Gradle commands from `mobile/`.

## 1. Past days as data

- [ ] 1.1 Add the past days to the day, variety and week break functions and to `InMemoryPlanRepository`. Verify with unit tests for the spec's dates.
- [ ] 1.2 Load past days in `PlannerViewModel`. Verify with unit tests: first and second tap, failure and retry, reload with past days, failed reload, reload during a load.

## 2. Screen

- [ ] 2.1 Add the past look of `DayRow`, `EarlierHint` and the names of the week breaks, with previews. Verify them against Figma `25:402` and `10:176`.
- [ ] 2.2 Add `PlannerHeader` that follows the list, fixed or scrolling. Verify with `PlannerScreenUiTest`: title and variety while scrolling there and back, large text, loading and failure.

## 3. Docs

- [ ] 3.1 Update `mobile/AGENTS.md`, `docs/breakdown/chunks/15-be-planner.md` and `docs/concepts.md`. Verify that every name they mention exists.

## 4. Final checks

- [ ] 4.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-planner-history --strict` pass, and that the app launches on Android and iOS and looks as in Figma in light, dark and with the largest text.

## Workflow follow-up

- Archive `app-planner-week` before this change.
- Commit and push after the user's approval, then check the mobile workflow.
