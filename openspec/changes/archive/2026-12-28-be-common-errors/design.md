# Design

## Context

See proposal.md for the motivation. The backend has `:app` and `:common`; `:common` depends on the contract as `api` and has no web dependency yet. Every module gets `jackson-module-kotlin` (Jackson 3, `tools.jackson`) from the `csuporka.backend.spring.module` convention plugin. The only test is `HealthEndToEndTest`, which starts the whole app on a random port with `PostgresTestConfig`. The contract's DTOs use `kotlin.uuid.Uuid`, `kotlin.time.Instant` and kotlinx-datetime types with their own kotlinx serializers, and enum constant names are the wire keys.

## Goals / Non-Goals

**Goals:**
- One place that writes a problem response, usable from the MVC handler, the `/error` fallback and, later, the security entry point.
- Jackson settings strict enough that every case in `api-errors` "Malformed requests" ends as 400 `MALFORMED_REQUEST`.

**Non-Goals:**
- 401 and failures inside the security filter chain (change 3 of `be-common`, D1, D10).
- springdoc annotations for error responses (change 4).

## Decisions

### Problem writer (D4, D6, D13)

An `ErrorCode` → (status, title, detail) table lives in `:common`, one entry per code, so D6's fixed text exists once. A `ProblemResponseWriter` builds a `ProblemDto` and writes it straight to the `HttpServletResponse` with the application's `JsonMapper`, setting `application/problem+json`. Writing directly, instead of returning a `ResponseEntity`, bypasses content negotiation, so an `Accept: text/html` or `Accept: application/json` request still gets the problem body and never a 406 (D13). The security change reuses the same writer for its entry point.

### Exceptions (D7)

`:common` adds a small set of exceptions that feature code throws:
- `FieldValidationException(fieldErrors: List<FieldErrorDto>)` → 400 `VALIDATION_FAILED`; controllers call the contract validator and throw it when the list is not empty. The field errors are written as the validator returned them.
- `NotFoundException` → 404 `NOT_FOUND`.
- `ConflictException(code: ErrorCode = CONFLICT)` → 409 with the given code, so feature chunks can throw `DAY_ALREADY_PLANNED` and others without a new handler.

### Global handler (D10, D11, D12)

A `@RestControllerAdvice` in `:common` maps exceptions to codes and delegates to the writer:

| Exception | Response |
|---|---|
| `FieldValidationException` | 400 `VALIDATION_FAILED` |
| `HttpMessageNotReadableException` | 400 `MALFORMED_REQUEST` |
| `MissingServletRequestParameterException`, `MethodArgumentTypeMismatchException` on a query parameter | 400 `MALFORMED_REQUEST` |
| `MethodArgumentTypeMismatchException` on a path variable | 404 `NOT_FOUND` |
| `HttpMediaTypeNotSupportedException` | 415 `UNSUPPORTED_MEDIA_TYPE` |
| `NoHandlerFoundException`, `NoResourceFoundException`, `HttpRequestMethodNotSupportedException` | 404 `ROUTE_NOT_FOUND` |
| `NotFoundException` | 404 `NOT_FOUND` |
| `ConflictException` | 409 with its code |
| anything else | 500 `INTERNAL_ERROR`, logged at `ERROR` with the stack trace (D9) |

Spring Boot's `/error` fallback is replaced by an `ErrorController` in `:common` that reads the status the container recorded and answers with the writer: 404 and 405 → `ROUTE_NOT_FOUND`, 415 → `UNSUPPORTED_MEDIA_TYPE`, other 4xx → `MALFORMED_REQUEST`, everything else → `INTERNAL_ERROR`. No whitelabel page or default error JSON remains. `spring.mvc.problemdetails.enabled` stays off, so Spring's own `ProblemDetail` never appears.

### Jackson settings (D3, D5)

A `JacksonModule` bean in `:common` (Spring Boot registers module beans on the application `JsonMapper`) adds, for each of `Uuid`, `Instant`, `LocalDate` and `LocalTime`, a serializer and a deserializer that delegate to the contract's kotlinx serializer through `ContractJson`: writing encodes the value to its JSON string, reading decodes the string token. A `SerializationException` from the contract serializer is rethrown as a Jackson input exception, which Spring turns into `HttpMessageNotReadableException` and so `MALFORMED_REQUEST`.

A `JsonMapperBuilderCustomizer` makes reading strict where Jackson's defaults are lenient:
- scalar coercion off, so `"1"` is not read as a number and `1` not as text;
- floats are not coerced to integers;
- null for a non-nullable Kotlin parameter or collection element fails (Kotlin module strict null checks);
- unknown properties are ignored (Spring Boot's default, written out so it cannot drift).

A missing non-nullable field already fails in the Kotlin module. Enum names are read case-sensitively, as Jackson does by default.

### Validation (D14)

No `spring-boot-starter-validation`; there is no `@Valid` anywhere.

### Tests (D8)

`:app`'s test sources get a probe controller under `/api/probe` (only on the test classpath, so never in the jar) with endpoints that echo a contract-shaped body, take a UUID path variable and a date query parameter, and throw each `:common` exception and an unexpected `RuntimeException`. One end-to-end test class, configured like `HealthEndToEndTest` so it shares the cached context, calls them over real HTTP and checks status, content type, exact body and, for the 500, the log line through Spring Boot's output capture. Boolean `is…` properties are checked here too, since the Kotlin module's naming of them is the one part of Jackson's behavior the contract's serializer does not share.

## Risks / Trade-offs

- [The bridge serializers call `ContractJson` per value, a little slower than native Jackson] → only four scalar types, negligible next to the database.
- [A Jackson or Kotlin module default changes in an upgrade] → every format and strictness rule has an end-to-end assertion.
- [Writing the body directly skips Spring's message converters] → the writer uses the same `JsonMapper` bean, so the JSON settings still apply.
- [The probe controller is scanned by every `@SpringBootTest` in `:app`] → it lives under `/api/probe` and only on the test classpath; the health test is unaffected.

## Migration Plan

Nothing to migrate: no endpoint, data or configuration exists that this changes. Rollback is reverting the commit.
