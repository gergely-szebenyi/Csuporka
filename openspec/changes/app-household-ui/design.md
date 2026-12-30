# Design

## Context

The shopping list has the pattern: repository interface, in-memory repository, ViewModel, Root and Screen. Behavior is in the spec of this change.

## Goals / Non-Goals

**Goals:** `app-household-connect` replaces two classes.

**Non-Goals:** guessing the contract's household types.

## Decisions

- `ProfileRepository` (`getProfile`, `deleteAccount`) and `HouseholdRepository` (`getHousehold`, `createHousehold`, `getInvite`, `getInvitedHousehold`, `join`) are apart, because the backend has the first already.
- One `ProfileViewModel` holds the profile, the confirmation of a join and the deletion. The scanner hands its code back to the profile and closes, so the sheet of 6.6 lies over the profile.
- `QrScanner` is an `expect` composable that only shows the camera picture and reports texts. The permission is a second `expect`, so the screen around them is common and is tested with a fake camera.
- The QR code is always dark on light, also in dark mode, with the pot in the middle and error correction high enough for it.

## Risks / Trade-offs

- [The bundled ML Kit model makes the Android app a few MB bigger] → Accepted: it works at once and offline.
- [QRose was built with an older Kotlin] → The first task compiles it for both platforms before anything is built on it.
