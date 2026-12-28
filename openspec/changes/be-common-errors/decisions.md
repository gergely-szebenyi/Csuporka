# Decisions: be-common-errors

Chunk: be-common
Confirmed by the user on 2026-12-28. D1–D9 were answered by the user; D10–D15 were chosen by the agent at the user's request (the user asked to skip the rest of the interview and take the recommended options, to be corrected later if needed).

## Summary

This is the first of four `be-common` changes. It gives the backend its JSON settings and its global error handling: Jackson writes and reads the contract's wire formats, and every error, inside or outside the controllers, comes back as the contract's problem body with the right status and error code. Security, the users and households tables and OpenAPI follow in the next three changes.

## Decisions

### D1: Splitting the chunk

- **Question**: How many OpenSpec changes does `be-common` become?
- **Decision**: Four, in this order: (1) `be-common-errors`: JSON settings and error handling; (2) users and households tables, the first migration, schema and numbering convention; (3) JWT verification, filter chain, current-user principal, a sample protected endpoint and the test helpers; (4) springdoc OpenAPI and its coverage test.
- **Alternatives**: three (OpenAPI inside the security change); two (foundations, then security with OpenAPI); one change for the whole chunk.
- **Why**: not given
- **Depends on**: none

### D2: Change name

- **Question**: What is this change called?
- **Decision**: `be-common-errors`.
- **Alternatives**: `be-common-json-errors`, `be-common-web`.
- **Why**: not given
- **Depends on**: D1

### D3: Jackson support for the contract's types

- **Question**: How does the backend's Jackson write and read `kotlin.uuid.Uuid`, `kotlin.time.Instant`, `kotlinx.datetime.LocalDate` and `kotlinx.datetime.LocalTime`?
- **Decision**: A small Jackson module bridges these four types to the contract's own kotlinx serializers (`UuidSerializer`, `InstantSerializer`, `LocalDateSerializer`, `LocalTimeSerializer`), so the strict formats exist in one place only. Everything else stays plain Jackson, as `api-conventions` D31 and `contract-serialization` D2 decided.
- **Alternatives**: hand-written Jackson serializers in the backend, kept in step by tests; Spring's kotlinx.serialization message converter for every body (would reopen D31).
- **Why**: not given
- **Depends on**: none

### D4: Error body type

- **Question**: Which class is the body of an error response?
- **Decision**: The contract's `ProblemDto` (`status`, `code`, `title`, `detail`, `fieldErrors`), returned directly. The RFC 9457 fields `type` and `instance` are not written.
- **Alternatives**: Spring's `ProblemDetail` with `code` and `fieldErrors` as properties, which leaves an untyped map in the schema.
- **Why**: not given
- **Depends on**: none

### D5: Module

- **Question**: Which module holds the error handling and the Jackson settings?
- **Decision**: Both live in `:common`, so every later business module and its own tests get them without `:app`.
- **Alternatives**: both in `:app`; exception types in `:common` and handler plus Jackson configuration in `:app`.
- **Why**: not given
- **Depends on**: none

### D6: Title and detail text

- **Question**: What do a problem's `title` and `detail` say?
- **Decision**: A fixed English `title` and a fixed English `detail` for each error code, the same for every response with that code.
- **Alternatives**: fixed title with a case-specific detail.
- **Why**: not given
- **Depends on**: D4

### D7: Calling the contract's validators

- **Question**: How does the backend run the contract's validators and turn their result into 400 `VALIDATION_FAILED`?
- **Decision**: The controller calls the validator explicitly. `:common` provides one exception that carries the field errors, and the global handler turns it into the 400 response.
- **Alternatives**: an automatic `RequestBodyAdvice` that validates every body with a registered validator.
- **Why**: not given
- **Depends on**: D5

### D8: Testing

- **Question**: How is this change tested before any real endpoint exists?
- **Decision**: A probe controller in `:app`'s test sources accepts and returns contract-shaped types. End-to-end tests start the whole app on a random port with the Testcontainers Postgres, like `HealthEndToEndTest`, and call it over real HTTP. They cover the chunk's JSON checks (whole-second timestamp ending `.000Z`, lowercase UUID, `MALFORMED_REQUEST` for a missing field, acceptance of an unknown field, category and unit keys exactly as `domain-recipe` names them, a plan date `2026-12-18`, a time of day `10:00`, a boolean property whose name starts with `is`) and the error codes this change produces.
- **Alternatives**: probe controller with MockMvc in `:common`; unit tests on the `ObjectMapper` plus a probe-controller test.
- **Why**: not given
- **Depends on**: D3, D4

