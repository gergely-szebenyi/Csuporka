# Decisions: be-common-users

Chunk: be-common
Confirmed by the user on 2026-12-28. All decisions were chosen by the agent at the user's request: the user asked to skip decision interviews and take the recommended options, to be corrected later if needed.

## Summary

This is the second of four `be-common` changes (`be-common-errors` D1). It adds the first business module, `:identity`, with the users and households tables, their first Flyway migration, and the persistence code later chunks build on: `be-auth` creates users with it, change 3 reads the current user and household from it on every request. It also fixes the schema and migration convention every later backend module follows.

## Decisions

### D1: Change name

- **Question**: What is this change called?
- **Decision**: `be-common-users`.
- **Alternatives**: `be-common-identity`, `be-common-database`.
- **Why**: chosen by the agent at the user's request
- **Depends on**: none

### D2: Module that owns users and households

- **Question**: Which module owns the users and households tables (chunk open question)?
- **Decision**: A new business module `:identity` (package `com.prekogdevs.csuporka.backend.identity`, with `domain` / `infra` packages, `api` and `service` once something needs them). Later identity work goes into the same module: `be-auth`'s sessions and refresh tokens, `be-households`' invites, joining and account deletion, because they all change the same user–household membership.
- **Alternatives**: the tables in `:common` (the shared kernel would own business data); separate `:users` and `:households` modules (a user's household is a foreign key across modules, which the module rule forbids).
- **Why**: chosen by the agent at the user's request
- **Depends on**: none

### D3: Schema naming

- **Question**: How are module schemas named (chunk open question)?
- **Decision**: Each module has one Postgres schema named after the module, without suffix: `identity` now, later for example `recipes`. No table lives in `public`.
- **Alternatives**: `<module>_service` as in the `spring-persistence-jpa` skill; everything in `public`.
- **Why**: chosen by the agent at the user's request. Supabase's Data API exposes the `public` schema by default, so keeping tables out of it means they are never reachable through it.
- **Depends on**: D2

### D4: Migration convention

- **Question**: Where do migrations live and how are they numbered, so parallel chunks never collide (chunk open question)?
- **Decision**: Each module keeps its migrations in `src/main/resources/db/migration/<module>/`, named `V<yyyy_MM_dd_HHmm>__<description>.sql` with the time the migration was written (UTC). Flyway's default location `classpath:db/migration` already scans those folders, so a new module adds no Flyway configuration. A module's first migration creates its own schema (`CREATE SCHEMA`). Flyway's history table lives in its own schema `flyway`, set once in `:app`'s `application.yaml`. A migration is never edited after it is committed.
- **Alternatives**: sequential `V1`, `V2` (collide between parallel chunks); listing every module's schema and location in `:app`'s configuration (every chunk edits the same file).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D3

### D5: Households table

- **Question**: What does the households table hold?
- **Decision**: `identity.households`: `id` (UUID, primary key), `name` (text, nullable; `NULL` means a personal household, otherwise 1–50 characters, enforced by a check constraint), `created_at` (`timestamptz`, not null).
- **Alternatives**: an explicit `is_personal` flag next to the name.
- **Why**: chosen by the agent at the user's request. `domain-household` ties the name to being shared, so a separate flag could contradict it.
- **Depends on**: D2

### D6: Users table

- **Question**: What does the users table hold?
- **Decision**: `identity.users`: `id` (UUID, primary key), `provider` (text, `GOOGLE` or `APPLE`, the contract's `AuthProvider` keys, enforced by a check constraint), `provider_user_id` (text, not null), `household_id` (UUID, not null, foreign key to `identity.households`, `ON DELETE RESTRICT`, indexed), `created_at` (`timestamptz`, not null). `(provider, provider_user_id)` is unique. No email, no name.
- **Alternatives**: also store email and display name now; a separate membership table (allows several households per user, which `domain-user` forbids).
- **Why**: chosen by the agent at the user's request. `domain-user` identifies an account by provider and provider user ID only; email and name are personal data no requirement needs yet, and `be-auth` can add them with its own migration if it decides to.
- **Depends on**: D2, D5

### D7: IDs and timestamps

- **Question**: Who assigns IDs and creation times?
- **Decision**: The backend assigns random UUIDs (version 4) in code before saving; the columns have no database default. `created_at` comes from an injected `java.time.Clock`; `:app` provides `Clock.systemUTC()` as a bean, which this change adds.
- **Alternatives**: `gen_random_uuid()` and `now()` as database defaults; UUID version 7.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D5, D6

### D8: JPA settings

- **Question**: Which JPA settings come with the first entities?
- **Decision**: `spring.jpa.hibernate.ddl-auto: validate` and `spring.jpa.open-in-view: false` in `:app`'s `application.yaml`, for every profile and for tests.
- **Alternatives**: leave Spring Boot's defaults.
- **Why**: chosen by the agent at the user's request
- **Depends on**: none

### D9: What the module offers

- **Question**: Which code does `:identity` offer in this change?
- **Decision**: Domain models `User` and `Household`, domain repository interfaces `UserRepository` (find by ID, find by provider and provider user ID, save) and `HouseholdRepository` (find by ID, save), and their JPA adapters with entities and mappers. No service, no endpoint and no user creation flow: `be-auth` builds sign-in on top of these, change 3 builds the principal lookup.
- **Alternatives**: also a service that creates a user with a personal household (that is `be-auth`'s registration).
- **Why**: chosen by the agent at the user's request
- **Depends on**: D2

### D10: Testing

- **Question**: How is this change tested?
- **Decision**: Persistence tests in `:identity` with the shared Testcontainers Postgres (`PostgresTestConfig`) and the real migrations: save and read back both aggregates, the unique provider identity, the household name check (`NULL`, 1, 50 ok; empty and 51 rejected), the foreign key, the provider check, and that no table is in `public`. The existing E2E tests prove the app starts with `ddl-auto: validate` against the migrated schema.
- **Alternatives**: E2E only; unit tests on the mappers.
- **Why**: chosen by the agent at the user's request
- **Depends on**: D4–D9

### D11: Documentation

- **Question**: Which documents change?
- **Decision**: `backend/AGENTS.md` §3 (current state: `:identity`, the schema and migration convention) and §7 (identity persistence tests); the chunk file's open questions for module ownership and migration numbering are marked answered.
- **Alternatives**: none
- **Why**: chosen by the agent at the user's request
- **Depends on**: D2, D4, D10

## Facts

- An account is identified by provider and provider user ID; email never identifies or links accounts — source: `openspec/specs/contract/domain-user/spec.md`.
- Every user belongs to exactly one household; a personal household has no name, a shared one has a 1–50 character name — source: `openspec/specs/contract/domain-user/spec.md`, `openspec/specs/contract/domain-household/spec.md`.
- The contract's `AuthProvider` has exactly `GOOGLE` and `APPLE` — source: `contract/src/commonMain/kotlin/com/prekogdevs/csuporka/contract/auth/AuthProvider.kt`.
- Logs hold no email, user name or household name; a UUID is allowed — source: `openspec/specs/contract/api-auth-tokens/spec.md`, "Logs hold no tokens or personal data".
- Flyway runs at startup and no migration exists yet — source: `openspec/specs/backend/backend-runtime/spec.md`, `backend/AGENTS.md` §3.
- The `csuporka.backend.spring.jpa` convention plugin adds JPA, Flyway and the PostgreSQL driver; `csuporka.backend.spring.module` adds `:common` and the test setup — source: `backend/build-logic/convention/src/main/kotlin/`.
- Modules own their schema and migrations; no cross-module foreign keys — source: `backend/AGENTS.md` §3, `spring-module-structure` skill.

## Out of scope

- JWT verification, the filter chain, the current-user principal, test helpers for authenticated requests and user/household fixtures: `be-common`, change 3.
- springdoc and the OpenAPI coverage test: `be-common`, change 4.
- Sign-in, creating a user and their personal household, sessions and refresh tokens, and whether to store email or name: `be-auth`.
- Creating shared households, invites, joining, account deletion and deleting a household with its last member: `be-households`.
- Not applicable: endpoints, error codes, screen states, dates beyond `created_at`, Android/iOS differences, user-facing text; the contract does not change.

## Deferred

None.
