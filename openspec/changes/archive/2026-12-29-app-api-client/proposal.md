# Proposal

## Why

Every `app-*-connect` chunk needs the same way to call the backend and the same meaning for each failure. This is the last chunk of wave 2, and `app-auth-connect` waits for it.

## What Changes

- Add Ktor 3.6.3 to the shared catalog and `:shared`, with OkHttp on Android and Darwin on iOS (D2).
- Add `ApiClient` in the new package `.network`, with `get`, `post`, `put` and `delete` returning `Result<T, DataError>`. It uses the contract's JSON configuration (D10).
- Map every error response and every network failure onto `DataError` (D8, D9).
- Set the timeouts: 10 s to connect, 30 s between packets, 30 s for the whole request (D4).
- Send nothing twice and follow no redirect (D5). Log nothing (D3).
- Give each environment a base URL. Staging and production get `.invalid` placeholders until `infra-vps` (D6).
- Add the Gradle property `csuporka.localHost` and the Xcode setting `CSUPORKA_LOCAL_HOST` for physical devices (D7).
- Add the Android `INTERNET` permission, and allow plain HTTP to local hosts only (D11).
- Reword one contract requirement: an engine whose own retries cannot be turned off, as on iOS, must never resend a create, sign-in or refresh (D5).

Nothing is breaking, and no screen changes.

## Capabilities

### New Capabilities

- `mobile/app-networking`: which backend a build talks to, how long the app waits, and which kind of failure it reports.

### Modified Capabilities

- `contract/api-conventions`: "Creates are not resent automatically" allows for an HTTP engine whose retries cannot be turned off.

## Shared Specs

This change modifies `specs/contract/api-conventions`, "Creates are not resent automatically", and implements the app's part of it. It also implements the app's part of:

- `specs/contract/api-errors`: "Errors that are not problems are handled by status".
- `specs/contract/api-conventions`: "Unknown fields are ignored".
- `specs/contract/contract-serialization`: "The app uses the contract's JSON configuration".
- `specs/contract/api-auth-tokens`: "Logs hold no tokens or personal data", for the HTTP client; and the redirect part of "Access tokens travel in the Authorization header".

It depends on:

- `specs/contract/api-errors`: "Errors are problem details with a stable code", "Field errors name the field", "Request error codes", "Authentication error codes", "Not-found error codes", "Conflict error codes", "Internal errors reveal no details".
- `specs/contract/api-conventions`: "Endpoints share a base path", "Success responses".
- `specs/contract/contract-serialization`: "Missing fields and unexpected nulls fail to read", "Fixed-list keys are read exactly".

## Impact

- **Code**: the new package `com.prekogdevs.csuporka.mobile.network` in `:shared`; `.config` gains the local host; `appModules` gains `networkModule`. No change in `contract/` or `backend/` code.
- **Build**: `gradle/libs.versions.toml`, `mobile/shared/build.gradle.kts`.
- **Shells**: the Android manifest and a debug network security config; `Info.plist`, `Config.xcconfig` and the Gradle build phase of the Xcode project.
- **Docs**: `mobile/AGENTS.md`, `mobile/README.md`, `docs/breakdown/OVERVIEW.md`, the chunks `05-app-api-client.md` and `26-infra-vps.md`.
