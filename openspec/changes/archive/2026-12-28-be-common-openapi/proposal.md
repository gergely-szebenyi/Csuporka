# Proposal

## Why

`backend/AGENTS.md` §4 requires a strict OpenAPI schema of the API and a test that it covers every endpoint. This is the last missing piece of the `be-common` chunk. Doing it before the feature chunks means every feature endpoint is documented and checked from the start.

## What Changes

- The backend serves an OpenAPI 3.1 schema of the endpoints under `/api` at `GET /v3/api-docs`, without a token. It is served only in the `local` profile and in tests; on servers the path answers 404 `ROUTE_NOT_FOUND`.
- The contract's value types show their wire formats (`uuid`, `date-time`, `date`, an `HH:mm` pattern), enums list the contract's keys, every property is `required`, and nullable properties are nullable.
- Every error response is the contract's problem body as `application/problem+json`. The shared responses (500, 401 on protected endpoints, 400, 415) are added automatically. Codes specific to one endpoint are declared on the controller method with contract `ErrorCode`s.
- An end-to-end test checks that the schema covers exactly the endpoints under `/api` and follows the strict rules.
- springdoc-openapi 3.3.1 (`springdoc-openapi-starter-webmvc-api`, no UI) joins the version catalog.

## Capabilities

### New Capabilities
- `backend/backend-api-schema`: the published OpenAPI schema of the API: where and when it is served, what it covers, and the strictness rules it follows.

### Modified Capabilities

## Impact

- `gradle/libs.versions.toml`, `backend/common` (schema type mapping, the error-response customizer and the annotation for declaring error codes), `backend/app` (security rule, `application.yaml`, `application-local.yaml`, tests).
- The test-only probe controller declares its error codes.
- `backend/AGENTS.md` §4 and §5, `docs/breakdown/chunks/04-be-common.md`.
- No contract change, no change to existing API behavior.
