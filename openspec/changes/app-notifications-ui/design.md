# Design

## Context

The features have the pattern: repository interface, in-memory repository, ViewModel, Root and Screen. `SessionGate` separates the signed-in part. Behavior is in the spec of this change.

## Goals / Non-Goals

**Goals:** `app-notifications-connect` replaces one class, the repository.

**Non-Goals:** the content of a message; local notifications.

## Decisions

- `NotificationRepository` has `getSettings`, `saveSettings` and `registerDevice(installationId)`. The in-memory version keeps the settings and drops the ID.
- `NotificationAccess` is an `expect` composable state like `CameraAccess`: `UNKNOWN`, `CAN_ASK`, `ALLOWED` or `BLOCKED`, `ask()` and `openSettings()`. It reads the state again when the app comes back to the front.
- The explanation (7.1) stands inside the signed-in part, in front of `AppNavigation`, so it covers the tabs without a route and back cannot return to it. One flag on the device says that it was answered.
- The Time Wheel is a component of this feature: two snapping lists that go round, with the semantics of an adjustable value.
- `PushMessages` is common: it takes the device's installation ID and the taps from the platforms. `AppNavigation` collects the taps and goes to Tervező. A tap that starts the app waits there until the user is signed in.
- Android: a `FirebaseMessagingService` in `androidApp`. Firebase is initialized only when the build has `google-services.json`: the Gradle plugin is applied only then (D8).
- iOS: an app delegate behind `iOSApp`, which starts Firebase only when `GoogleService-Info.plist` is in the bundle (D8).
- The device is registered after a sign-in and when Firebase changes its installation ID.

## Risks / Trade-offs

- [Messages cannot be tried before the user's setup] → Everything else is built and tested first; the test message is the last task.
- [The iOS simulator and an emulator without Google Play may get no ID] → The app treats a missing ID as normal.
- [Firebase makes the first iOS build in CI slower] → Only the messaging product is linked.
