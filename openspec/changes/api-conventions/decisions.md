# Decisions: api-conventions

Chunk: `contract` (its shared API behavior; the Kotlin code of `contract/` follows in a separate change)
Confirmed by the user on 2026-12-18.

## Summary

This change defines how the Csuporka API behaves for every endpoint, before any endpoint exists: base path and versioning, wire formats, request and response semantics, the error model with its error codes, and the auth token rules. It writes specs only, under `specs/contract/`, and adds error codes to four rejections the domain specs already define. The Kotlin contract types, the serialization library and every feature's own behavior belong to later changes.

## Decisions

### D1: Scope

- **Question**: What should this change cover?
- **Decision**: Cross-cutting API conventions, the error model and error codes, and the auth token rules (lifetimes, transport, rotation, reuse, sessions per device, logout, client refresh behavior). For rate limiting, only the response the client gets. Full sign-in flows and feature behavior stay in their chunks.
- **Alternatives**: Conventions and errors only, with token rules left to `be-auth`.
- **Why**: not given. The user chose to include token rules, as the bootcamp's branch `07-api-contract-behavior` did.
- **Depends on**: none

### D2: Spec layout

- **Question**: How are the new specs organized?
- **Decision**: Three specs: `specs/contract/api-conventions`, `specs/contract/api-errors`, `specs/contract/api-auth-tokens`. The change also modifies `specs/contract/domain-plan` and `specs/contract/domain-shopping-list` (D20).
- **Alternatives**: One single `api-conventions` spec.
- **Why**: not given
- **Depends on**: D1

### D3: Base path and versioning

- **Question**: What base path does the API use, and how is it versioned?
- **Decision**: All endpoints live under `/api/v1`. Within v1 only additive changes are allowed. A breaking change needs a new major version path (`/api/v2`).
- **Alternatives**: `/api` without a version.
- **Why**: not given
- **Depends on**: none

### D4: Field names

- **Question**: How are JSON field names written?
- **Decision**: They are the property names of the Kotlin contract types, written in camelCase.
- **Alternatives**: snake_case.
- **Why**: Not asked separately; derived from the Kotlin contract (`openspec/config.yaml`) and confirmed with the summary.
- **Depends on**: none

### D5: Dates and times

- **Question**: How are timestamps, calendar days and times of day sent?
- **Decision**: Timestamps are ISO 8601 strings in UTC with exactly millisecond precision and a `Z` suffix, e.g. `2026-12-18T09:15:30.123Z`. Plan days are ISO dates without a time, e.g. `2026-12-18`, meaning a calendar day in Budapest. Times of day, such as a reminder time, are `HH:mm`, e.g. `10:00`, in Budapest time.
- **Alternatives**: Timestamps as epoch milliseconds, days and times of day as ISO strings.
- **Why**: not given
- **Depends on**: none

### D6: Null and empty values

