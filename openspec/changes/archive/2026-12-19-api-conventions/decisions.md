# Decisions: api-conventions

Chunk: `contract` (its shared API behavior; the Kotlin code of `contract/` follows in a separate change)
Confirmed by the user on 2026-12-18.

## Summary

This change defines how the Csuporka API behaves for every endpoint, before any endpoint exists: base path, wire formats, request and response semantics, the error model with its error codes, and the auth token rules. It writes specs only, under `specs/contract/`, and adds error codes to four rejections the domain specs already define. The Kotlin contract types, the serialization library and every feature's own behavior belong to later changes.

## Decisions

### D1: Scope

- **Question**: What should this change cover?
- **Decision**: Cross-cutting API conventions, the error model and error codes, and the auth token rules (lifetimes, transport, rotation, reuse, sessions per device, logout, client refresh behavior). Full sign-in flows and feature behavior stay in their chunks.
- **Alternatives**: Conventions and errors only, with token rules left to `be-auth`.
- **Why**: not given. The user chose to include token rules, as the bootcamp's branch `07-api-contract-behavior` did.
- **Depends on**: none
- **Changed** 2026-12-18, during the artifact review: the rate limit response is no longer in scope, because v1 has no rate limiting (D30).

### D2: Spec layout

- **Question**: How are the new specs organized?
- **Decision**: Three specs: `specs/contract/api-conventions`, `specs/contract/api-errors`, `specs/contract/api-auth-tokens`. The change also modifies `specs/contract/domain-plan` and `specs/contract/domain-shopping-list` (D20).
- **Alternatives**: One single `api-conventions` spec.
- **Why**: not given
- **Depends on**: D1
- **Changed** 2026-12-18, during the second artifact review: the change also modifies `specs/contract/domain-recipe` and `specs/contract/domain-household` (D41, D33) (finding D7).

### D3: Base path and versioning

- **Question**: What base path does the API use, and how is it versioned?
- **Decision**: All endpoints live under `/api/v1`. Within v1 only additive changes are allowed. A breaking change needs a new major version path (`/api/v2`).
- **Alternatives**: `/api` without a version.
- **Why**: not given
- **Depends on**: none
- **Changed** 2026-12-18, during the artifact review: the API has no version until the MVP. Every endpoint lives under `/api`, a change may alter or remove an endpoint or field, and the backend and the app change together. The user installs every build; versioning comes back after the MVP, before a store release. The requirement "A version changes only by addition" and its schema snapshot test were removed. Wherever this file says `/api/v1`, read `/api`.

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
- **Changed** 2026-12-18, during the artifact review: the backend's clock decides which day is today, and the app reloads the plan after an `OUT_OF_RANGE` or `PAST_DAY_READ_ONLY` rejection (A14). A feature that acts at a time of day defines what happens when that time is skipped or repeated by a daylight saving change (A15). There is no per-user time zone (D5/A13).
- **Changed** 2026-12-18, during the second artifact review: a more precise timestamp is cut to milliseconds, not rounded, and a later read returns the same value as the response that created it (T10). The app takes today from the backend (D48).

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
- **Changed** 2026-12-18, during the artifact review: kept without versioning (D3): the rule is cheap and makes the backend and the app easier to change one at a time during development.

### D8: Unknown keys in fixed lists

- **Question**: What does an older app do when it receives a key it does not know in a fixed list, such as a new category or unit?
- **Decision**: The app tolerates it and does not fail. Adding a key to a fixed list is an additive change within v1. How the app shows an unknown key is decided in the app chunks.
- **Alternatives**: Adding a key is a breaking change that needs `/api/v2`.
- **Why**: not given
- **Depends on**: D3
- **Changed** 2026-12-18, during the artifact review: withdrawn. Without versioning (D3) no older app meets a new key, so the requirement "The app tolerates unknown fixed-list keys" was removed. Revisit with versioning after the MVP.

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
- **Changed** 2026-12-18, during the artifact review: an update sends only the fields the client may set. The item is identified by the path; its UUID, household, and created and updated times are never taken from the body (S5).