### D9: Logging errors

- **Question**: What does the backend log about errors?
- **Decision**: An unexpected failure (500) is logged at `ERROR` with its stack trace, in the server log only. 4xx responses are not logged.
- **Alternatives**: 4xx at `DEBUG`; 4xx at `WARN`.
- **Why**: not given
- **Depends on**: none

### D10: Errors outside the controllers

- **Question**: How do errors that never reach a controller (an undefined path, a servlet-level failure, Spring Boot's `/error` fallback) get the problem body?
- **Decision**: Spring Boot's error fallback is replaced, so every such error is written as a `ProblemDto` with content type `application/problem+json`, never the default error JSON or an HTML page. Errors raised inside the security filter chain (401 and a 500 while the token is checked) are handled by the security change (D1, change 3).
- **Alternatives**: leave the fallback and only handle errors inside MVC.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D4

### D11: Unknown routes and methods

- **Question**: How are an undefined path and an unsupported method answered?
- **Decision**: Both get 404 `ROUTE_NOT_FOUND`, as `api-errors` requires; Spring's 405 is not used. Until the security change exists this holds for every path; afterwards only the precedence of 401 changes.
- **Alternatives**: none offered; the spec settles the codes, this records the mapping of Spring's 405.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D10

### D12: Unreadable path and query parameters

- **Question**: What does an unreadable parameter get?
- **Decision**: A path variable that cannot be converted (such as a malformed UUID) gets 404 `NOT_FOUND`; a missing or unreadable query parameter gets 400 `MALFORMED_REQUEST`, both as `api-errors` requires. The handler maps them generically now, so later endpoints get it for free.
- **Alternatives**: leave the mapping to the first chunk with such an endpoint.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D4

### D13: Content negotiation

- **Question**: What happens when a request's `Accept` header does not allow `application/problem+json`?
- **Decision**: The error is still written as `application/problem+json` with its own status; the backend never answers 406 for an error.
- **Alternatives**: none offered; the spec settles it.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D4

### D14: Bean Validation

- **Question**: Is Jakarta Bean Validation (`spring-boot-starter-validation`, `@Valid`) used for request bodies?
- **Decision**: No. Field rules come only from the contract's validators (`contract-validation`), called as D7 says.
- **Alternatives**: Bean Validation annotations on backend-only types.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D7

### D15: Documentation

- **Question**: Which documents change with this change?
- **Decision**: `backend/AGENTS.md` §3 (current state: error handling and JSON settings in `:common`) and §7 (the probe-controller tests).
- **Alternatives**: none
- **Why**: chosen by the agent at the user's request
- **Depends on**: D5, D8

## Facts

- The contract defines `ProblemDto`, `FieldErrorDto`, `ErrorCode` and `FieldErrorCode` — source: `contract/src/commonMain/kotlin/com/prekogdevs/csuporka/contract/error/`.
- Contract DTOs use `kotlin.uuid.Uuid`, `kotlin.time.Instant` and kotlinx-datetime types with the contract's own serializers; enum constant names are the wire keys — source: `contract/.../recipe/RecipeDto.kt`, `contract/.../recipe/Category.kt`, `contract-serialization` D3.
- The backend serializes with Jackson 3 (`tools.jackson`) — source: `backend/AGENTS.md` §2, `api-conventions` D31.
- Error codes, precedence, malformed-request rules and the no-internal-details rule — source: `openspec/specs/contract/api-errors/spec.md`.
- Unknown request fields are ignored; documented fields are always present — source: `openspec/specs/contract/api-conventions/spec.md`.
- `:common` already depends on the contract as an `api` dependency and has test fixtures with `PostgresTestConfig` — source: `backend/common/build.gradle.kts`, `backend/AGENTS.md` §7.

## Out of scope

- The security filter chain, 401 `UNAUTHENTICATED` and errors raised while the token is checked: `be-common`, change 3.
- Users and households tables, migrations: `be-common`, change 2.
- springdoc and the OpenAPI coverage test: `be-common`, change 4.
- `INVALID_PROVIDER_TOKEN`, `INVALID_REFRESH_TOKEN`: `be-auth`.
- Feature-specific codes (`DAY_ALREADY_PLANNED`, `PAST_DAY_READ_ONLY`, `LIMIT_REACHED`): the feature chunks.
- Not applicable: user flows, screen states, households, dates beyond the wire format, data lifecycle, Android/iOS differences, user-facing text; the contract does not change.

## Deferred

None
