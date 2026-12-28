# backend-errors Specification

## Purpose

Defines what only the backend decides about error responses: the fixed developer text for each error code, the fields an error body carries, and which errors are written to the server log. When each error occurs is defined in `specs/contract/api-errors`.

## Requirements

### Requirement: Each error code has fixed developer text
The backend SHALL give every error response with the same error code the same `title` and the same `detail`, whatever caused it. The text SHALL NOT name a field, a value from the request or an internal detail.

#### Scenario: Two malformed requests
- **WHEN** one request has a body that is not valid JSON and another lacks a documented field
- **THEN** both responses are 400 `MALFORMED_REQUEST` with the same `title` and the same `detail`

#### Scenario: Validation error
- **WHEN** a request breaks a field rule
- **THEN** the field error names the field, and the `title` and `detail` are the same as for any other `VALIDATION_FAILED` response

### Requirement: Error bodies carry only the contract's problem fields
An error body SHALL hold exactly the fields `status`, `code`, `title`, `detail` and `fieldErrors`, and no other field, such as `type`, `instance`, `timestamp`, `path` or `trace`.

#### Scenario: Undefined path
- **WHEN** a request calls a path that no endpoint has
- **THEN** the response body holds exactly `status`, `code`, `title`, `detail` and `fieldErrors`

### Requirement: Unexpected failures are logged, client errors are not
The backend SHALL write every 500 `INTERNAL_ERROR` to the server log at error level, with the failure's stack trace. It SHALL NOT write a log line for a 4xx error response.

#### Scenario: Unexpected failure
- **WHEN** a request fails with an exception the backend does not expect
- **THEN** the response is 500 `INTERNAL_ERROR` and the server log has an error-level entry with the stack trace

#### Scenario: Malformed request
- **WHEN** a request is rejected with 400 `MALFORMED_REQUEST`
- **THEN** the server log has no entry for it