### D11: Success responses

- **Question**: What does a successful create, update and delete return?
- **Decision**: Create: 201 with the whole new item. Update: 200 with the whole item. Delete: 204 with an empty body.
- **Alternatives**: Always 200 with the item, delete included.
- **Why**: not given
- **Depends on**: D10
- **Changed** 2026-12-18, during the artifact review: an operation that creates or changes several items in one request defines its success status, its body and how a rejection names the affected item in its feature spec (D4).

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
- **Changed** 2026-12-18, during the artifact review: the rule holds at every layer of the app, the HTTP engine's own retries included, also after a 5xx response, and equally for sign-in and refresh (A2, T24).
- **Changed** 2026-12-18, during the second artifact review: the app's HTTP engines have their own retries turned off (T3).

### D15: Request body size

- **Question**: How large can a request body be?
- **Decision**: The backend sets no request body size limit. The reverse proxy in front of it limits the body size; the limit is decided in `infra-vps`.
- **Alternatives**: At most 256 KB in the backend, rejected with 413 `PAYLOAD_TOO_LARGE`; 1 MB.
- **Why**: The app never sends large bodies (the largest valid request is about 70 KB). A limit in the proxy is one configuration line and still protects the public sign-in endpoint.
- **Depends on**: D18
- **Changed** 2026-12-18, during the artifact review: was "at most 256 KB in the backend, 413 `PAYLOAD_TOO_LARGE` above it" (S4/T12).

### D16: Error shape

- **Question**: What does every error response look like?
- **Decision**: RFC 9457 problem details (`application/problem+json`) with a stable `code`, plus a `fieldErrors` list. Each field error has `field` (the property path in the request, e.g. `ingredients[2].unit`), `code`, and for limits `min` and/or `max`.
- **Alternatives**: Field errors with `field` and `code` only.
- **Why**: not given. RFC 9457 with a stable code is already required by `backend/AGENTS.md`.
- **Depends on**: none
- **Changed** 2026-12-18, during the artifact review: every field error carries `min` and `max`; a limit that does not apply is `null` (T20).
- **Changed** 2026-12-18, during the second artifact review: the backend sends every error as `application/problem+json`, whatever the request's `Accept` header says, and the app reads an error body as a problem when it parses as JSON with a `code`, whatever its content type (A6). Each field gets at most one field error (D51).

### D17: Error text

- **Question**: Who are `title` and `detail` for?
- **Decision**: English text for developers only. The app never shows it; it turns the codes into its own user-facing text.
- **Alternatives**: The backend sends text for the user.
- **Why**: not given
- **Depends on**: D16

### D18: Error code catalog

- **Question**: Which top-level error codes exist, and are they all decided now?
- **Decision**: The general codes are decided now: 400 `VALIDATION_FAILED`, 400 `MALFORMED_REQUEST`, 401 `UNAUTHENTICATED`, 401 `INVALID_PROVIDER_TOKEN`, 401 `INVALID_REFRESH_TOKEN`, 404 `NOT_FOUND`, 404 `ROUTE_NOT_FOUND`, 409 `CONFLICT`, 415 `UNSUPPORTED_MEDIA_TYPE`, 500 `INTERNAL_ERROR`, plus the codes in D20 and D35. Feature chunks may add codes; adding one is additive. The app handles an unknown code by its HTTP status.
- **Alternatives**: Decide every code now, including those of features not yet planned.
- **Why**: not given
- **Depends on**: D16
- **Changed** 2026-12-18: added the code of D35.
- **Changed** 2026-12-18, during the artifact review: removed 429 `RATE_LIMITED`, because v1 has no rate limiting (D30).
- **Changed** 2026-12-18, during the artifact review: removed 413 `PAYLOAD_TOO_LARGE`, because the backend sets no body limit (D15). The app also handles an error response that is not a readable problem, such as an HTML 502 from the reverse proxy, by its HTTP status (A9).
- **Changed** 2026-12-18, during the artifact review: without versioning (D3), adding a code is no longer an "additive change", and the app needs no rule for codes it does not know. The rule for error responses that are not problems stays (A9).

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
- **Changed** 2026-12-18, during the artifact review: the rule covers the endpoints under `/api/v1`. An endpoint outside it, such as the health check, the OpenAPI schema or a sign-in provider's callback, is defined by the chunk that adds it (C3). Sign-in and refresh ignore the `Authorization` header (T2).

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
- **Changed** 2026-12-18, during the artifact review: every access token names its session, a refresh keeps the session, and logout identifies the session from the access token alone (A4).

