# Decisions: be-common-openapi

Chunk: be-common
Confirmed by the user on 2026-12-28. All decisions were chosen by the agent at the user's request: the user asked to skip decision interviews and take the recommended options, to be corrected later if needed.

## Summary

This is the fourth and last `be-common` change (`be-common-errors` D1). The backend publishes an OpenAPI schema of the API under `/api`, generated from the controllers and the contract types, and a test proves the schema covers every endpoint and follows the strict rules of `backend/AGENTS.md` §4: exact required and nullable fields, enums, explicit formats, no untyped payloads, and every error response documented as the contract's problem body. The schema is served only in the `local` profile and in tests.

## Decisions

### D1: Change name

- **Question**: What is this change called?
- **Decision**: `be-common-openapi`.
- **Alternatives**: `be-common-api-schema`, `be-common-springdoc`.
- **Why**: chosen by the agent at the user's request
- **Depends on**: none

### D2: Library and artifact

- **Question**: Which library generates the schema, and with or without a browser UI?
- **Decision**: springdoc-openapi 3.3.1, the artifact `springdoc-openapi-starter-webmvc-api`: the JSON schema only, no Swagger UI. The version goes into the version catalog.
- **Alternatives**: `springdoc-openapi-starter-webmvc-ui` with Swagger UI (an extra web page and static assets to secure, and no one needs it: the app uses the Kotlin contract, not the schema); the Scalar UI.
- **Why**: chosen by the agent at the user's request
- **Depends on**: none

### D3: Where and when the schema is served

- **Question**: At which path is the schema served, in which environments, and who may read it?
- **Decision**: At springdoc's default path, `GET /v3/api-docs`, as JSON, without a token. It is switched on only in the `local` profile and in tests; the base `application.yaml` switches it off, so a server answers 404 `ROUTE_NOT_FOUND` there. The security chain gets an explicit permit rule for `/v3/api-docs` (chunk note: every endpoint outside `/api` gets its own rule).
- **Alternatives**: served everywhere, also in production (shows the whole API to anyone, and nothing consumes it); served everywhere but only with a token; a path under `/api` (the schema is not part of the JSON API, `api-conventions` "Endpoints outside the API").
- **Why**: chosen by the agent at the user's request
- **Depends on**: D2

### D4: What the schema covers

- **Question**: Which endpoints appear in the schema?
- **Decision**: Exactly the endpoints under `/api`. The health check, the schema endpoint itself and Spring's `/error` stay out.
- **Alternatives**: every endpoint the app has (adds non-API endpoints the contract does not cover).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D3

### D5: OpenAPI version

- **Question**: Which OpenAPI version does the schema use?
- **Decision**: OpenAPI 3.1, set explicitly in the configuration. A nullable field is written as a type list that includes `"null"`.
- **Alternatives**: OpenAPI 3.0 with `nullable: true` (older; 3.1 matches JSON Schema).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D2

### D6: Wire types in the schema

- **Question**: How do the contract's Kotlin value types appear in the schema?
- **Decision**: Each as a string with the format of its wire form (`api-conventions`): `kotlin.uuid.Uuid` and `java.util.UUID` as `format: uuid`, `kotlin.time.Instant` as `format: date-time`, `kotlinx.datetime.LocalDate` as `format: date`, `kotlinx.datetime.LocalTime` as a string with the pattern `HH:mm` (OpenAPI has no time-of-day format). `Int` is `integer`/`int32`, `Long` is `integer`/`int64`. Enums are schema enums with exactly the contract's keys. The mapping lives in `:common`.
- **Alternatives**: annotate every DTO field (the contract build has no springdoc dependency and must not get one).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D2

### D7: Required and nullable fields

- **Question**: Which properties are `required`, and how is nullability shown?
- **Decision**: Every property of every request and response type is `required`, because every documented field is always present (`api-conventions` "Documented fields are always present"). A Kotlin nullable property is also nullable in the schema; a non-null one is not.
- **Alternatives**: only non-null properties required (would tell clients a nullable field may be missing, which the contract forbids).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D5

### D8: Documenting error responses

