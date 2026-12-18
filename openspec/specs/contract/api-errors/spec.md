# api-errors Specification

## Purpose

Defines what every error response of the Csuporka API looks like, the error codes and field error codes both sides rely on, which error a request with several problems gets, and what error responses must never reveal.

## Requirements

### Requirement: Errors are problem details with a stable code
Every error response SHALL have the content type `application/problem+json` and an RFC 9457 problem body with the HTTP status, a stable error code and a list of field errors. The list SHALL hold at least one field error when the code is `VALIDATION_FAILED`, and SHALL be empty for every other code. The backend SHALL send every error with content type `application/problem+json`, whatever the request's `Accept` header says.

#### Scenario: Not found
- **WHEN** the app requests a recipe that does not exist
- **THEN** the response is 404 with content type `application/problem+json`, the code `NOT_FOUND` and an empty list of field errors

#### Scenario: Errors outside the controllers
- **WHEN** a request gets 401 `UNAUTHENTICATED`, 404 `ROUTE_NOT_FOUND` or 415 `UNSUPPORTED_MEDIA_TYPE`
- **THEN** each response has content type `application/problem+json`, its code and an empty list of field errors

#### Scenario: Request that accepts only JSON
- **WHEN** a request with `Accept: application/json` plans an already planned day
- **THEN** the response has content type `application/problem+json` and the code `DAY_ALREADY_PLANNED`

### Requirement: Error text is for developers only
The `title` and `detail` of a problem SHALL be English text meant for developers. The app SHALL NOT show them to the user; it SHALL choose the text it shows from the error code, the field error codes and the HTTP status.

#### Scenario: Validation error shown to the user
- **WHEN** the app gets a validation error for a recipe name with the field error code `TOO_LONG`
- **THEN** the app shows its own text for that code, not the problem's `title` or `detail`

### Requirement: Field errors name the field
Each field error SHALL give the path of the field in the request body, written with a dot between properties and a zero-based index in brackets for list items, such as `ingredients[2].unit`, and a field error code. Every field error SHALL carry the minimum and the maximum, as whole numbers or `null`: `TOO_SHORT` gives the minimum, `TOO_LONG` and `TOO_MANY` the maximum, and every other limit is `null`.

#### Scenario: Name missing in the third ingredient line
- **WHEN** a recipe is saved whose third ingredient line has an empty name
- **THEN** the response has a field error with the path `ingredients[2].name`, the code `REQUIRED`, and the minimum and maximum `null`

#### Scenario: Name too long
- **WHEN** a recipe is saved with a name of 101 characters
- **THEN** the response has a field error with the path `name`, the code `TOO_LONG`, the maximum 100 and the minimum `null`

### Requirement: One field error per field
Each field SHALL get at most one field error, and `REQUIRED` wins over every other code. The list SHALL hold one field error for every field that breaks a rule.

#### Scenario: Empty required text
- **WHEN** a shared household is created with the name `""`
- **THEN** the only field error for the name has the code `REQUIRED`

### Requirement: Field error codes
Every field error code SHALL be one of: `REQUIRED` (a required text is `""` or holds only whitespace, or a list that needs an item is `[]`), `TOO_SHORT` (not empty, but shorter than the minimum), `TOO_LONG` (longer than the maximum), `TOO_MANY` (a list holds more items than the maximum), `DUPLICATE` (a value repeats one that must be unique), `INVALID_VALUE` (a readable value that a field rule does not allow) and `OUT_OF_RANGE` (a date outside its allowed range).

#### Scenario: Name of only spaces
- **WHEN** a recipe is saved with the name `   `
- **THEN** the field error for `name` has the code `REQUIRED`

#### Scenario: Name of only no-break spaces
- **WHEN** a recipe is saved with a name of two no-break spaces (U+00A0)
- **THEN** the field error for `name` has the code `REQUIRED`

#### Scenario: Too many ingredient lines
- **WHEN** a recipe is saved with 51 ingredient lines
- **THEN** the field error has the path `ingredients`, the code `TOO_MANY` and the maximum 50

#### Scenario: Repeated category
- **WHEN** a recipe is saved with the same category twice
- **THEN** the field error has the path of the second copy, such as `categories[1]`, and the code `DUPLICATE`

### Requirement: Request error codes
The backend SHALL use these codes for a request it cannot accept as sent: 400 `VALIDATION_FAILED` when the body breaks a field rule, as defined in `specs/contract/domain-household/spec.md`, requirement "Field rules are checked on both sides"; 400 `MALFORMED_REQUEST` when the body cannot be read; 415 `UNSUPPORTED_MEDIA_TYPE` when a body is not sent as `application/json`.