### D26: Refresh token reuse

- **Question**: What happens when an already rotated refresh token is used again?
- **Decision**: The session it belongs to ends: the reused token and the current one both stop working, and that device has to sign in again. The user's other sessions stay.
- **Alternatives**: End every session of the user; only reject the request.
- **Why**: not given
- **Depends on**: D24, D25
- **Changed** 2026-12-18, during the artifact review: a refresh token is accepted at most once, even when several requests carry it at the same time (S1), and a rotated token is recognized as reused for as long as its session lasts (S2).
- **Changed** 2026-12-18, during the second artifact review: the check that a refresh token is current and its rotation are one atomic step, so that parallel refreshes and a refresh racing a logout cannot leave a working token behind (S2/T2).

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
- **Changed** 2026-12-18, during the artifact review: a 401 with any other code starts no refresh (T6). A 401 for an access token older than the stored one is repeated with the stored token, without a new refresh (A3). When the refresh fails other than with `INVALID_REFRESH_TOKEN` (no response, a timeout, a 5xx), the app keeps both tokens and reports the request as failed (A1/T7).
- **Changed** 2026-12-18, during the second artifact review: a 401 whose body is not a readable problem starts no refresh either (T13).

### D29: Access tokens after logout or account deletion

- **Question**: What happens to an access token that has not yet expired after logout or account deletion?
- **Decision**: After logout it stays valid until it expires (at most 15 minutes); the app discards it. A deleted account's access token gets 401 `UNAUTHENTICATED` at once, because the user no longer exists. There is no per-request session check.
- **Alternatives**: Every request checks that the session is still active.
- **Why**: not given
- **Depends on**: D25

### D30: Rate limiting

- **Question**: How much of rate limiting is decided here?
- **Decision**: v1 has no rate limiting, so no request gets 429 and the app needs no handling for it. Rate limiting may come later, IP-based limits included, as its own change.
- **Alternatives**: Only the response here (429 `RATE_LIMITED` with `Retry-After`), with email-based limits on the auth endpoints decided in `be-auth`; decide the endpoints, keys and limits here as well.
- **Why**: Email-based limits protect little, and IP-based limits were not planned. The user does not see a need for now.
- **Depends on**: D18
- **Changed** 2026-12-18, during the artifact review: was "only the 429 response here, limits in `be-auth`". `backend/AGENTS.md` §5 and the `be-auth` chunk were updated to match.

### D31: Testing

- **Question**: Where are these rules tested?
- **Decision**: In the chunks that implement them: serialization round-trip tests in `contract` (dates, null, unknown fields), integration tests in `be-common` (error model, precedence, size limit) and `be-auth` (token rules), and MockEngine tests in `app-api-client` and `app-auth-connect` (error mapping, refresh). This change writes specs only.
- **Alternatives**: A shared contract test suite that the backend and the app both run.
- **Why**: not given
- **Depends on**: D1
- **Changed** 2026-12-18, during the artifact review: `be-common` no longer tests a size limit (D15). It also tests that the backend's own JSON settings produce the wire formats, since the backend serializes with Jackson, not with the contract's library (D7 finding).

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
- **Changed** 2026-12-18, during the artifact review: a text of only whitespace also counts as empty and gets `REQUIRED` (A8).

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

