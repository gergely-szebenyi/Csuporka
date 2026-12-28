# backend-api-schema Specification

## Purpose

The backend publishes an OpenAPI schema of its JSON API, so that the API's shapes, formats and error responses are documented in one machine-readable place that tests keep accurate.

## Requirements

### Requirement: The schema is served only where switched on
The backend SHALL serve its OpenAPI 3.1 schema as JSON at `GET /v3/api-docs`, without an access token, only when the schema is switched on. It SHALL be switched on in the `local` profile and in tests and off by default. When it is off, the path SHALL answer like any undefined path.

#### Scenario: Local run
- **WHEN** the backend runs with the `local` profile and a client calls `GET /v3/api-docs` without a token
- **THEN** the response is 200 with the OpenAPI 3.1 schema as JSON

#### Scenario: Server
- **WHEN** the backend runs without the `local` profile and a client calls `GET /v3/api-docs`
- **THEN** the response is 404 with the code `ROUTE_NOT_FOUND`

### Requirement: The schema covers exactly the API
The schema SHALL list every endpoint under `/api`, each with its path and HTTP method, and SHALL list no endpoint outside `/api`.

#### Scenario: Every API endpoint is listed
- **WHEN** the schema is compared with the endpoints the running backend has under `/api`
- **THEN** both list the same path and method pairs

#### Scenario: Endpoints outside the API
- **WHEN** the schema is read
- **THEN** it lists neither the health check nor the schema endpoint itself

### Requirement: Schema types match the wire format
Each property in the schema SHALL have an explicit type. UUIDs SHALL be strings with format `uuid`, timestamps strings with format `date-time`, calendar days strings with format `date`, times of day strings with the pattern of `HH:mm`, and whole numbers integers with format `int32` or `int64`. A fixed-list value SHALL be an enum holding exactly the contract's keys. No property SHALL be untyped or a free-form object.

#### Scenario: Value types
- **WHEN** the schema of a body with a UUID, a timestamp, a calendar day, a time of day and a count is read
- **THEN** they are strings with format `uuid`, `date-time` and `date`, a string with an `HH:mm` pattern, and an integer with format `int32`

#### Scenario: Fixed-list values
- **WHEN** the schema of a property holding a recipe category is read
- **THEN** it is an enum with exactly the category keys `domain-recipe` names

#### Scenario: No untyped payload
- **WHEN** every schema in the document is checked
- **THEN** each has a type, a reference or a composition, and none allows arbitrary extra properties

### Requirement: Every property is required and nullability is exact
Every property of a request or response type SHALL be listed as required, because every documented field is always present (`specs/contract/api-conventions/spec.md`, requirement "Documented fields are always present"). A property SHALL allow `null` exactly when the contract type declares it nullable. A composition of several types SHALL name a discriminator.

#### Scenario: Nullable field
- **WHEN** the schema of a body with a nullable text field is read
- **THEN** the field is required and its type allows `null`

#### Scenario: Non-null field
- **WHEN** the schema of a non-null field is read
- **THEN** the field is required and its type does not allow `null`

### Requirement: Every error response is documented
Every endpoint in the schema SHALL document a success response and every error response it can return, each as the contract's problem body with the media type `application/problem+json`. Each error response SHALL name the error codes it can carry. Error codes only some endpoints return SHALL be documented on those endpoints, under the status the code has.

#### Scenario: Endpoint-specific codes
- **WHEN** an endpoint can return `VALIDATION_FAILED` for a request body
- **THEN** its 400 response names both `MALFORMED_REQUEST` and `VALIDATION_FAILED`

#### Scenario: Codes sharing a status
- **WHEN** an endpoint can return `CONFLICT` and `DAY_ALREADY_PLANNED`
- **THEN** it documents one 409 response that names both codes

### Requirement: Shared error responses
Every endpoint SHALL document 500 `INTERNAL_ERROR`. Every protected endpoint SHALL document 401 `UNAUTHENTICATED`; sign-in and refresh SHALL NOT. Every endpoint that reads a body, a path variable or a query parameter SHALL document 400 `MALFORMED_REQUEST`. Every endpoint that reads a body SHALL document 415 `UNSUPPORTED_MEDIA_TYPE`.

#### Scenario: Protected endpoint without input
- **WHEN** the schema of a protected endpoint without a body or parameters is read
- **THEN** it documents its success response, 401 with `UNAUTHENTICATED` and 500 with `INTERNAL_ERROR`, and no 400 or 415

#### Scenario: Endpoint with a body
- **WHEN** the schema of an endpoint that reads a body is read
- **THEN** it documents 400 with `MALFORMED_REQUEST` and 415 with `UNSUPPORTED_MEDIA_TYPE`

#### Scenario: Public endpoint
- **WHEN** the schema of sign-in or refresh is read
- **THEN** it does not document 401 `UNAUTHENTICATED`
