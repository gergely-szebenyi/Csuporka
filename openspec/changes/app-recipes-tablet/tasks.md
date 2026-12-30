# Tasks

Run the Gradle commands from `mobile/`.

## 1. Panes

- [ ] 1.1 Add `hasRoomForPanes` and `AppPanes` with previews. Verify with unit tests for the widths and text scales of D2, and against Figma `60:5094`.
- [ ] 1.2 Open recipes and the notification settings in the second pane, and move them between pane and route when the window is resized. Verify with UI tests: open, replace, close, delete, resize both ways, and the phone's tests unchanged.

## 2. Shopping list

- [ ] 2.1 Put the shopping list beside the planner. Verify with UI tests: planned week, open recipe, empty plan, a mark that reaches the tab.
- [ ] 2.2 Show the wide list in two columns. Verify with unit tests for sharing the groups, a UI test for both widths, and against Figma `59:2017`.

## 3. Docs

- [ ] 3.1 Update `mobile/AGENTS.md` and `docs/concepts.md`. Verify that every name they mention exists.

## 4. Final checks

- [ ] 4.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-recipes-tablet --strict` pass, and that the app looks as in Figma on an Android tablet in light, dark and with the largest text, and launches on an iPad simulator.

## Workflow follow-up

- Archive the other changes of wave 3 first.
- Commit and push after the user's approval, then check the mobile workflow.