### D36: Precedence of 415

- **Question**: Where does 415 fit into the error precedence of D21?
- **Decision**: The full order is: 1. 401, 2. 404 `ROUTE_NOT_FOUND`, 3. 415 `UNSUPPORTED_MEDIA_TYPE`, 4. 400 `MALFORMED_REQUEST`, 5. 400 `VALIDATION_FAILED`, 6. 404 `NOT_FOUND`, 7. 409.
- **Alternatives**: none offered
- **Why**: not given. The media type is known before the body is read.
- **Depends on**: D21
- Added on 2026-12-18 while writing the specs.
- **Changed** 2026-12-18, during the artifact review: removed 429 `RATE_LIMITED` from the top of the order, because v1 has no rate limiting (D30).
- **Changed** 2026-12-18, during the artifact review: removed 413 `PAYLOAD_TOO_LARGE`, because the backend sets no body limit (D15).
- **Changed** 2026-12-18, during the second artifact review: on sign-in and refresh, `INVALID_PROVIDER_TOKEN` and `INVALID_REFRESH_TOKEN` come after 5. `VALIDATION_FAILED` (T15).

### D37: Repeated logout

- **Question**: What does a logout return when the session of the access token has already ended?
- **Decision**: 204, and nothing changes. Logout can be repeated safely, e.g. after a lost response.
- **Alternatives**: 401 `UNAUTHENTICATED`.
- **Why**: not given
- **Depends on**: D25, D29
- Added on 2026-12-18 while writing the specs.
- **Changed** 2026-12-18, during the artifact review: when the user of the access token no longer exists, logout gets 401 `UNAUTHENTICATED`, as for any other request after account deletion (A16).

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
- **Changed** 2026-12-18, during the artifact review: withdrawn. The backend sets no body limit (D15).

### D40: Limits in field errors

- **Question**: Which field errors carry `min` and `max`?
- **Decision**: Only `TOO_SHORT`, `TOO_LONG` and `TOO_MANY`, as whole numbers (characters or items). `OUT_OF_RANGE` for a date outside the planning window carries no limits; the app knows today and the window itself.
- **Alternatives**: `OUT_OF_RANGE` also carries the window's first and last date.
- **Why**: not given. Keeps the type of the limits simple.
- **Depends on**: D16, D20
- Added on 2026-12-18 while writing the specs.
- **Changed** 2026-12-18, during the second artifact review: the app knows today from the backend, which sends it with the plan (D48).

### D41: Keys outside a fixed list

- **Question**: What does the backend return for a category or unit key that is not in its fixed list, or is empty?
- **Decision**: 400 `MALFORMED_REQUEST`, the same as a value of the wrong type. `INVALID_VALUE` stays for readable values that a field rule does not allow. The `domain-recipe` scenarios "Unknown category", "Missing unit" and "Unit outside the list" change to match.
- **Alternatives**: 400 `VALIDATION_FAILED` with an `INVALID_VALUE` field error (or `REQUIRED` for an empty key).
- **Why**: The user writes every client, and the apps only offer valid keys, so such a request can only come from a bug. Matches D32 and strict enum types.
- **Depends on**: D19, D32
- Added on 2026-12-18 during the artifact review (finding D1/T1).

### D42: Exact access token lifetime

- **Question**: Does the backend allow any clock tolerance when it checks an access token's expiry?
- **Decision**: No. An access token is accepted until 15 minutes after it was issued and gets 401 `UNAUTHENTICATED` from then on.
- **Alternatives**: A named tolerance, such as 30 seconds; the JWT library's default of 60 seconds.
- **Why**: The user: the token is valid for 15 minutes. The backend issues and checks its own tokens, so there are no clocks to reconcile.
- **Depends on**: none
- Added on 2026-12-18 during the artifact review (finding T3).

### D43: Text length

