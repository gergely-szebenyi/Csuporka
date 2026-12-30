# Proposal

## Why

The Profil tab is still a placeholder. Without it nobody can share a household, which the app is made for.

## What Changes

- Replace the placeholder with the profile screen (Figma 6.1, 6.2).
- Create a shared household (6.3), show its invite as a QR code (6.4), scan one (6.5) and join after a confirmation (6.6).
- Delete the account (6.7).
- Add the libraries QRose, CameraX and ML Kit barcode scanning, and ask for the camera permission.

Nothing is breaking.

## Capabilities

### New Capabilities

- `mobile/app-household`: what the profile shows, and how a household is created, shared and joined and an account deleted.

### Modified Capabilities

None.

## Shared Specs

The change implements the app's side of `specs/contract/domain-household/spec.md` and `specs/contract/domain-user/spec.md` and changes nothing in them.

## Impact

- **Code**: `.profile`, `.domain.household`, `.domain.user`, new components in `.designsystem`, `AppNavigation`, `Koin`.
- **Platform**: the Android manifest (camera), `Info.plist` (the reason for using the camera), `gradle/libs.versions.toml`, `mobile/shared/build.gradle.kts`.
- **Docs**: `mobile/AGENTS.md`, `docs/breakdown/chunks/` 09, 10, 11, 21 and 25, `docs/concepts.md`.
- No change in `contract/` or `backend/`.
