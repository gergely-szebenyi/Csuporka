# Tasks

## 1. Libraries

- [x] 1.1 Add Firebase Messaging on both platforms, used only when the Firebase files are there, and describe the setup in `mobile/README.md`. Verify that both platforms build without the files.

## 2. Data and logic

- [x] 2.1 Add the settings model, `NotificationRepository`, its in-memory version and the flag of the explanation. Verify with unit tests.
- [x] 2.2 Add the ViewModels of the explanation and the settings. Verify with unit tests: each answer, a failed load, a switch that is taken back, saving a time.

## 3. Screens

- [x] 3.1 Add the Time Wheel. Verify with UI tests: dragging, going round, the screen reader's actions; and against Figma 7.3.
- [x] 3.2 Add the settings, the row on the profile and `NotificationAccess`. Verify with UI tests: on, off, blocked, coming back from the phone's settings; and against Figma 7.2 and 7.4.
- [x] 3.3 Add the explanation after the first sign-in. Verify with UI tests: first and second sign-in, both answers, nothing to ask; and against Figma 7.1.

## 4. Push

- [x] 4.1 Add `PushMessages` and the platforms' receivers. Verify with UI tests that a tap opens Tervező from another tab, and after the sign-in when there was no session.
- [x] 4.2 Update `mobile/AGENTS.md`, the chunk files and `docs/concepts.md`. Verify that every name they mention exists.

## 5. Final checks

- [x] 5.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-notifications-ui --strict` pass, and that the app launches on Android and iOS and looks as in Figma in light, dark and with the largest text.
- [ ] 5.2 After the user's Firebase setup, send a test message from the console. Verify that it arrives on an Android device and that a tap opens the planner (iOS comes later, D12).
