# Tasks

Run the Gradle commands from `mobile/`.

## 1. Plan data

- [x] 1.1 Add `Plan`, `PlanRepository` and `InMemoryPlanRepository` with its Koin binding. Verify with unit tests: the window without dates, a range with dates, and a deleted recipe that leaves the plan.
- [x] 1.2 Add the functions for the seven days, the week break, the variety and the date texts. Verify with unit tests for the spec's scenarios, including Monday as today and a week across New Year.

## 2. Components

- [x] 2.1 Add `TodayRow`, `DayRow` and `WeekBreak` with previews in light and dark. Verify them against Figma `10:170`, `10:140` and `10:171`.
- [x] 2.2 Add `VarietyChip` and `VarietyBlock` in both sizes with previews. Verify them against Figma `8:137` and `54:648`.

## 3. Screen

- [x] 3.1 Add `PlannerViewModel`. Verify with unit tests: loading, success, failure, retry, refresh, failed refresh.
- [x] 3.2 Move the failed state of the recipes into a shared component. Verify that the recipe screens' tests still pass unchanged.
- [x] 3.3 Add `PlannerScreen` in place of the placeholder. Verify with `PlannerScreenUiTest` on both platforms and against Figma `23:248`, `25:648`, `25:845`, `25:1053` and `25:1125`.
- [x] 3.4 Open a planned day's recipe inside the tab. Verify with a navigation test: open, back, and return after deleting; the same from the Profil tab.

## 4. Docs

- [x] 4.1 Update `mobile/AGENTS.md`, `12-app-planner-ui.md` (two changes), `16-app-assign-ui.md` (D8) and `docs/concepts.md`. Verify that every name they mention exists.

## 5. Final checks

- [x] 5.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-planner-week --strict` pass, and that the app launches on Android and iOS and looks as in Figma in light, dark and with the largest text.

## Workflow follow-up

- Commit and push after the user's approval, then check the mobile workflow.
- Plan `app-planner-history` next.
