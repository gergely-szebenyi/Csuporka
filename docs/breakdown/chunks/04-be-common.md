# Backend common foundation

| | |
|---|---|
| ID | `be-common` |
| Area | Backend (Spring Boot) |
| Size | M |
| Wave | 2 |
| Depends on | `contract`, `be-scaffolding` |
| Unlocks | `be-auth`, `be-recipes` |

## Goal
Cross-cutting backend foundation so the feature chunks can run in parallel: JWT verification and the current-user principal, the users and households tables, error handling per the contract error model, validation, OpenAPI schema and test helpers.

## In scope
- `:common` shared kernel of the modular monolith (`backend/CLAUDE.md`)
- Security filter chain: JWT access-token verification, public vs. protected routes
- Current-user principal with user id and current household id, available to every controller
- Users and households tables per `domain-user` and `domain-household`, with the user's household membership
- Global error handling producing the contract error model (RFC 9457 `ProblemDetail` with stable error codes, `backend/CLAUDE.md`)
- Request validation and field limits from the domain specs
- springdoc OpenAPI schema and the test that it covers every endpoint (done: `be-common-openapi`)
- Test helpers: authenticated requests as a given user, user and household fixtures
- Migration and schema convention for parallel chunks
- A sample protected endpoint to prove the pipeline

## Out of scope
- Google/Apple verification, issuing tokens, refresh, logout (`be-auth`)
- Household create/join/invite (`be-households`)
- Any domain feature endpoints

## Builds on
- `be-scaffolding`: module layout, JPA, Flyway, test setup
- `contract`: error model and error codes
- Domain specs in `openspec/specs/contract/`

## Provides
- Everything `be-auth` and `be-recipes` need to start in parallel, and the principal every later backend chunk uses

## Done when
- The sample protected endpoint rejects missing, invalid and expired tokens
- Errors match the contract error model
- The OpenAPI schema test passes
- Tests can call protected endpoints as a given user
- The backend's JSON settings produce the `api-conventions` formats; integration tests check a whole-second timestamp ending `.000Z`, a lowercase UUID, `MALFORMED_REQUEST` for a missing field, acceptance of an unknown field, a category and a unit key exactly as `domain-recipe` names them, a plan date as `2026-12-18`, a time of day as `10:00`, and a boolean property whose name starts with `is`

## Notes from `api-conventions`
- The 401 entry point writes the `api-errors` problem body with `UNAUTHENTICATED`, and field errors carry `code`/`min`/`max`, not the `spring-api-layer` skill's `errors`/`message` (`openspec/specs/contract/api-errors`)
- The access-token decoder validates expiry with zero clock skew (`JwtTimestampValidator(Duration.ZERO)`), not the `spring-security` skill's `JwtValidators.createDefault()`, which allows 60 seconds (`openspec/specs/contract/api-auth-tokens`, "Access tokens last 15 minutes")
- The filter chain protects `/api/**` (except sign-in and refresh) and permits paths outside `/api`, and the bearer token resolver ignores them, so that an undefined path gets 404 `ROUTE_NOT_FOUND` with or without a token (`openspec/specs/contract/api-errors`, "Unknown routes"). This replaces the skill's `anyRequest authenticated`, so every endpoint outside `/api` (health check, OpenAPI schema, provider callback, any actuator endpoint) needs its own explicit rule, added by the chunk that adds it (`openspec/specs/contract/api-conventions`, "Endpoints outside the API")
- Access-token verification rejects a token whose user no longer exists, and the principal's current household is read from the database on every request, never from a token claim (`openspec/specs/contract/api-auth-tokens`, "Requests act on the user's current household")

## Decisions from the breakdown
- Owns the users table and JWT verification, so auth and features are built in parallel (decided 2026-12-17)
- Custom JWT auth, not Supabase Auth; HMAC-signed access tokens (`backend/CLAUDE.md`)
- Every user belongs to exactly one household (a personal one when solo)

## Open questions for the deep-dive session
- ~~Which module owns the users and households tables (`:common` or an identity module)~~ Answered: a new `:identity` module (`be-common-users` D2)
- ~~Migration numbering and schema naming for parallel chunks~~ Answered: one schema per module named after it, timestamp versions in `db/migration/<module>/` (`be-common-users` D3, D4)
- ~~Signing key configuration shared with `be-auth`~~ Answered: `ACCESS_TOKEN_KEY` (`csuporka.security.access-token-key`), issuer and decoder both in `:common` (`be-common-security` D3, D4)
- ~~Error code catalogue boundaries between `contract` and this chunk~~ Answered: the general codes live in `openspec/specs/contract/api-errors`; feature chunks add their own
