# Proposal

## Why

The app should remind the household of empty days, and `app-notifications-connect` needs a device that can receive messages and a place to set them.

## What Changes

- Explain the reminder and ask for the permission after the first sign-in (Figma 7.1).
- Add the row "Értesítések" to the profile and the settings behind it (7.2-7.4).
- Receive push messages on Android and iOS; a tap opens the planner (7.5).
- Add Firebase Cloud Messaging. The app also builds without its files.

Nothing is breaking.

## Capabilities

### New Capabilities

- `mobile/app-notifications`: when the app asks for the permission, what can be set about the reminder, and what a tap on it does.

### Modified Capabilities

None.

## Shared Specs

None: `specs/contract/` says nothing about reminders yet. `be-notifications` adds it.

## Impact

- **Code**: a new package `.notifications`, `.profile` (the row), `App`, `AppNavigation`, `Koin`, the Time Wheel component.
- **Platform**: the Android manifest (permission, service), `mobile/androidApp`, `mobile/iosApp` (Swift package, entitlement, app delegate), `gradle/libs.versions.toml`.
- **Docs**: `mobile/AGENTS.md`, `mobile/README.md`, `docs/breakdown/chunks/` 11 and the connect chunk, `docs/concepts.md`.
- No change in `contract/` or `backend/`.