#### Scenario: Body sent as plain text
- **WHEN** the backend receives a recipe with the content type `text/plain`
- **THEN** the request is rejected with 415 `UNSUPPORTED_MEDIA_TYPE` and nothing is stored

### Requirement: Authentication error codes
The backend SHALL use these codes, all with status 401: `UNAUTHENTICATED` when the access token is missing, invalid or expired, or its user no longer exists; `INVALID_PROVIDER_TOKEN` when the Google or Apple token sent to sign in fails verification; `INVALID_REFRESH_TOKEN` when the refresh token is unknown, expired, already rotated, or its session has ended.

#### Scenario: Expired access token
- **WHEN** a request carries an access token that expired one second ago
- **THEN** the response is 401 `UNAUTHENTICATED`

#### Scenario: Tampered access token
- **WHEN** a request carries an access token whose payload was changed after signing
- **THEN** the response is 401 `UNAUTHENTICATED`

#### Scenario: Token signed with another key
- **WHEN** a request carries an access token signed with a key other than the backend's, or unsigned
- **THEN** the response is 401 `UNAUTHENTICATED`

#### Scenario: Rejected provider token
- **WHEN** a sign-in request carries a Google token that fails verification
- **THEN** the response is 401 `INVALID_PROVIDER_TOKEN` and no session is created

### Requirement: Not-found error codes
The backend SHALL use 404 `NOT_FOUND` when the item a request refers to cannot be found, and 404 `ROUTE_NOT_FOUND` when the path or method of the request is not part of the API.

#### Scenario: Two kinds of not found
- **WHEN** one request asks for a recipe UUID that does not exist and another calls a path that does not exist
- **THEN** the first gets `NOT_FOUND` and the second `ROUTE_NOT_FOUND`

### Requirement: Conflict error codes
The backend SHALL use these codes, all with status 409, when a request conflicts with stored data: `DAY_ALREADY_PLANNED` and `PAST_DAY_READ_ONLY`, as used in `specs/contract/domain-plan/spec.md`; `LIMIT_REACHED`, as used in `specs/contract/domain-shopping-list/spec.md`; and `CONFLICT` for a conflict that has no more specific code.

#### Scenario: Specific code wins
- **WHEN** a recipe is planned for a date that already has a plan entry
- **THEN** the response is 409 with the code `DAY_ALREADY_PLANNED`, not `CONFLICT`

### Requirement: Errors that are not problems are handled by status
When an error response is not a readable problem, such as a 502, 503 or 504 page from the reverse proxy in front of the backend, the app SHALL handle it by its HTTP status and SHALL NOT fail. The app SHALL read an error body as a problem when it parses as JSON with a `code`, whatever its content type; any other error body is not a readable problem.

#### Scenario: HTML page from the proxy
- **WHEN** the app gets a 502 with an HTML body
- **THEN** the app reports the request as failed exactly as for a 500 `INTERNAL_ERROR` problem, and no exception leaves the API client

### Requirement: Malformed requests
The backend SHALL reject with 400 `MALFORMED_REQUEST` a body that is not valid JSON, lacks a documented field, holds `null` in a field that is not nullable, or holds a value that cannot be read as its type, such as text instead of a number or a malformed UUID or date. A key that is not in its fixed list, such as an unknown or empty category or unit, SHALL count as a value that cannot be read as its type. Nothing SHALL change.

#### Scenario: Missing field
- **WHEN** the backend receives a recipe without its description field
- **THEN** the request is rejected with `MALFORMED_REQUEST` and nothing is stored

#### Scenario: Malformed UUID in the body
- **WHEN** a plan entry is created with the recipe UUID `not-a-uuid`
- **THEN** the request is rejected with `MALFORMED_REQUEST` and no entry is created

#### Scenario: Unknown unit key
- **WHEN** a recipe is saved with an ingredient line whose unit is `gerezd`
- **THEN** the request is rejected with `MALFORMED_REQUEST`, not `VALIDATION_FAILED`, and nothing is stored

### Requirement: Query parameters follow the body rules
A query parameter that is missing or cannot be read as its type SHALL get 400 `MALFORMED_REQUEST`, as a body field does. A readable query parameter that breaks a rule, such as a date range longer than allowed, SHALL get 400 `VALIDATION_FAILED` with a field error whose path is the parameter's name.

#### Scenario: Unreadable start date
- **WHEN** the plan is requested with the start date `2026-13-01`
- **THEN** the response is 400 `MALFORMED_REQUEST`

### Requirement: Missing items are not found
The backend SHALL return 404 `NOT_FOUND`, and change nothing, when the item in the request path does not exist, belongs to another household, as defined in `specs/contract/domain-household/spec.md`, requirement "Other households' data is not found", or has a malformed UUID; and when the body refers to an item that does not exist or belongs to another household.

