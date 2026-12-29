# Proposal

## Why

The Profile screen shows who is signed in, but the backend stores no name or email and has no endpoint for them. Now is the cheapest time to change the sign-in request, because the app does not use it yet.

## What Changes

- New endpoint `GET /api/profile` with the user's name, email and provider (D1, D8).
- Sign-in stores the name and email, and updates them at later sign-ins (D2, D3, D5).
- **BREAKING**: the sign-in request gets a required, nullable `name`, for the name that only Apple's app-side sign-in gives (D4).
- The rule that the backend stores no name or email is replaced by one that names exactly what it stores (D2).

## Capabilities

### New Capabilities

None.

### Modified Capabilities
- `contract/domain-user`: a user has an optional name and email; where they come from and who sees them.
- `contract/contract-validation`: the sign-in validator leaves the name unchecked.
- `backend/backend-identity`: which personal data is stored, how names are cleaned, and that sign-in never changes the household.

### Contract requirements

Adds, in `specs/contract/domain-user`: "A user may have a name and an email address", "Sign-in updates the name and email address", "The app passes on the name Apple gives", "The profile shows the signed-in user".

Changes, in `specs/contract/contract-validation`: "Sign-in and refresh requests are checked only for empty values".

Depends on:
- `specs/contract/domain-user`: "Users are identified by sign-in provider", "Account deletion is permanent"
- `specs/contract/api-conventions`: "Documented fields are always present"
- `specs/contract/api-auth-tokens`: "Logs hold no tokens or personal data", "Only sign-in and refresh are public"

## Impact

- `contract/`: one changed type, a new `.profile` area.
- `backend/`: `:identity` gets a migration, an endpoint and changes in sign-in. No new library or setting.
- `mobile/`: no code change; its CI runs because the contract changes.
