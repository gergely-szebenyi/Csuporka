# App notifications connect

| | |
|---|---|
| ID | `app-notifications-connect` |
| Area | Mobile app (Compose Multiplatform) |
| Size | S |
| Wave | 6 |
| Depends on | `app-auth-connect`, `app-notifications-ui`, `be-notifications` |
| Unlocks | `infra-vps` |

## Goal
Device token registration and notification preferences wired to the backend.

## In scope
- Register and refresh the device token with the backend
- Notification preferences read and saved through the backend

## Out of scope
- Push handling on the device (`app-notifications-ui`)

## Builds on
- `app-auth-connect`: authenticated HTTP pipeline
- `app-notifications-ui`: FCM integration, preferences screen and repository interface
- `be-notifications`: token and preference endpoints

## Provides
- Devices the backend can send reminders to

## Done when
- Token registration and preferences work against a local backend
- A reminder sent by the local backend reaches a device on Android (iOS once the user has the Apple Developer membership, `app-notifications-ui` D12)

## Decisions from the breakdown
- Connect chunks add the real data source and map contract types onto the app's domain models. They are verified against a local backend; staging is verified in `app-staging-check` (decided 2026-12-17)
- No offline caching: every screen fetches from the backend and reloads on deliberate refresh

## Open questions for the deep-dive session
- When the token is registered (after sign-in, on token refresh) and removed (logout)

## Notes from `app-notifications-ui`
- Replace `InMemoryNotificationRepository`. `ReminderViewModel` calls `registerDevice` after each sign-in and when the installation ID changes; a failed call is not repeated until the next start
- Decide how a device is removed at sign-out: nothing does it yet