#### Scenario: Malformed UUID in the path
- **WHEN** the app requests the recipe with the UUID `123`
- **THEN** the response is 404 `NOT_FOUND`, the same as for a well-formed UUID that does not exist

#### Scenario: Deleting a deleted item
- **WHEN** a recipe is deleted and then deleted again
- **THEN** the second request gets 404 `NOT_FOUND`

#### Scenario: Plan entry for a missing recipe
- **WHEN** a plan entry is created with the UUID of a recipe that was deleted
- **THEN** the request is rejected with 404 `NOT_FOUND` and no entry is created

#### Scenario: Plan entry for another household's recipe
- **WHEN** a plan entry is created with the UUID of a recipe of another household
- **THEN** the request is rejected with 404 `NOT_FOUND` and no entry is created

### Requirement: Items deleted during a request
When the item a request refers to is deleted while the request is being handled, the request SHALL either take effect before the deletion, so that the deletion also removes what it created, or get 404 `NOT_FOUND`. It SHALL NOT get 500 `INTERNAL_ERROR`, and no stored item SHALL refer to a deleted item.

#### Scenario: Recipe deleted during planning
- **WHEN** a recipe is deleted while a plan entry for it is being created
- **THEN** either the entry is created and then removed with the recipe, or the request gets 404 `NOT_FOUND`

### Requirement: Unknown routes
The backend SHALL return 404 `ROUTE_NOT_FOUND` for a path under `/api` that no endpoint has, and for a path under `/api` that does not support the request's HTTP method. A path outside `/api` that no chunk defines SHALL get 404 `ROUTE_NOT_FOUND`, with or without an access token.

#### Scenario: Unsupported method
- **WHEN** an authenticated request uses an HTTP method that the requested path does not support
- **THEN** the response is 404 `ROUTE_NOT_FOUND`

#### Scenario: Undefined path outside the API
- **WHEN** a request without an access token calls `/foo`, which no chunk defines
- **THEN** the response is 404 `ROUTE_NOT_FOUND`

### Requirement: Error precedence
When a request has several problems, the backend SHALL return the first that applies, in this order: 1. 401, except on public endpoints; 2. 404 `ROUTE_NOT_FOUND`; 3. 415 `UNSUPPORTED_MEDIA_TYPE`; 4. 400 `MALFORMED_REQUEST`; 5. 400 `VALIDATION_FAILED`; 6. 404 `NOT_FOUND`; 7. 409. On sign-in and refresh, `INVALID_PROVIDER_TOKEN` and `INVALID_REFRESH_TOKEN` come after 5. `VALIDATION_FAILED`.

#### Scenario: Unknown path without a token
- **WHEN** a request without an access token calls a path under `/api/` that does not exist
- **THEN** the response is 401 `UNAUTHENTICATED`, not 404

#### Scenario: Invalid data for a missing recipe
- **WHEN** an update with a recipe name of 101 characters is sent for a recipe that does not exist
- **THEN** the response is 400 `VALIDATION_FAILED`, not 404

#### Scenario: Unreadable body for a planned day
- **WHEN** a plan entry is created for a date that already has an entry and the body is not valid JSON
- **THEN** the response is 400 `MALFORMED_REQUEST`, not 409

#### Scenario: Past entry of another household
- **WHEN** a user deletes a plan entry for a past date that belongs to another household
- **THEN** the response is 404 `NOT_FOUND`, not 409

#### Scenario: Unreadable refresh request
- **WHEN** a refresh request's body is not valid JSON
- **THEN** the response is 400 `MALFORMED_REQUEST`, not 401

### Requirement: Internal errors reveal no details
An unexpected failure SHALL return 500 `INTERNAL_ERROR` with a generic `title` and `detail`. No error response SHALL contain a stack trace, exception message, SQL, file path or other internal detail.

#### Scenario: Unexpected failure
- **WHEN** the database is unreachable while a recipe is saved
- **THEN** the response is 500 `INTERNAL_ERROR` whose `title` and `detail` are the same as for any other unexpected failure, and its body names no class, query, host or file

#### Scenario: Unreadable body
- **WHEN** a plan entry is sent with the date `18-12-2026`
- **THEN** the response is 400 `MALFORMED_REQUEST` and its body names no class, package or parser message

#### Scenario: Failure before the request reaches its endpoint
- **WHEN** an unexpected failure happens while the access token is checked
- **THEN** the response is 500 `INTERNAL_ERROR` with content type `application/problem+json` and names no class, query, host or file
