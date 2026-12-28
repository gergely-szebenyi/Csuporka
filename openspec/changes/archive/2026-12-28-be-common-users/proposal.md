# Proposal

## Why

`be-auth` cannot create a user and `be-common`'s security change cannot load the current user and household until the users and households tables exist. The chunk also has to fix where tables and migrations live before `be-auth` and `be-recipes` add theirs in parallel. This is the second of the four `be-common` changes (`be-common-errors` D1).

## What Changes

- A new business module `:identity` owns users and households (D2), in its own Postgres schema `identity` (D3).
- The first Flyway migration creates the schema and the two tables (D5, D6): a household has a UUID, an optional name of 1–50 characters (none for a personal household) and a creation time; a user has a UUID, a provider (`GOOGLE` or `APPLE`), the provider's user ID, exactly one household and a creation time. The provider identity is unique. No email or name is stored.
- The migration convention for every module (D4): migrations in `db/migration/<module>/`, timestamp versions, each module creating its own schema, Flyway's history in schema `flyway`. No table lives in `public`.
- The backend assigns UUIDs and takes creation times from an injected `Clock`, which `:app` now provides (D7). Hibernate validates the schema at startup; open-in-view is off (D8).
- `:identity` offers `User` and `Household` domain models, `UserRepository` and `HouseholdRepository`, and their JPA adapters (D9). No endpoint, no service.
- Persistence tests against the Testcontainers Postgres check the constraints and the schema placement (D10).
- `backend/AGENTS.md` §3 and §7 and the chunk file are updated (D11).

## Capabilities

### New Capabilities
- `backend/backend-identity`: what the backend's stored users and households guarantee: one account per provider identity, exactly one household per user, the household name rule, and no personal data beyond the provider identity.

### Modified Capabilities
- `backend/backend-runtime`: "Migrations run at startup" is replaced by "Pending migrations run at startup", without the scenario for a backend that has no migration; new requirements keep every table out of the `public` schema and make the backend check its schema at startup.

### Contract requirements

Implements (storage side), from `specs/contract/domain-user`:
- "Users are identified by sign-in provider"
- "Every user belongs to exactly one household"

Implements (storage side), from `specs/contract/domain-household`:
- "Households have a backend-assigned identity"
- "Only shared households have a name" (the stored rule; the validation error comes with `be-households`)

Depends on:
- `specs/contract/api-auth-tokens`, "Logs hold no tokens or personal data" (why no email or name is stored yet)

## Impact

- New Gradle module `backend/identity` (convention plugins `csuporka.backend.spring.module` and `csuporka.backend.spring.jpa`), included in `settings.gradle.kts` and added to `:app`.
- `backend/app`: `application.yaml` (Flyway history schema, `ddl-auto: validate`, `open-in-view: false`) and a `Clock` bean.
- The first migration; every database the backend starts against gets the `flyway` and `identity` schemas.
- `backend/AGENTS.md` §3 and §7, `docs/breakdown/chunks/04-be-common.md`.
- No contract change, no endpoint.
