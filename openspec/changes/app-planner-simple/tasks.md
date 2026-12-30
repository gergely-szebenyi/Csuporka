# Tasks

Run the Gradle commands from `mobile/`.

## 1. Shared parts

- [x] 1.1 Add `pageEdge` and the `startInset` parameters (D8). Verify that the previews and tests of the other screens are unchanged and `:shared:compileAndroidMain` passes.
- [x] 1.2 Add the clock icon from Figma to `CsuporkaIcons`. Verify it in a preview against `23:248`.

## 2. Planner

- [x] 2.1 Rebuild `DayRow` and `WeekBreak`, and remove the end note and the honey color (D7, D9). Verify against Figma `23:248`, `25:402` and `25:648`, and update `PlannerScreenUiTest`.
- [x] 2.2 Rebuild `VarietyBlock` (D1, D2, D3) and remove the unused box mark. Verify with UI tests: marks, hidden while nothing is planned, kept for an empty past week, three columns with the largest text.
- [x] 2.3 Put the clock icon into the title row with its loading and failure (D4, D5, D6). Verify with UI tests: a tap from today and from the past days scrolls to the added week, loading, failure and retry, coming back from a recipe keeps the place, no icon before the first plan.
- [x] 2.4 Update `mobile/AGENTS.md`. Verify that every name it mentions exists.

## 3. Final checks

- [x] 3.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-planner-simple --strict` pass, and that the app launches on Android and iOS and looks as in Figma in light and dark, on a phone, a small phone and a tablet, and with the largest text.

## Workflow follow-up

- Commit and push after the user's approval, then check the mobile workflow and archive.
