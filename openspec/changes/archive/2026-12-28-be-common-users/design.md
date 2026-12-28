# Design

## Context

The backend has `:app` and `:common` only, Flyway runs at startup with no migration, and Hibernate uses Spring Boot's defaults. `:common` has the shared Testcontainers setup (`PostgresTestConfig`). See proposal.md for why the tables come now.

## Goals / Non-Goals

**Goals:**
- A module layout and migration convention that `be-auth` and `be-recipes` copy without touching shared configuration.
- Persistence code that later chunks use through domain interfaces only.

**Non-Goals:**
- Any business flow on top of the repositories (sign-in, household creation, deletion).
- Optimistic locking: `domain-household` requires last write wins, so entities get no `@Version`.

## Decisions

**Module (D2, D9).** `backend/identity` applies `csuporka.backend.spring.module` and `csuporka.backend.spring.jpa`; `settings.gradle.kts` includes it and `:app` depends on it with `implementation(projects.identity)`. Packages:
- `identity.domain`: `User(id: Uuid, provider: AuthProvider, providerUserId: String, householdId: Uuid, createdAt: Instant)`, `Household(id: Uuid, name: String?, createdAt: Instant)`, `UserRepository`, `HouseholdRepository`. The provider is the contract's `AuthProvider`, so no second enum exists.
- `identity.infra`: `UserEntity` and `HouseholdEntity` with `@Table(name, schema = "identity")`, Spring Data interfaces, and `JpaUserRepository` / `JpaHouseholdRepository` adapters implementing the domain interfaces, with mappers between entity and domain model.

The user entity holds `householdId` as a plain UUID column, not a `@ManyToOne`: change 3 reads the user and then the household by ID, and a plain column avoids lazy-loading pitfalls. The foreign key still exists in the database (D6).

Domain types use `kotlin.uuid.Uuid` and `kotlin.time.Instant`, like the contract; entities use `java.util.UUID` and `java.time.Instant`, which Hibernate maps natively. The mappers convert.

**Migration (D3, D4, D5, D6).** `identity/src/main/resources/db/migration/identity/V2026_12_28_1200__create_identity_tables.sql`:
- `CREATE SCHEMA identity;`
- `households`: `id uuid primary key`, `name text null` with `check (name is null or char_length(name) between 1 and 50)`, `created_at timestamptz not null`.
- `users`: `id uuid primary key`, `provider text not null check (provider in ('GOOGLE','APPLE'))`, `provider_user_id text not null`, `household_id uuid not null references identity.households (id) on delete restrict`, `created_at timestamptz not null`, `unique (provider, provider_user_id)`, and an index on `household_id`.

`char_length` counts characters, not bytes, which matches the contract's limits on Hungarian names. `:app`'s `application.yaml` sets `spring.flyway.default-schema: flyway` and `spring.flyway.create-schemas: true`, so Flyway creates `flyway` and keeps its history there; module schemas are created by the modules' own migrations and never listed in `:app`.

**IDs and time (D7).** Adapters do not generate IDs; the caller passes a `User` or `Household` with its ID, created with `Uuid.random()` and `Instant` from the injected `Clock`. `:app` gets `ApplicationConfig` with `@Bean fun clock(): Clock = Clock.systemUTC()`. Because entities have assigned IDs, `save` would run a `SELECT` before an `INSERT` to decide between insert and update; entities implement `Persistable` with an `isNew` flag so a new row is inserted directly and a duplicate key fails instead of turning into an update.

**JPA settings (D8).** `spring.jpa.hibernate.ddl-auto: validate` and `spring.jpa.open-in-view: false` in `application.yaml`. Every existing E2E test then also proves the migration and entities agree.

**Tests (D10).** `:identity` gets a test application class (`IdentityTestApplication`, `@SpringBootApplication` with `@Import(PostgresTestConfig::class)`) and a test `application.yaml` with the same Flyway and JPA settings as `:app`. `IdentityPersistenceTest` is a non-transactional `@SpringBootTest` that truncates both tables before each test, not a `@DataJpaTest`: after a constraint failure Postgres aborts the surrounding transaction, so a test transaction could not check that the first row is unchanged. Constraint tests write through the repositories where the domain allows it (duplicate identity, missing household) and through `JdbcTemplate` where it does not (unknown provider, empty or long name, deleting a household with a member, a reused ID), and expect `DataIntegrityViolationException`. One test asserts the users table has exactly the five columns. Schema placement (nothing in `public`, history in `flyway`) is checked in `:app` by `SchemaPlacementTest`, on the app's own configuration and the shared E2E context.

## Risks / Trade-offs

- [Timestamp versions from parallel chunks could land out of order: a migration written earlier but merged later is "out of order" for Flyway] → Flyway's default `outOfOrder: false` would reject it on a database that already ran the later one. Each chunk writes its migration on the day it implements it, and chunks merge to `main` one at a time; if an out-of-order case ever happens, the later chunk renames its unmerged file to a newer timestamp.
- [`ddl-auto: validate` makes a startup fail on any entity/migration mismatch, also in production] → That is the intent; the E2E tests catch it in CI first.
- [The `identity` schema created by a migration is not known to Flyway's `clean`] → `clean` is never used; tests run on a fresh container.

## Migration Plan

No database holds data yet: staging and prod do not exist and the local compose database is empty. The first start after this change creates `flyway` and `identity`. A local database started earlier gets them on the next start too. Rollback is dropping the two schemas on a database with no real data.