- **Question**: How are empty or non-existent values represented?
- **Decision**: Every documented field is always present. An empty text is `""` and an empty list is `[]`. `null` is allowed only for fields a spec explicitly documents as nullable, and means that the value does not exist (e.g. a personal household's name).
- **Alternatives**: Empty fields are left out.
- **Why**: not given
- **Depends on**: none

### D7: Unknown fields

- **Question**: What happens with fields the receiver does not know?
- **Decision**: The backend ignores unknown request fields; the app ignores unknown response fields.
- **Alternatives**: The backend rejects unknown request fields.
- **Why**: not given
- **Depends on**: D3

### D8: Unknown keys in fixed lists

- **Question**: What does an older app do when it receives a key it does not know in a fixed list, such as a new category or unit?
- **Decision**: The app tolerates it and does not fail. Adding a key to a fixed list is an additive change within v1. How the app shows an unknown key is decided in the app chunks.
- **Alternatives**: Adding a key is a breaking change that needs `/api/v2`.
- **Why**: not given
- **Depends on**: D3

### D9: UUIDs

- **Question**: How are UUIDs written, and what does a malformed UUID in a path return?
- **Decision**: The backend sends UUIDs in lowercase canonical form and accepts any letter case. A malformed UUID in a path behaves exactly like a non-existent one: 404 `NOT_FOUND`.
- **Alternatives**: A malformed UUID returns 400 `MALFORMED_REQUEST`.
- **Why**: not given
- **Depends on**: D18

### D10: Updates

- **Question**: How does the app change an existing item?
- **Decision**: With PUT, replacing the whole item: the app sends every field. A single-field change, such as checking a shopping list item, may get its own endpoint in its feature chunk.
- **Alternatives**: PATCH with partial updates.
- **Why**: not given
- **Depends on**: none

### D11: Success responses

- **Question**: What does a successful create, update and delete return?
- **Decision**: Create: 201 with the whole new item. Update: 200 with the whole item. Delete: 204 with an empty body.
- **Alternatives**: Always 200 with the item, delete included.
- **Why**: not given
- **Depends on**: D10

### D12: Changing or deleting an item that no longer exists

- **Question**: What does an update or delete of an item that does not exist return?
- **Decision**: 404 `NOT_FOUND`, and nothing changes.
- **Alternatives**: 204 for a repeated delete.
- **Why**: Not asked separately; derived from `specs/contract/domain-household`, requirement "Concurrent changes resolve as last write wins", and confirmed with the summary.
- **Depends on**: D18

### D13: Lists

- **Question**: How does the app fetch lists?
- **Decision**: Lists come whole, not paginated, in an order each list's feature spec defines. Time-based data (the plan) is fetched by date range; the longest allowed range is decided in `be-planner`.
- **Alternatives**: Pagination for every list.
- **Why**: not given
- **Depends on**: D5

### D14: Lost responses

- **Question**: What happens when the app sends a create request and the response is lost?
- **Decision**: The app does not resend a create request on its own. The user sees an error and decides after a refresh; a manual resend can create a duplicate, which the user can delete.
- **Alternatives**: An `Idempotency-Key` header that lets the backend detect repeats.
- **Why**: not given
- **Depends on**: none

### D15: Request body size

- **Question**: How large can a request body be?
- **Decision**: At most 256 KB. A larger body is rejected with 413 `PAYLOAD_TOO_LARGE` without being read.
- **Alternatives**: 1 MB.
- **Why**: not given
- **Depends on**: D18

### D16: Error shape

- **Question**: What does every error response look like?
- **Decision**: RFC 9457 problem details (`application/problem+json`) with a stable `code`, plus a `fieldErrors` list. Each field error has `field` (the property path in the request, e.g. `ingredients[2].unit`), `code`, and for limits `min` and/or `max`.
- **Alternatives**: Field errors with `field` and `code` only.
- **Why**: not given. RFC 9457 with a stable code is already required by `backend/AGENTS.md`.
- **Depends on**: none

### D17: Error text

- **Question**: Who are `title` and `detail` for?
- **Decision**: English text for developers only. The app never shows it; it turns the codes into its own user-facing text.
- **Alternatives**: The backend sends text for the user.
- **Why**: not given
- **Depends on**: D16

### D18: Error code catalog

- **Question**: Which top-level error codes exist, and are they all decided now?
- **Decision**: The general codes are decided now: 400 `VALIDATION_FAILED`, 400 `MALFORMED_REQUEST`, 401 `UNAUTHENTICATED`, 401 `INVALID_PROVIDER_TOKEN`, 401 `INVALID_REFRESH_TOKEN`, 404 `NOT_FOUND`, 404 `ROUTE_NOT_FOUND`, 409 `CONFLICT`, 413 `PAYLOAD_TOO_LARGE`, 415 `UNSUPPORTED_MEDIA_TYPE`, 429 `RATE_LIMITED`, 500 `INTERNAL_ERROR`, plus the codes in D20 and D35. Feature chunks may add codes; adding one is additive. The app handles an unknown code by its HTTP status.
- **Alternatives**: Decide every code now, including those of features not yet planned.
- **Why**: not given
- **Depends on**: D16
- **Changed** 2026-12-18: added the code of D35.

### D19: Field error codes

- **Question**: Which field error codes exist?
- **Decision**: A closed list: `REQUIRED`, `TOO_SHORT`, `TOO_LONG`, `TOO_MANY`, `DUPLICATE`, `INVALID_VALUE`, `OUT_OF_RANGE`.
- **Alternatives**: none offered
- **Why**: not given
- **Depends on**: D16

### D20: Codes for the domain rejections

- **Question**: How does the backend report the three rejections the domain specs define without a code?
- **Decision**: A date that already has a plan entry: 409 `DAY_ALREADY_PLANNED`. A date outside the planning window: 400 `VALIDATION_FAILED` with an `OUT_OF_RANGE` field error for the date. The 101st manual shopping list item: 409 `LIMIT_REACHED`. The codes are added to the scenarios of `domain-plan` and `domain-shopping-list`.
- **Alternatives**: 409 `CONFLICT` for the first and the third.
- **Why**: not given
- **Depends on**: D18, D19

### D21: Error precedence

- **Question**: Which error is returned when a request has several problems?
- **Decision**: In this order: 1. 401 (missing or invalid access token), 2. 404 `ROUTE_NOT_FOUND` (unknown path, or a known path with a method it does not support), 3. 400 `MALFORMED_REQUEST`, 4. 400 `VALIDATION_FAILED`, 5. 404 `NOT_FOUND`, 6. 409.
- **Alternatives**: Unknown paths return 404 whether or not a token is sent.
- **Why**: not given. Without a token nobody can probe which paths exist. The method rule was derived and confirmed with the summary.
- **Depends on**: D18

### D22: Public endpoints

- **Question**: Which endpoints work without an access token?
- **Decision**: Only sign-in and token refresh. Every other endpoint, logout included, needs an access token.
- **Alternatives**: none offered
- **Why**: Not asked separately; derived and confirmed with the summary.
- **Depends on**: D23

### D23: Token transport

- **Question**: How are the tokens sent?
- **Decision**: The access token goes in the `Authorization: Bearer` header. The refresh token goes in the request and response bodies; no cookies, since the only clients are mobile apps.
- **Alternatives**: none offered
- **Why**: Not asked separately; derived from the mobile-only scope and confirmed with the summary.
- **Depends on**: none

### D24: Refresh token lifetime

- **Question**: How are the refresh token's 30 days counted?
- **Decision**: Sliding. Every refresh rotates the refresh token and gives a new 30 days. After 30 days without a refresh the user has to sign in again.
- **Alternatives**: Fixed 30 days from sign-in.
- **Why**: not given
- **Depends on**: none

### D25: Devices and logout

- **Question**: Can a user be signed in on several devices, and what does logout end?
- **Decision**: Yes; each device has its own session. Logout ends only the current device's session. Account deletion ends every session of the user.
- **Alternatives**: Logout ends every session; one device at a time.
- **Why**: not given
- **Depends on**: none

### D26: Refresh token reuse

- **Question**: What happens when an already rotated refresh token is used again?
- **Decision**: The session it belongs to ends: the reused token and the current one both stop working, and that device has to sign in again. The user's other sessions stay.
- **Alternatives**: End every session of the user; only reject the request.
- **Why**: not given
- **Depends on**: D24, D25

### D27: Concurrent refreshes

- **Question**: What happens when two requests of the app need a refresh at the same time?
- **Decision**: The app runs at most one refresh at a time; other requests wait for its result. The backend rule in D26 stays strict.
- **Alternatives**: The backend accepts the previous refresh token for a few seconds after rotation.
- **Why**: not given
- **Depends on**: D26

### D28: The app on 401

- **Question**: What does the app do when a request gets 401 `UNAUTHENTICATED`?
- **Decision**: It refreshes the tokens and repeats the original request once. If the refresh gets `INVALID_REFRESH_TOKEN`, the user is taken to the sign-in screen.
- **Alternatives**: Refresh ahead of expiry and send the user to sign-in on 401.
- **Why**: not given
- **Depends on**: D18, D27

### D29: Access tokens after logout or account deletion

- **Question**: What happens to an access token that has not yet expired after logout or account deletion?
- **Decision**: After logout it stays valid until it expires (at most 15 minutes); the app discards it. A deleted account's access token gets 401 `UNAUTHENTICATED` at once, because the user no longer exists. There is no per-request session check.
- **Alternatives**: Every request checks that the session is still active.
- **Why**: not given
- **Depends on**: D25

### D30: Rate limit response

- **Question**: How much of rate limiting is decided here?
- **Decision**: Only the response: 429 `RATE_LIMITED` with a `Retry-After` header in seconds. The app does not retry on its own and tells the user to wait. Which endpoints are limited, with which keys and numbers, is decided in `be-auth`.
- **Alternatives**: Decide the endpoints, keys and limits here as well.
- **Why**: not given. Keeps `backend/AGENTS.md` §5 as it is.
- **Depends on**: D18

### D31: Testing

- **Question**: Where are these rules tested?
- **Decision**: In the chunks that implement them: serialization round-trip tests in `contract` (dates, null, unknown fields), integration tests in `be-common` (error model, precedence, size limit) and `be-auth` (token rules), and MockEngine tests in `app-api-client` and `app-auth-connect` (error mapping, refresh). This change writes specs only.
- **Alternatives**: A shared contract test suite that the backend and the app both run.
- **Why**: not given
- **Depends on**: D1

### D32: Missing fields, null and wrong types

- **Question**: What does the backend return for a request with a missing field, a `null` where none is allowed, or a value of the wrong JSON type?
- **Decision**: 400 `MALFORMED_REQUEST`. The app always sends every field (D6), so such a request can only come from a bug.
- **Alternatives**: 400 `VALIDATION_FAILED` with a `REQUIRED` field error for a missing field or `null`.
- **Why**: not given. Matches strict Kotlin types and needs less backend work.
- **Depends on**: D6, D18
- Added on 2026-12-18 while writing the specs.

### D33: Empty required values

- **Question**: Which field error code does an empty required value get?
- **Decision**: `REQUIRED` for an empty text (`""`) or an empty list where at least one item is required. `TOO_SHORT` only for a value that is not empty but shorter than its minimum.
- **Alternatives**: `TOO_SHORT` with `min` 1.
- **Why**: not given
- **Depends on**: D19
- Added on 2026-12-18 while writing the specs.

### D34: References in the request body

- **Question**: What happens when a request body refers to another item by UUID, and the UUID is malformed, or well-formed but the item does not exist or belongs to another household?
- **Decision**: A malformed UUID in the body is a wrong type: 400 `MALFORMED_REQUEST`. A referenced item that does not exist or belongs to another household: 404 `NOT_FOUND`, and nothing changes.
- **Alternatives**: 400 `VALIDATION_FAILED` with an `INVALID_VALUE` field error in both cases.
- **Why**: not given. Consistent with D9 and D32.
- **Depends on**: D9, D32
- Added on 2026-12-18 while writing the specs.

### D35: Deleting a past plan entry

- **Question**: What does deleting a plan entry on a date before today return? The request carries no date field.
- **Decision**: 409 `PAST_DAY_READ_ONLY`, and the entry stays. The code is added to the scenarios of `domain-plan`.
- **Alternatives**: 400 `VALIDATION_FAILED` without a field error; 409 `CONFLICT`.
- **Why**: not given. The app can show a precise message.
- **Depends on**: D18, D20
- Added on 2026-12-18 while writing the specs.

### D36: Precedence of 429, 413 and 415

- **Question**: Where do 429, 413 and 415 fit into the error precedence of D21?
- **Decision**: The full order is: 1. 429 `RATE_LIMITED`, 2. 401, 3. 404 `ROUTE_NOT_FOUND`, 4. 413 `PAYLOAD_TOO_LARGE`, 5. 415 `UNSUPPORTED_MEDIA_TYPE`, 6. 400 `MALFORMED_REQUEST`, 7. 400 `VALIDATION_FAILED`, 8. 404 `NOT_FOUND`, 9. 409.
- **Alternatives**: 429 after 401.
- **Why**: not given. Rate limiting comes before everything; size and media type are known before the body is read.
- **Depends on**: D21
- Added on 2026-12-18 while writing the specs.

### D37: Repeated logout

- **Question**: What does a logout return when the session of the access token has already ended?
- **Decision**: 204, and nothing changes. Logout can be repeated safely, e.g. after a lost response.
- **Alternatives**: 401 `UNAUTHENTICATED`.
- **Why**: not given
- **Depends on**: D25, D29
- Added on 2026-12-18 while writing the specs.

### D38: Internal errors

- **Question**: What may a 500 `INTERNAL_ERROR` response contain?
- **Decision**: Only the code and a generic text. Never a stack trace, exception message, SQL, file path or other internal detail; those go to the server log.
- **Alternatives**: The exception message in `detail`.
- **Why**: not given. Safer.
- **Depends on**: D17, D18
- Added on 2026-12-18 while writing the specs.

### D39: Exact body size limit

- **Question**: How many bytes is the 256 KB limit of D15?
- **Decision**: 262,144 bytes (256 × 1024). A body of 262,144 bytes is accepted; one of 262,145 bytes gets 413.
- **Alternatives**: 256,000 bytes.
- **Why**: not given
- **Depends on**: D15
- Added on 2026-12-18 while writing the specs.

### D40: Limits in field errors

- **Question**: Which field errors carry `min` and `max`?
- **Decision**: Only `TOO_SHORT`, `TOO_LONG` and `TOO_MANY`, as whole numbers (characters or items). `OUT_OF_RANGE` for a date outside the planning window carries no limits; the app knows today and the window itself.
- **Alternatives**: `OUT_OF_RANGE` also carries the window's first and last date.
- **Why**: not given. Keeps the type of the limits simple.
- **Depends on**: D16, D20
- Added on 2026-12-18 while writing the specs.

## Facts

- Access tokens last 15 minutes and refresh tokens 30 days; refresh tokens rotate. — source: `docs/breakdown/OVERVIEW.md` (tech stack)
- Access tokens are HMAC-signed JWTs; refresh tokens are opaque, stored hashed, and rotating. — source: `backend/AGENTS.md` §5
- Auth endpoints are rate limited by email only, with bucket4j, no IP-based limits; keys, limits and storage are decided in `be-auth`. — source: `backend/AGENTS.md` §5
- Errors are RFC 9457 `ProblemDetail` with a stable error code; the OpenAPI schema is strict about nullability, enums and formats (`uuid`, `date`, `date-time`). — source: `backend/AGENTS.md` §4
- Request and response types live in `contract/`; paths, field names and types are defined by its Kotlin code, and specs under `specs/contract/` state behavior only. — source: `backend/AGENTS.md` §4, `openspec/config.yaml`
- Base URLs, timeouts, retries, token storage, error mapping and user-facing error messages are decisions for the app chunks. — source: `mobile/AGENTS.md` §5
- Another household's data is treated as not found. — source: `openspec/specs/contract/domain-household/spec.md`, "Other households' data is not found"
- A change to an item that no longer exists fails with a not-found error. — source: `openspec/specs/contract/domain-household/spec.md`, "Concurrent changes resolve as last write wins"
- Field rules are checked on both sides, and the backend rejects a breach with a validation error naming the field. — source: `openspec/specs/contract/domain-household/spec.md`, "Field rules are checked on both sides"
- Rejections without an error code today: a second plan entry for a date and a date outside the planning window (`openspec/specs/contract/domain-plan/spec.md`), the 101st manual item (`openspec/specs/contract/domain-shopping-list/spec.md`).
- "Today" is decided in Europe/Budapest time. — source: `openspec/specs/contract/domain-plan/spec.md`, "Today is decided in Budapest time"
- The only clients are the Android and iOS apps; there is no web client. — source: `docs/breakdown/OVERVIEW.md`
- Sign-in is with Google and Apple only. — source: `docs/breakdown/OVERVIEW.md`
- The largest valid request, a recipe with a 5000-character description and 50 ingredient lines, is about 70 KB. — source: limits in `openspec/specs/contract/domain-recipe/spec.md`

## Out of scope

- Serialization library, Kotlin contract types, endpoint paths and DTOs: the `contract` code change that follows.
- Whether variety chips are computed by the client or the server: `be-planner`, `app-planner-ui`.
- Shopping list regeneration: `be-shopping`.
- Google and Apple token verification, signing key management, rate limit endpoints, keys and numbers, Apple's hidden email: `be-auth`.
- What the access token carries (e.g. the household ID) and the current-user principal: `be-common`.
- Longest date range of a plan request: `be-planner`.
- Timeouts, base URLs, cleartext HTTP in development builds, user-facing error messages: `app-api-client`.
- How the app shows an unknown fixed-list key: the app chunks that show categories and units.
- HTTPS and TLS: `infra-vps`.
- Language of user-facing text: `app-scaffolding`.
- Empty, loading and failed-request states: the feature chunks.

## Deferred

None
