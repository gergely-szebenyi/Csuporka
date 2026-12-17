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
- springdoc OpenAPI schema and the test that it covers every endpoint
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

## Decisions from the breakdown
- Owns the users table and JWT verification, so auth and features are built in parallel (decided 2026-12-17)
- Custom JWT auth, not Supabase Auth; HMAC-signed access tokens (`backend/CLAUDE.md`)
- Every user belongs to exactly one household (a personal one when solo)

## Open questions for the deep-dive session
- Which module owns the users and households tables (`:common` or an identity module)
- Migration numbering and schema naming for parallel chunks
- Signing key configuration shared with `be-auth`
- Error code catalogue boundaries between `contract` and this chunk
