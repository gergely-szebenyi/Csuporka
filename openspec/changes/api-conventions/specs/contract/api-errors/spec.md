# Spec Delta

## Purpose

Defines what every error response of the Csuporka API looks like, the error codes and field error codes both sides rely on, which error a request with several problems gets, and what error responses must never reveal.

## ADDED Requirements

### Requirement: Errors are problem details with a stable code
Every error response SHALL have the content type `application/problem+json` and an RFC 9457 problem body with the HTTP status, a stable error code and a list of field errors. The list SHALL hold at least one field error when the code is `VALIDATION_FAILED`, and SHALL be empty for every other code.

#### Scenario: Not found
- **WHEN** the app requests a recipe that does not exist
- **THEN** the response is 404 with content type `application/problem+json`, the code `NOT_FOUND` and an empty list of field errors

### Requirement: Error text is for developers only
The `title` and `detail` of a problem SHALL be English text meant for developers. The app SHALL NOT show them to the user; it SHALL choose the text it shows from the error code, the field error codes and the HTTP status.

#### Scenario: Validation error shown to the user
- **WHEN** the app gets a validation error for a recipe name with the field error code `TOO_LONG`
- **THEN** the app shows its own text for that code, not the problem's `title` or `detail`

### Requirement: Field errors name the field
Each field error SHALL give the path of the field in the request body, written with a dot between properties and a zero-based index in brackets for list items, such as `ingredients[2].unit`, and a field error code. `TOO_SHORT` SHALL also give the minimum, and `TOO_LONG` and `TOO_MANY` the maximum, as whole numbers. No other field error code SHALL give a limit.

#### Scenario: Unit missing in the third ingredient line
- **WHEN** a recipe is saved whose third ingredient line has an empty unit
- **THEN** the response has a field error with the path `ingredients[2].unit` and the code `REQUIRED`

#### Scenario: Name too long
- **WHEN** a recipe is saved with a name of 101 characters
- **THEN** the response has a field error with the path `name`, the code `TOO_LONG` and the maximum 100

### Requirement: Field error codes
Every field error code SHALL be one of: `REQUIRED` (a required text is `""`, or a list that needs an item is `[]`), `TOO_SHORT` (not empty, but shorter than the minimum), `TOO_LONG` (longer than the maximum), `TOO_MANY` (a list holds more items than the maximum), `DUPLICATE` (a value repeats one that must be unique), `INVALID_VALUE` (a value outside its fixed list or otherwise not allowed) and `OUT_OF_RANGE` (a date outside its allowed range).

#### Scenario: Empty required text
- **WHEN** a shared household is created with the name `""`
- **THEN** the field error for the name has the code `REQUIRED`, not `TOO_SHORT`

#### Scenario: Value outside a fixed list
- **WHEN** a recipe is saved with a category key that is not in the fixed set
- **THEN** the field error for that category has the code `INVALID_VALUE`

### Requirement: Request error codes
The backend SHALL use these codes for a request it cannot accept as sent: 400 `VALIDATION_FAILED` when the body breaks a field rule, as defined in `specs/contract/domain-household/spec.md`, requirement "Field rules are checked on both sides"; 400 `MALFORMED_REQUEST` when the body cannot be read; 413 `PAYLOAD_TOO_LARGE` when the body is too large; 415 `UNSUPPORTED_MEDIA_TYPE` when a body is not sent as `application/json`.

#### Scenario: Body sent as plain text
- **WHEN** the backend receives a recipe with the content type `text/plain`
- **THEN** the request is rejected with 415 `UNSUPPORTED_MEDIA_TYPE` and nothing is stored

### Requirement: Authentication error codes
The backend SHALL use these codes, all with status 401: `UNAUTHENTICATED` when the access token is missing, invalid or expired, or its user no longer exists; `INVALID_PROVIDER_TOKEN` when the Google or Apple token sent to sign in fails verification; `INVALID_REFRESH_TOKEN` when the refresh token is unknown, expired, already rotated, or its session has ended.

#### Scenario: Expired access token
- **WHEN** a request carries an access token that expired a minute ago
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

### Requirement: Clients handle unknown codes by HTTP status
A feature MAY add error codes; adding one SHALL be an additive change. When the app receives an error code it does not know, it SHALL handle the response by its HTTP status and SHALL NOT fail.

#### Scenario: New conflict code
- **WHEN** an app built before a new 409 code existed receives it
- **THEN** the app handles it as it handles `CONFLICT`

### Requirement: Malformed requests
The backend SHALL reject with 400 `MALFORMED_REQUEST` a body that is not valid JSON, lacks a documented field, holds `null` in a field that is not nullable, or holds a value that cannot be read as its type, such as text instead of a number or a malformed UUID or date. Nothing SHALL change.

#### Scenario: Missing field
- **WHEN** the backend receives a recipe without its description field
- **THEN** the request is rejected with `MALFORMED_REQUEST` and nothing is stored

#### Scenario: Malformed UUID in the body
- **WHEN** a plan entry is created with the recipe UUID `not-a-uuid`
- **THEN** the request is rejected with `MALFORMED_REQUEST` and no entry is created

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

### Requirement: Unknown routes
The backend SHALL return 404 `ROUTE_NOT_FOUND` for a path that is not part of the API, and for a path that is part of it but does not support the request's HTTP method.

#### Scenario: Unsupported method
- **WHEN** an authenticated request uses an HTTP method that the requested path does not support
- **THEN** the response is 404 `ROUTE_NOT_FOUND`

### Requirement: Error precedence
When a request has several problems, the backend SHALL return the first that applies, in this order: 1. 429 `RATE_LIMITED`; 2. 401, except on public endpoints; 3. 404 `ROUTE_NOT_FOUND`; 4. 413 `PAYLOAD_TOO_LARGE`; 5. 415 `UNSUPPORTED_MEDIA_TYPE`; 6. 400 `MALFORMED_REQUEST`; 7. 400 `VALIDATION_FAILED`; 8. 404 `NOT_FOUND`; 9. 409.

#### Scenario: Unknown path without a token
- **WHEN** a request without an access token calls a path that does not exist
- **THEN** the response is 401 `UNAUTHENTICATED`, not 404

#### Scenario: Oversized body on an unknown path
- **WHEN** an authenticated request with a body of 300,000 bytes calls a path that does not exist
- **THEN** the response is 404 `ROUTE_NOT_FOUND`

#### Scenario: Invalid data for a missing recipe
- **WHEN** an update with a recipe name of 101 characters is sent for a recipe that does not exist
- **THEN** the response is 400 `VALIDATION_FAILED`, not 404

#### Scenario: Unreadable body for a planned day
- **WHEN** a plan entry is created for a date that already has an entry and the body is not valid JSON
- **THEN** the response is 400 `MALFORMED_REQUEST`, not 409

### Requirement: Internal errors reveal no details
An unexpected failure SHALL return 500 `INTERNAL_ERROR` with a generic `title` and `detail`. No error response SHALL contain a stack trace, exception message, SQL, file path or other internal detail.

#### Scenario: Unexpected failure
- **WHEN** the database is unreachable while a recipe is saved
- **THEN** the response is 500 `INTERNAL_ERROR` and its body names no class, query, host or file