- **Question**: How is the length of a text counted for the character limits?
- **Decision**: As UTF-16 code units (Kotlin `String.length`), as sent, without normalization. Every character limit and every `min` and `max` of a field error uses this count.
- **Alternatives**: Unicode code points; user-perceived characters (graphemes).
- **Why**: not given; the reviewers' proposal was accepted. Both sides are Kotlin, so the count is the same on both.
- **Depends on**: D40
- Added on 2026-12-18 during the artifact review (finding A7).

### D44: What logs may hold

- **Question**: What may the backend and the app write to their logs?
- **Decision**: Only what is needed for debugging. No access, refresh or provider token, and no personal data such as an email address or a name, in any build or environment. A user may be identified in a log by their UUID.
- **Alternatives**: Tokens masked but present; personal data allowed in debug builds.
- **Why**: The user: sensitive data must not reach the logs.
- **Depends on**: D23
- Added on 2026-12-18 during the artifact review (findings S8, S6).
- **Changed** 2026-12-18, during the second artifact review: the rule also covers crash reports, analytics events and other telemetry, and what libraries write (HTTP client, request and SQL parameter logging). Personal data means a user's email address, a user's name or a household's name (S5, T5).

### D45: Household of a created item

- **Question**: Which household does a created item belong to?
- **Decision**: Always the household of the user whose access token sent the request. Its UUID, household and created and updated times are set by the backend and never taken from the request body.
- **Alternatives**: none offered
- **Why**: not given; the reviewers' proposal was accepted. Without it, a create could name another household in its body.
- **Depends on**: D10
- Added on 2026-12-18 during the second artifact review (finding S1).

### D46: Fixed-list keys on the wire

- **Question**: How is a fixed-list value, such as a category or a unit, written on the wire?
- **Decision**: As exactly the key its domain spec names, such as `főzelék` or `dkg`, compared case-sensitively. The backend's JSON settings write and read the same field names and keys as the contract's serializer, whatever annotations the contract types carry.
- **Alternatives**: ASCII keys, such as `fozelek`, named in `domain-recipe`.
- **Why**: not given; the reviewers' recommendation was accepted. The backend serializes with Jackson, which ignores the contract serializer's annotations.
- **Depends on**: D4, D41
- Added on 2026-12-18 during the second artifact review (finding A2).

### D47: The household a request acts on

- **Question**: Which household does a request act on when the user has just joined another one?
- **Decision**: The household the user belongs to when the backend handles the request, never a household named in the access token. A request sent with a token issued before a join acts on the new household. What the token carries is still decided in `be-common`.
- **Alternatives**: The join response returns new tokens, and older access tokens of that user get 401 `UNAUTHENTICATED`.
- **Why**: not given; the reviewers' recommendation was accepted. Otherwise a recipe saved within 15 minutes of a join lands in the old household.
- **Depends on**: D25, D29
- Added on 2026-12-18 during the second artifact review (finding A1).

### D48: Where the app gets today

- **Question**: How does the app know which day is today?
- **Decision**: From the backend, which sends it with the plan it returns. The app does not work it out from the device clock.
- **Alternatives**: The app computes today from the device clock in Budapest time, and a phone with a wrong clock keeps getting rejections.
- **Why**: not given; the reviewers' recommendation was accepted.
- **Depends on**: D5
- Added on 2026-12-18 during the second artifact review (finding A3).

### D49: Whitespace and trimming

- **Question**: What counts as whitespace, and is text trimmed?
- **Decision**: Whitespace is a character for which Kotlin `Char.isWhitespace()` is true, and both sides decide that a text is empty with Kotlin `String.isBlank()`. Text is stored and returned as sent, without trimming.
- **Alternatives**: Both sides trim leading and trailing whitespace before checking and storing.
- **Why**: not given; the reviewers' recommendation was accepted. Jakarta `@NotBlank` and Kotlin `isBlank()` disagree on a no-break space.
- **Depends on**: D33, D43
- Added on 2026-12-18 during the second artifact review (findings A4/T7).

### D50: The app on logout

