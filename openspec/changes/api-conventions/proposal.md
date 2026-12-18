# Proposal

## Why

The contract code, `be-common`, `be-auth`, `app-api-client` and every feature chunk need the same answers to the same questions: how dates and empty values are sent, what an error looks like and which code it carries, and how tokens are refreshed. Settling them once, before any endpoint exists, keeps the backend and the app from guessing differently.

## What Changes

- Every endpoint lives under `/api/v1`. Within v1 only additive changes are allowed, including new fields, new error codes and new fixed-list keys.
- Wire formats: field names are the contract's camelCase property names; timestamps are UTC ISO 8601 with milliseconds; plan days are `YYYY-MM-DD` and times of day `HH:mm`, both in Budapest time; UUIDs are sent lowercase.
- Documented fields are always present; empty values are `""` or `[]`; `null` appears only where a spec allows it. Unknown fields are ignored on both sides, and the app tolerates unknown fixed-list keys.
- Updates replace the whole item. Create returns 201 with the item, update 200 with the item, delete 204. Lists come whole. The app never resends a create on its own. Request bodies are limited to 262,144 bytes.
- Every error is an RFC 9457 problem with a stable code and a list of field errors. A closed set of field error codes is defined, as are general error codes that features may extend. Error text is for developers only, and internal details never leave the server.
- A fixed precedence decides which error a request with several problems gets. Malformed requests, missing items, unknown routes and references to missing items each get a defined code.
- Token rules: only sign-in and refresh are public; the access token travels in the `Authorization` header and the refresh token in the body. Refresh tokens rotate and slide for 30 days. Each device has its own session; logout ends only that one, and account deletion ends all. Reusing a rotated refresh token ends its session. The app runs at most one refresh at a time and retries a request once after a 401.
- A rate-limited request gets 429 with `Retry-After`, and the app does not retry on its own.
- The domain rejections get codes: `DAY_ALREADY_PLANNED`, `OUT_OF_RANGE` for a date outside the planning window, `PAST_DAY_READ_ONLY` and `LIMIT_REACHED`.

## Capabilities

### New Capabilities
- `contract/api-conventions`: Versioning and wire formats, and how requests and responses behave on every endpoint.
- `contract/api-errors`: The error response, the error and field error codes, and which error wins when a request has several problems.
- `contract/api-auth-tokens`: Access and refresh tokens, sessions per device, logout, the app's refresh behavior and the rate-limit response.

Requirements this change adds:

- `specs/contract/api-conventions/spec.md`
  - Endpoints share a versioned base path
  - A version changes only by addition
  - Field names follow the contract
  - Timestamps are UTC with milliseconds
  - Calendar days and times of day are in Budapest time
  - Documented fields are always present
  - Unknown fields are ignored
  - The app tolerates unknown fixed-list keys
  - UUIDs are lowercase and case-insensitive
  - Updates replace the whole item
  - Success responses
  - Lists are returned whole
  - Creates are not resent automatically
  - Request bodies are limited in size
- `specs/contract/api-errors/spec.md`
  - Errors are problem details with a stable code
  - Error text is for developers only
  - Field errors name the field
  - Field error codes
  - Request error codes
  - Authentication error codes
  - Not-found error codes
  - Conflict error codes
  - Clients handle unknown codes by HTTP status
  - Malformed requests
  - Missing items are not found
  - Unknown routes
  - Error precedence
  - Internal errors reveal no details
- `specs/contract/api-auth-tokens/spec.md`
  - Only sign-in and refresh are public
  - Access tokens travel in the Authorization header
  - Access tokens last 15 minutes
  - Refresh tokens travel in the body
  - Refresh rotates the refresh token
  - Each device has its own session
  - Logout ends the current session
  - Account deletion ends every session
  - Reusing a rotated refresh token ends its session
  - The app runs one refresh at a time
  - The app refreshes once after a 401
  - Rate-limited requests

Existing requirements this change depends on:

- `specs/contract/domain-household/spec.md`: "Other households' data is not found", "Concurrent changes resolve as last write wins", "Field rules are checked on both sides"
- `specs/contract/domain-plan/spec.md`: "Today is decided in Budapest time"
- `specs/contract/domain-user/spec.md`: "Account deletion is permanent"

### Modified Capabilities
- `contract/domain-plan`: "At most one plan entry per day" and "Plan entries change only within the planning window" gain error codes in their scenarios.
- `contract/domain-shopping-list`: "Manual items" gains error codes in its scenarios.

## Impact

- No code changes. The rules are implemented and tested later: serialization in the `contract` code change, the error model and size limit in `be-common`, token rules and rate limits in `be-auth`, and error mapping and refresh in `app-api-client` and `app-auth-connect`.
- `backend/AGENTS.md` §4 and §5 stay as they are; this change fills in what they leave to the contract.
- Not breaking: no endpoints, contract types or data exist yet.
