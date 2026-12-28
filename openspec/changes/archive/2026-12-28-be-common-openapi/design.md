# Design

## Context

See proposal.md, "Why". The backend runs on Spring Boot 4.2 with Jackson 3 and the Kotlin module. The request and response types come from the KMP `contract/` build and use Kotlin value types (`kotlin.uuid.Uuid`, `kotlin.time.Instant`, `kotlinx.datetime.LocalDate` and `LocalTime`) that `:common` bridges to Jackson (`ContractValueBridge`). springdoc does not know these types and would show them as objects. Today the only controller is the test-only `ProbeController` in `:app`'s test sources. The public API paths are a private constant in `:app`'s `SecurityConfig`.

## Goals / Non-Goals

**Goals:**
- The schema rules in `backend/AGENTS.md` §4 are enforced by a test, so a feature endpoint that breaks them fails the build.
- A feature endpoint documents its specific error codes with one annotation, and nothing else.

**Non-Goals:**
- Per-field descriptions or examples in the schema.
- Request validation annotations (Bean Validation) in the schema: field limits are enforced by the contract's validation functions and documented in the domain specs.

## Decisions

**Library and wiring (D2, D3, D4, D5).** The catalog gets `springdoc = "3.3.1"` and `springdoc-openapi-starter-webmvc-api`, used by `:common` (it owns the customizers) and `:app`. In `application.yaml`: `springdoc.api-docs.enabled: false`, `springdoc.api-docs.version: openapi_3_1`, `springdoc.paths-to-match: /api/**`. `application-local.yaml` and the `@EndToEndTest` properties set `springdoc.api-docs.enabled: true`. `SecurityConfig` gets `authorize("/v3/api-docs", permitAll)` before `anyRequest`. When springdoc is off it registers no handler, so the request falls through to 404 `ROUTE_NOT_FOUND`.

**Public paths move to `:common`.** `PUBLIC_API_PATHS` becomes `PublicApiPaths.ALL` in `common/security`, used by `SecurityConfig` and the error-response customizer, so the schema and the filter chain cannot disagree about which endpoints are protected.

**Type mapping (D6).** A `@Configuration` in `common/openapi` registers, once at startup, string schemas for the contract value types through `SpringDocUtils.getConfig().replaceWithSchema(...)`: `Uuid` and `java.util.UUID` → `uuid`; `kotlin.time.Instant` → `date-time`; `LocalDate` → `date`; `LocalTime` → string with pattern `^([01][0-9]|2[0-3]):[0-5][0-9]$`. Enums and integer formats come from springdoc's defaults; the test verifies them.

**Required and nullable (D7).** A `PropertyCustomizer` or an `OpenApiCustomizer` that walks every object schema in `components.schemas` and sets `required` to the full property list. Nullability comes from springdoc's Kotlin support, which reads Kotlin nullability through `kotlin-reflect`. If it does not mark nullable properties under OpenAPI 3.1, the same customizer adds `"null"` to the type of the properties the Kotlin class declares nullable. The test decides which path is needed.

**Error responses (D8).**
- `@ApiErrors(vararg codes: ErrorCode)` in `common/openapi`, on controller methods.
- An `OperationCustomizer` gets each operation with its `HandlerMethod`. It collects the codes: the shared ones (D8) plus the annotation's codes. It groups them by status through `ErrorCatalog`, and writes one response per status. Each response refers to `#/components/schemas/Problem` under `application/problem+json`, with a description listing the codes, such as `MALFORMED_REQUEST, VALIDATION_FAILED`.
- "Has a body" means a `@RequestBody` parameter. "Has parameters" means also a `@PathVariable` or `@RequestParam` parameter. "Protected" means the path is not in `PublicApiPaths.ALL`.
- An `OpenApiCustomizer` adds the `Problem` schema, resolved from `ProblemDto` through springdoc's `ModelConverters`, so `ErrorCode`, `FieldErrorDto` and `FieldErrorCode` come with it.
- springdoc's own generic responses (`@ControllerAdvice` scanning) are switched off with `springdoc.override-with-generic-response: false`, so only these responses appear.

**The schema test (D9, D10).**
- `ApiSchemaEndToEndTest` in `:app` is an `@EndToEndTest`. It reads `/v3/api-docs` with the anonymous client and parses it with Jackson into a tree.
- The endpoint set comes from the `RequestMappingHandlerMapping` bean: every pattern starting with `/api` with each of its methods. It is compared with the schema's `paths` in both directions.
- The strictness walk is a small recursive function over the tree. It reports every offending JSON pointer at once, so a failure names all violations.
- `ApiSchemaDisabledEndToEndTest` overrides `springdoc.api-docs.enabled=false`. This is a separate cached context, which is acceptable for one class.
- The public-endpoint rule is unit-tested in `:common` with the function that decides "protected", because sign-in and refresh do not exist until `be-auth`.

**Documentation (D11).** AGENTS.md §4 gets one paragraph: the schema at `/v3/api-docs` in `local` and tests, and `@ApiErrors` for endpoint-specific codes. §5 lists it.

## Risks / Trade-offs

- [springdoc 3.3.1 with Kotlin 2.5 and Jackson 3 may misread Kotlin types] → The test checks the generated document, not the configuration. Any gap is fixed in the customizers, not by annotating contract types.
- [The schema is off on servers, so a production misconfiguration of springdoc goes unnoticed] → Nothing consumes it there; the tests run with it on.
- [Shared codes are added by rule, so an endpoint may list a code it cannot really return, such as 400 for a path variable that is always valid] → The over-listing is harmless and keeps controllers free of boilerplate.
