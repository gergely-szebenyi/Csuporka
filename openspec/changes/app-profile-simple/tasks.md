# Tasks

Run the Gradle commands from `mobile/`.

## 1. Spacing

- [x] 1.1 Move the shared components to `pageEdge` (D4) and remove `startInset` and the unused layout values. Verify that the build passes, that no caller passes a spacing except the recipe picker, and with a UI test that a row's icon and its end stand 24 from the edges.
- [x] 1.2 Move the profile, the household and the notification screens to it (D2). Verify against Figma `31:248`, `31:394`, `31:571`, `31:646`, `33:248`, `33:298`, `33:515`.

## 2. Profile

- [x] 2.1 Remove the number of recipes from the row (D1, D3). Verify with UI tests: the row has no number and opens the recipes, and the sheet for joining still says it.
- [x] 2.2 Update `mobile/AGENTS.md` and the screens described in `docs/breakdown/`, and remove code that only the old screens needed. Verify that every name they mention exists, and that no document outside the archive describes an old screen.

## 3. Final checks

- [x] 3.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-profile-simple --strict` pass, and that the app launches on Android and iOS and the screens look as in Figma in light and dark, on a phone, a small phone and a tablet, and with the largest text.

## Workflow follow-up

- Commit and push after the user's approval, then check the mobile workflow and archive.
