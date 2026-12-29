# App HTTP client foundation

| | |
|---|---|
| ID | `app-api-client` |
| Area | Mobile app (Compose Multiplatform) |
| Size | S |
| Wave | 2 |
| Depends on | `contract`, `app-scaffolding` |
| Unlocks | `app-auth-connect` |

## Goal
Ktor HTTP client on the shared contract types: serialization, mapping the contract error model onto the app's result/error types, and the base URL per environment.

## In scope
- Ktor client configuration and serialization of the contract types
- Mapping the contract error model onto the app's result/error types
- Base URL per environment: local backend (emulator, simulator, device), staging, production
- Timeouts

## Out of scope
- Auth headers, token storage and refresh (`app-auth-connect`)
- Feature data sources (the `app-*-connect` chunks)

## Builds on
- `contract`: request/response types and the error model
- `app-scaffolding`: result/error types, DI, config mechanism

## Provides
- The HTTP pipeline every connect chunk uses

## Done when
- Builds for Android and iOS
- MockEngine tests map success and error responses correctly

## Decisions from the breakdown
- Networking uses Ktor; request and response types come from `contract` and are not redefined in the app (`mobile/CLAUDE.md`)
- Tested with MockEngine only; it needs no running backend (decided 2026-12-17)

## Open questions for the deep-dive session
- ~~Timeouts~~ Answered: 10 s to connect, 30 s for the whole request (`app-api-client` D4) (retries answered: no automatic resend of creates, sign-in or refresh at any layer, and one repeat after a refresh; `openspec/specs/contract/api-conventions`, "Creates are not resent automatically", and `openspec/specs/contract/api-auth-tokens`, "The app refreshes once after a 401")

## Notes from `api-conventions`
- Overrides of the `kmp-data-layer` skill: the OkHttp engine is created with `retryOnConnectionFailure(false)` and no `HttpRequestRetry` plugin is installed (`openspec/specs/contract/api-conventions`, "Creates are not resent automatically"); the Ktor `Logging` plugin never uses `LogLevel.ALL` or `BODY` on auth requests and sanitizes the `Authorization` header (`openspec/specs/contract/api-auth-tokens`, "Logs hold no tokens or personal data")
- ~~Cleartext HTTP to the local backend on Android/iOS dev builds~~ Answered: local hosts only (`app-api-client` D11)
- ~~How the environment is selected per build~~ Answered: the Gradle property `csuporka.environment` (`local`, `staging`, `production`, default `local`) becomes the `Environment` constant, which Koin provides; Xcode builds pass `CSUPORKA_ENVIRONMENT` (`app-scaffolding-shell` D6, D7). This chunk maps it to the base URLs
- ~~User-facing error messages~~ Out of scope: the first UI chunk that shows an error adds them (`app-scaffolding-domain`)

## Notes from the bootcamp review (2026-12-28)
Reference only, not decisions.
- Example of mapping connection errors and timeouts per platform (OkHttp and Darwin exceptions): `core/data/.../networking` in https://github.com/philipplackner/cardigan-mobile/tree/11-auth-boardlist-boardview-ui. It maps responses by HTTP status only; ours maps the contract error codes
