# Tasks

## 1. Library and configuration

- [x] 1.1 Add `springdoc = "3.3.1"` and `springdoc-openapi-starter-webmvc-api` to the catalog and to `:common` and `:app`; verify `./gradlew :app:dependencies --configuration runtimeClasspath` resolves it
- [x] 1.2 Set the `springdoc` properties in `application.yaml` (off, OpenAPI 3.1, `/api/**`, no generic responses) and switch the schema on in `application-local.yaml` and the `@EndToEndTest` properties; verify the app compiles

## 2. Schema shaping in :common

- [x] 2.1 Move the public API paths to `PublicApiPaths` in `common/security`, use it in `SecurityConfig`, and add the permit rule for `/v3/api-docs`; verify `./gradlew :app:test` still passes
- [x] 2.2 Add the type mapping for the contract value types in `common/openapi`; verify `./gradlew :common:compileKotlin` passes
- [x] 2.3 Add `@ApiErrors`, the error-response `OperationCustomizer` and the `Problem` schema `OpenApiCustomizer`, with a unit test of the protected-path rule; verify `./gradlew :common:test` passes
- [x] 2.4 Add the customizer that marks every property required and fixes nullability where needed; verify by reading the generated schema in the next group's tests

## 3. Tests

- [x] 3.1 Annotate the probe endpoints with their codes (D10)
- [x] 3.2 Add `ApiSchemaEndToEndTest`: coverage both ways, the strictness walk, and the spot checks for every scenario of `specs/backend/backend-api-schema`; verify `./gradlew :app:test` passes
- [x] 3.3 Add `ApiSchemaDisabledEndToEndTest` for 404 `ROUTE_NOT_FOUND` when the schema is off; verify `./gradlew :app:test` passes

## 4. Documentation and full check

- [x] 4.1 Update `backend/AGENTS.md` §4 and §5 and mark the OpenAPI item done in `docs/breakdown/chunks/04-be-common.md`; verify the text matches the code
- [x] 4.2 Run `./gradlew build` in `backend/` and verify it passes

## Workflow follow-up

- Commit after the user approves the message and files; push only when told.
- Archive the change and sync its specs.
