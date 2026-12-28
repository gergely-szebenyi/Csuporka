# Proposal

## Why

The backend starts and answers its health check, but it has no JSON settings for the contract's types and no error handling: an error comes back as Spring Boot's default JSON or an HTML page, not as the contract's problem body. `be-auth` and `be-recipes` need both before they can build endpoints, so this is the first of the four `be-common` changes (decisions.md D1).

## What Changes

- Jackson writes and reads the contract's wire formats: `kotlin.uuid.Uuid`, `kotlin.time.Instant`, `kotlinx.datetime.LocalDate` and `LocalTime` go through the contract's own serializers (D3), so timestamps end `.000Z`, UUIDs are lowercase, days are `YYYY-MM-DD` and times `HH:mm`. Unknown request fields are ignored, and a missing or `null` non-nullable field is rejected.
- A global error handler in `:common` (D5) answers every error with the contract's `ProblemDto` (D4) and content type `application/problem+json`, whatever the `Accept` header (D13): `VALIDATION_FAILED`, `MALFORMED_REQUEST`, `UNSUPPORTED_MEDIA_TYPE`, `NOT_FOUND`, `ROUTE_NOT_FOUND`, `CONFLICT` and `INTERNAL_ERROR`.
- Each error code has a fixed English `title` and `detail` (D6). A 500 reveals nothing internal and is logged at `ERROR` with its stack trace; 4xx responses are not logged (D9).
- Errors that never reach a controller (undefined path, Spring Boot's `/error` fallback) get the same problem body (D10). An unsupported method gets 404 `ROUTE_NOT_FOUND` (D11). An unreadable path variable gets 404 `NOT_FOUND`, an unreadable or missing query parameter 400 `MALFORMED_REQUEST` (D12).
- `:common` provides one exception that carries field errors; controllers call the contract's validators explicitly and throw it (D7). No Bean Validation (D14).
- End-to-end tests through a probe controller in `:app`'s test sources check the JSON formats and the error codes (D8).
- `backend/AGENTS.md` §3 and §7 are updated (D15).

## Capabilities

### New Capabilities
- `backend/backend-errors`: what only the backend decides about error responses: fixed developer text per code, which errors are logged, and that the problem body carries only the contract's fields.

### Modified Capabilities
None.

### Contract requirements

Implements, from `specs/contract/api-errors`:
- "Errors are problem details with a stable code"
- "Error text is for developers only"
- "Field errors name the field" and "One field error per field" (the handler writes the validators' field errors unchanged)
- "Request error codes"
- "Not-found error codes"
- "Conflict error codes" (`CONFLICT` only; the specific codes come with their feature chunks)
- "Malformed requests"
- "Query parameters follow the body rules"
- "Missing items are not found" (the malformed-UUID-in-path case; the other cases come with the endpoints)
- "Unknown routes"
- "Error precedence" (steps 2–7; step 1, the 401, comes with the security change)
- "Internal errors reveal no details" (except "Failure before the request reaches its endpoint", which comes with the security change)

Implements, from `specs/contract/api-conventions`:
- "Field names follow the contract"
- "Fixed-list keys are the same on both sides"
- "Timestamps are UTC with milliseconds"
- "Calendar days and times of day are in Budapest time" (the wire format only)
- "Documented fields are always present"
- "Unknown fields are ignored"
- "UUIDs are lowercase and case-insensitive"

Depends on:
- `specs/contract/contract-validation`, "Both sides check requests with the contract's validators"
- `specs/contract/api-auth-tokens`, "Logs hold no tokens or personal data" (what the 500 log may contain)
- `specs/contract/domain-household`, "Field rules are checked on both sides"

## Impact

- `backend/common`: Web MVC dependency, the Jackson module for the contract's types, the global error handler, the replacement of the `/error` fallback, the field-error exception.
- `backend/app`: test sources gain a probe controller and end-to-end tests for JSON formats and error codes.
- `backend/AGENTS.md` §3 and §7.
- No contract change, no migration, no real API endpoint.
