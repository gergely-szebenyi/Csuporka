# Tasks

## 1. Libraries

- [x] 1.1 Add QRose, CameraX and ML Kit, the camera permission and its reason on iOS. Verify that both platforms compile.

## 2. Data and logic

- [x] 2.1 Add the profile and household models, the two repositories and their in-memory versions. Verify with unit tests.
- [x] 2.2 Add the ViewModels of the profile, the new household, the invite and the scanner. Verify with unit tests: loading, a failed load, each task and its failure, codes that are no invites.

## 3. Screens

- [x] 3.1 Add the components Avatar, Member, Profile Card, Dashed Box and QR Note, and the profile, household and invite screens. Verify with UI tests on both platforms and against Figma.
- [x] 3.2 Add the scanner and the confirmation of a join. Verify with UI tests, and by reading a real code on a phone.

## 4. Docs

- [x] 4.1 Update `mobile/AGENTS.md`, the chunk files and `docs/concepts.md`.

## 5. Final checks

- [x] 5.1 Verify that `./gradlew build`, `:shared:connectedAndroidDeviceTest` and `openspec validate app-household-ui --strict` pass, and that the app launches on Android and iOS and looks as in Figma in light, dark and with the largest text.