- **Question**: How does every endpoint document all its error responses?
- **Decision**: Every error response uses a `Problem` schema made from the contract's `ProblemDto`, with media type `application/problem+json`, and its description lists the error codes it can carry. The responses every endpoint shares are added automatically: 500 `INTERNAL_ERROR` on every endpoint; 401 `UNAUTHENTICATED` on every protected endpoint; 400 `MALFORMED_REQUEST` on endpoints with a body, path variable or query parameter; 415 `UNSUPPORTED_MEDIA_TYPE` on endpoints with a body. Codes only some endpoints return (`VALIDATION_FAILED`, `NOT_FOUND`, `CONFLICT`, the feature codes) are declared on the controller method with an annotation from `:common` that takes contract `ErrorCode`s; each code's status comes from the error catalogue, so codes sharing a status share one response. `ROUTE_NOT_FOUND` belongs to no endpoint and is not listed.
- **Alternatives**: springdoc's `@ApiResponse` annotations on every method (verbose, repeats the status and schema each time, can drift from the catalogue); only the shared responses (feature codes would be missing).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D2

### D9: The schema test

- **Question**: What does "a test asserts that the schema is generated and that it covers every endpoint" check?
- **Decision**: An end-to-end test in `:app` reads `/v3/api-docs` and checks: (a) the set of method and path pairs equals the set of handler mappings under `/api` in the running app, in both directions; (b) strictness over the whole document: no schema without a type, reference or composition, no free-form object or `additionalProperties: true`, every property required, every composition (`oneOf`/`anyOf`) has a discriminator, every operation has a success response and a 500, every 4xx and 5xx response refers to `Problem`; (c) spot checks on the probe types: each wire format, a nullable field, an enum with the contract's keys, and the error responses of a protected endpoint, a public one and one with declared codes. A separate test checks that the schema answers 404 `ROUTE_NOT_FOUND` when switched off.
- **Alternatives**: a stored snapshot of the schema compared on every build (every new endpoint means updating a large file; drift checks would not explain what is wrong).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D3, D4, D6, D7, D8

### D10: Probe endpoints

- **Question**: The only endpoints are the test-only probe endpoints. What happens to them?
- **Decision**: They are in the schema during tests and declare their codes with the new annotation (`/missing`: `NOT_FOUND`; `/conflict` and `/day-planned`: `CONFLICT`, `DAY_ALREADY_PLANNED`; `/recipes`: `VALIDATION_FAILED`). No production endpoint is added.
- **Alternatives**: a production sample endpoint just for the schema (the chunk's sample endpoint is already the test-only `/api/probe/me`).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D8, D9

### D11: Documentation

- **Question**: Which documents change?
- **Decision**: `backend/AGENTS.md` §4 says how an endpoint declares its error codes and where the schema is served; §5 "What exists" lists the schema; the chunk file marks the OpenAPI item done.
- **Alternatives**: none worth listing.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D8

### D12: Jackson version

- **Question**: swagger-core 3.0.0, which springdoc 3.3.1 uses, is built on Jackson 3.2.3 and raises the backend's Jackson from Spring Boot's 3.1.9 to 3.2.3. Keep the raise or pin Jackson back?
- **Decision**: Keep Jackson 3.2.3. Jackson 3.2 merged `KotlinFeature.NewStrictNullChecks` into `StrictNullChecks`, so `JacksonConfig` enables `StrictNullChecks`; the JSON end-to-end tests prove the strict reading is unchanged.
- **Alternatives**: pin Jackson to 3.1.9 with a strict constraint (swagger-core could fail at runtime on methods missing from 3.1); an older springdoc (none supports Spring Boot 4.2).
- **Why**: chosen by the agent at the user's request, found during implementation (2026-12-28)
- **Depends on**: D2

## Facts

- springdoc-openapi 3.3.1 is the release line for Spring Boot 4.2.x (springdoc.org compatibility table; GitHub release v3.3.1, built on Spring Boot 4.2.0). The backend uses Spring Boot 4.2.1 (`gradle/libs.versions.toml`).
- Every documented field is present in every body; `null` only where documented (`openspec/specs/contract/api-conventions/spec.md`, "Documented fields are always present").
- Error bodies hold exactly `status`, `code`, `title`, `detail` and `fieldErrors` (`openspec/specs/backend/backend-errors/spec.md`), written as `application/problem+json` (`ProblemResponseWriter`).
- Each error code's status comes from `ErrorCatalog` in `:common`.
- Paths outside `/api` are permitted by the security chain, and each one needs its own explicit rule (`docs/breakdown/chunks/04-be-common.md`, notes from `api-conventions`).
- The schema rules: `backend/AGENTS.md` §4.

## Out of scope

- Swagger UI or any other browser UI.
- Generating client code from the schema: the app uses the Kotlin contract (`docs/breakdown/OVERVIEW.md`).
- Publishing the schema as a CI artifact.
- Feature endpoints and their error codes: each feature chunk declares its own with the annotation.

## Deferred

None
