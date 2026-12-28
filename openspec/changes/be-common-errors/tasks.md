# Tasks

## 1. Dependencies

- [x] 1.1 Add Spring Web MVC to `:common` (from the shared catalog, no version in the build file) and verify `./gradlew :common:compileKotlin` passes

## 2. JSON settings

- [x] 2.1 Add the Jackson module in `:common` that bridges `Uuid`, `Instant`, `LocalDate` and `LocalTime` to the contract's serializers, and the `JsonMapperBuilderCustomizer` with the strict reading settings (design: Jackson settings); verify the build compiles
- [x] 2.2 Add the probe controller in `:app`'s test sources with an echo endpoint for a contract-shaped body (UUID, timestamp, date, time of day, category and unit keys, an `is…` boolean, a nullable field), and end-to-end tests for every JSON check in the chunk's "Done when" plus text-for-number, `null` in a non-nullable field and an uppercase UUID in the request; verify they pass

## 3. Error handling

- [x] 3.1 Add the error-code table, `ProblemResponseWriter` and the exceptions `FieldValidationException`, `NotFoundException`, `ConflictException` in `:common`; verify the build compiles
- [x] 3.2 Add the global `@RestControllerAdvice` with the mapping in design.md and the `ERROR` log for 500s; extend the probe controller (path UUID, query date, each exception, an unexpected failure) and add end-to-end tests for `VALIDATION_FAILED` with field errors, `MALFORMED_REQUEST` (body and query), 404 `NOT_FOUND` for a malformed path UUID, 415, 409 `CONFLICT` and a specific 409 code, 500 with no internal detail and its log line, no log line for a 4xx, and `application/problem+json` for `Accept: application/json` and `Accept: text/html`; verify they pass
- [x] 3.3 Replace Spring Boot's `/error` fallback with the problem-writing `ErrorController`; add end-to-end tests for an undefined path under `/api`, `/foo` outside it and an unsupported method (all 404 `ROUTE_NOT_FOUND`, exact body with only the five contract fields), and verify `HealthEndToEndTest` still passes

## 4. Documentation and check

- [x] 4.1 Update `backend/AGENTS.md` §3 (error handling and JSON settings live in `:common`, controllers throw its exceptions and call the contract validators) and §7 (the probe controller and its end-to-end tests); verify the text matches the code
- [ ] 4.2 Run `./gradlew build` in `backend/` and verify it passes; after the push, verify the backend CI workflow is green

## Workflow follow-up

- Commit after the user approves the message and files.
- Archive the change once CI is green.
