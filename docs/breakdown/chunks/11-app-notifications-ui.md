# App push notifications & preferences UI

| | |
|---|---|
| ID | `app-notifications-ui` |
| Area | Mobile app (Compose Multiplatform) |
| Size | M |
| Wave | 3 |
| Depends on | `app-design-system` |
| Unlocks | `app-notifications-connect` |

## Goal
FCM integration on Android and iOS (APNs), notification permission flow, device token registration, notification preferences screen with reminder time (default 10:00).

## In scope
- FCM on Android; FCM + APNs on iOS
- Notification permission flow
- Obtain and refresh the device token
- Repository interface for device token registration and preferences
- Notification preferences screen: enable, reminder time (default 10:00)
- Tap on notification opens the planner
- Design component only this feature uses, from the Figma file's Design System page (`app-design-system` D2, D4): Time Wheel

## Out of scope
- Sending and scheduling (`be-notifications`)
- Sending the device token and preferences to the backend (`app-notifications-connect`)

## Builds on
- Components from `app-design-system`; core domain models from `app-scaffolding`

## Provides
- Push-ready app and preferences UI
- Repository interface `app-notifications-connect` implements

## Done when
- Test push from the Firebase console received on both platforms
- Preferences screen works with test doubles

## Decisions from the breakdown
- Server push via FCM rather than local notifications (no offline data to check)
- UI chunks build screens, ViewModels and the feature's repository interface on the app's domain models, tested with test doubles. There is no fake API layer (decided 2026-12-17)

## Open questions for the deep-dive session
- Firebase project setup ownership (shared with `be-notifications`)
- APNs key and Apple developer account
- Where the settings screen lives (inside Profile?)

## Notes from `app-household-ui`
- Add the row "Értesítések" with the reminder time (Figma 6.1, icon `bell`) to `ProfileScreen`, under "Receptek"
