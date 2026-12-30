# App profile, household & account UI

| | |
|---|---|
| ID | `app-household-ui` |
| Area | Mobile app (Compose Multiplatform) |
| Size | L |
| Wave | 3 |
| Depends on | `app-design-system` |
| Unlocks | `app-household-connect` |

## Goal
Profile screen with personal and household info, create household, generate invite QR, scan QR (camera on Android + iOS) to join with merge confirmation, entry to the recipe collection, account deletion.

## In scope
- Profile screen: personal info, household info
- Create household
- Generate invite QR code
- Scan QR (camera permission, scanner on Android and iOS) and join with merge confirmation
- Entry to the recipe collection: the row "Receptek" (Figma 6.1), without the number of recipes (`app-profile-simple` D1)
- Account deletion flow
- Design components only this feature uses, from the Figma file's Design System page (`app-design-system` D2, D4): Avatar, Member, Profile Card, Dashed Box, QR Note

## Out of scope
- Leaving a household (excluded)
- Recipe collection screen (`app-recipes-ui`)
- Notification settings (`app-notifications-ui`)
- Real data source (`app-household-connect`)

## Builds on
- Components from `app-design-system`; core domain models from `app-scaffolding`

## Provides
- Profile tab and household flows
- Household and account repository interfaces `app-household-connect` implements

## Done when
- Create, invite by QR, join and delete account work with test doubles on both platforms

## Decisions from the breakdown
- No automatic household on registration (user-visible); leaving not possible
- Account deletion required for App Store
- Joining is only offered to a solo user (Profile 6.1). A member of a shared household sees no "join another household" entry (decided 2026-12-06 in design review)
- UI chunks build screens, ViewModels and the feature's repository interface on the app's domain models, tested with test doubles. There is no fake API layer (decided 2026-12-17)

## Open questions for the deep-dive session
Settled in `app-household-ui`:
- Libraries: QRose draws the code; CameraX with ML Kit, and AVFoundation, read it (D5)
- An invite does not expire, and several people may use it (D6)
- On a day that both planned, the joined household's recipe stays, and the user is told so before joining (D8)

## Notes from `be-profile`
- `GET /api/profile` gives the name, email and provider. The name and the email can both be `null`; then the card says "Névtelen felhasználó" and leaves the address out (D3)
