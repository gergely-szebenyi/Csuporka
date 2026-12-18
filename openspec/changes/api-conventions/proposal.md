# Proposal

## Why

The contract code, `be-common`, `be-auth`, `app-api-client` and every feature chunk need the same answers to the same questions: how dates and empty values are sent, what an error looks like and which code it carries, and how tokens are refreshed. Settling them once, before any endpoint exists, keeps the backend and the app from guessing differently.

## What Changes

- Every endpoint lives under `/api`. The API has no version until the MVP: a change may break an earlier app, and the backend and the app change together.
- Wire formats: field names are the contract's camelCase property names; timestamps are UTC ISO 8601 with milliseconds; plan days are `YYYY-MM-DD` and times of day `HH:mm`, both in Budapest time; UUIDs are sent lowercase. Category and unit keys are sent exactly as the domain specs name them, by both serializers.
- Documented fields are always present; empty values are `""` or `[]`; `null` appears only where a spec allows it. Unknown fields are ignored on both sides.
- Updates replace the whole item. Create returns 201 with the item, update 200 with the item, delete 204. Lists come whole. The app never resends a create, sign-in or refresh on its own. The backend sets no body size limit; the reverse proxy does.
- Every error is an RFC 9457 problem with a stable code and a list of field errors. A closed set of field error codes is defined, as are general error codes that features may extend. An error response that is not a problem, such as a proxy's HTML page, is handled by its HTTP status. Error text is for developers only, and internal details never leave the server.
- These rules cover the JSON API under `/api`; endpoints outside it, such as the health check, are defined by the chunk that adds them.
- A fixed precedence decides which error a request with several problems gets. Malformed requests, missing items, unknown routes and references to missing items each get a defined code.
- Text length is counted in UTF-16 code units on both sides, and text of only whitespace counts as empty. Text is stored as sent, without trimming. An update never changes an item's UUID, household or timestamps, and a create always goes into the caller's household. The app's HTTP engines have their own retries turned off.
- Token rules: only sign-in and refresh are public; the access token travels in the `Authorization` header and the refresh token in the body. Access tokens last exactly 15 minutes. Refresh tokens rotate and slide for 30 days, and each works only once, even in parallel. Each device has its own session; logout ends only that one, and account deletion ends all. Reusing a rotated refresh token ends its session. The app runs at most one refresh at a time and retries a request once after a 401. The app signs out locally on logout, even without a response. Requests act on the user's current household, not one named in the token. Tokens go only to the backend. Logs, crash reports and telemetry hold no tokens or personal data.
- No rate limiting in v1, so there is no 429 response.
- The domain rejections get codes: `DAY_ALREADY_PLANNED`, `OUT_OF_RANGE` for a date outside the planning window, `PAST_DAY_READ_ONLY` and `LIMIT_REACHED`.

## Capabilities

### New Capabilities
- `contract/api-conventions`: The base path and wire formats, and how requests and responses behave on every endpoint.
- `contract/api-errors`: The error response, the error and field error codes, and which error wins when a request has several problems.
- `contract/api-auth-tokens`: Access and refresh tokens, sessions per device, logout and the app's refresh behavior.

Requirements this change adds:

- `specs/contract/api-conventions/spec.md`
  - Endpoints share a base path
  - Endpoints outside the API
  - Field names follow the contract
  - Fixed-list keys are the same on both sides
  - Timestamps are UTC with milliseconds
  - Calendar days and times of day are in Budapest time
  - The backend's clock decides today
  - Times of day across daylight saving changes
  - Documented fields are always present
  - Unknown fields are ignored
  - UUIDs are lowercase and case-insensitive
  - Text length is counted the same on both sides
  - Updates replace the whole item
  - Created items belong to the caller's household
  - Success responses
  - Lists are returned whole
  - Creates are not resent automatically
- `specs/contract/api-errors/spec.md`
  - Errors are problem details with a stable code
  - Error text is for developers only
  - Field errors name the field
  - One field error per field
  - Field error codes
  - Request error codes
  - Authentication error codes
  - Not-found error codes
  - Conflict error codes
  - Errors that are not problems are handled by status
  - Malformed requests
  - Query parameters follow the body rules
  - Missing items are not found
  - Items deleted during a request
  - Unknown routes
  - Error precedence
  - Internal errors reveal no details
- `specs/contract/api-auth-tokens/spec.md`
  - Only sign-in and refresh are public
  - Access tokens travel in the Authorization header
  - Access tokens last 15 minutes
  - Refresh tokens travel in the body
  - Logs hold no tokens or personal data
  - Refresh rotates the refresh token
  - A refresh token works only once
  - Each device has its own session
  - Logout ends the current session
  - The app signs out at once on logout
  - Access tokens name their session
  - Requests act on the user's current household
  - Account deletion ends every session
  - Reusing a rotated refresh token ends its session
  - The app runs one refresh at a time
  - The app refreshes once after a 401
  - A failed refresh keeps the tokens

Existing requirements this change depends on:

- `specs/contract/domain-household/spec.md`: "Other households' data is not found", "Concurrent changes resolve as last write wins", "Field rules are checked on both sides", "Only shared households have a name"
- `specs/contract/domain-plan/spec.md`: "Today is decided in Budapest time"
- `specs/contract/domain-user/spec.md`: "Account deletion is permanent"

### Modified Capabilities
- `contract/domain-plan`: "At most one plan entry per day" and "Plan entries change only within the planning window" gain error codes in their scenarios.
- `contract/domain-shopping-list`: "Manual items" gains error codes in its scenarios.
- `contract/domain-recipe`: "Categories are a fixed set" and "Ingredient lines" reject an unknown or empty key with `MALFORMED_REQUEST` instead of a validation error (D41); "Recipe fields" rejects a missing name with `MALFORMED_REQUEST` and adds an empty-name scenario with `REQUIRED`.
- `contract/domain-household`: "Field rules are checked on both sides" separates empty values (validation error) from keys outside a fixed list (malformed request).

## Impact

- No code changes. The rules are implemented and tested later: serialization in the `contract` code change, the error model in `be-common`, the request body limit in the reverse proxy (`infra-vps`), token rules in `be-auth`, and error mapping and refresh in `app-api-client` and `app-auth-connect`.
- `backend/AGENTS.md` §4 stays as it is; this change fills in what it leaves to the contract. §5 now says there is no rate limiting in v1 (D30), and the `be-auth` chunk no longer plans it.
- Not breaking: no endpoints, contract types or data exist yet.