- **Question**: What does the app do when the user logs out and the logout request gets no response?
- **Decision**: It discards both tokens and shows the sign-in screen, whether or not the logout request gets a response. A refresh that finishes after that does not store its tokens.
- **Alternatives**: Keep the user signed in and report the failure.
- **Why**: not given; the reviewers' recommendation was accepted.
- **Depends on**: D25, D29
- Added on 2026-12-18 during the second artifact review (findings A8/T14).

### D51: One field error per field

- **Question**: Can one field get several field errors?
- **Decision**: No. Each field gets at most one field error, and `REQUIRED` wins over every other code. The list holds one field error for every field that breaks a rule.
- **Alternatives**: List every rule a field breaks.
- **Why**: not given; the reviewers' recommendation was accepted.
- **Depends on**: D16, D19, D33
- Added on 2026-12-18 during the second artifact review (finding T6).

### D52: Paths outside `/api` that no chunk defines

- **Question**: What does a path outside `/api` get when no chunk defines it?
- **Decision**: 404 `ROUTE_NOT_FOUND`, with or without an access token. A path outside `/api` that a chunk defines keeps the rules that chunk sets (D22).
- **Alternatives**: Leave it undefined.
- **Why**: not given; the reviewers' recommendation was accepted.
- **Depends on**: D21, D22
- Added on 2026-12-18 during the second artifact review (finding T8).

### D53: Query parameters

- **Question**: What does a bad query parameter get?
- **Decision**: A missing parameter, or one that cannot be read as its type, gets 400 `MALFORMED_REQUEST`. A readable parameter that breaks a rule, such as a date range longer than allowed, gets 400 `VALIDATION_FAILED` with a field error whose path is the parameter's name.
- **Alternatives**: none offered
- **Why**: not given; the reviewers' proposal was accepted. The plan is requested by date range.
- **Depends on**: D13, D32
- Added on 2026-12-18 during the second artifact review (finding A5).

### D54: An item deleted during a request

- **Question**: What happens when the item a request refers to is deleted while the request is being handled?
- **Decision**: The request either takes effect before the deletion, so that the deletion also removes what it created, or gets 404 `NOT_FOUND`. It never gets 500 `INTERNAL_ERROR`, and no stored item refers to a deleted item.
- **Alternatives**: none offered
- **Why**: not given; the reviewers' proposal was accepted.
- **Depends on**: D12, D34
- Added on 2026-12-18 during the second artifact review (finding A7).

### D55: Where the app sends its tokens

- **Question**: To which hosts may the app send its tokens?
- **Decision**: Only to the Csuporka backend's base URL for its build, never to another host, including when it follows a redirect.
- **Alternatives**: none offered
- **Why**: not given; the reviewers' proposal was accepted. A leaked access token is enough to delete the account.
- **Depends on**: D23
- Added on 2026-12-18 during the second artifact review (finding S6).

## Facts

- Access tokens last 15 minutes and refresh tokens 30 days; refresh tokens rotate. — source: `docs/breakdown/OVERVIEW.md` (tech stack)
- Access tokens are HMAC-signed JWTs; refresh tokens are opaque, stored hashed, and rotating. — source: `backend/AGENTS.md` §5
- There is no rate limiting in v1. — source: `backend/AGENTS.md` §5 (changed 2026-12-18 with D30)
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
- Google and Apple token verification, signing key management, Apple's hidden email: `be-auth`.
- Rate limiting, email- or IP-based: not in v1; it may come later as its own change (D30).
- What the access token carries (e.g. the household ID) and the current-user principal: `be-common`. Requests act on the user's current household whatever the token carries (D47).
- Longest date range of a plan request: `be-planner`.
- Timeouts, base URLs, cleartext HTTP in development builds, user-facing error messages: `app-api-client`.
- API versioning: not until the MVP (D3).
- HTTPS and TLS: `infra-vps`.
- Language of user-facing text: `app-scaffolding`.
- Empty, loading and failed-request states: the feature chunks.

## Deferred

None
