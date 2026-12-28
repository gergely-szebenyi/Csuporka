# Tasks

## 1. Module and configuration

- [x] 1.1 Create `backend/identity` with the `csuporka.backend.spring.module` and `csuporka.backend.spring.jpa` plugins, include it in `settings.gradle.kts` and add it to `:app`; verify `./gradlew :identity:compileKotlin` passes
- [x] 1.2 Add `ApplicationConfig` with the UTC `Clock` bean to `:app`, and set `spring.flyway.default-schema: flyway`, `spring.flyway.create-schemas: true`, `spring.jpa.hibernate.ddl-auto: validate` and `spring.jpa.open-in-view: false` in `application.yaml`; verify `./gradlew :app:test` passes and the Flyway history table is in `flyway`

## 2. Schema and persistence

- [x] 2.1 Write `V2026_12_28_1200__create_identity_tables.sql` (schema, `households`, `users`, constraints, index) as design.md describes; verify the app context starts in `./gradlew :app:test`
- [x] 2.2 Add the domain models `User` and `Household` and the interfaces `UserRepository` and `HouseholdRepository` in `identity.domain`; verify `./gradlew :identity:compileKotlin` passes
- [x] 2.3 Add the entities (with `Persistable`), Spring Data interfaces, mappers and the `JpaUserRepository` / `JpaHouseholdRepository` adapters in `identity.infra`; verify with the persistence tests in 2.4
- [x] 2.4 Add `IdentityTestApplication` and persistence tests covering every scenario of `specs/backend/backend-identity` and the "No table lives in the public schema" scenario of `specs/backend/backend-runtime`; verify `./gradlew :identity:test` passes

## 3. Documentation and full check

- [x] 3.1 Update `backend/AGENTS.md` §3 (`:identity`, schema and migration convention, `Clock` bean, JPA settings) and §7 (identity persistence tests), and mark the chunk file's module-ownership and migration-numbering questions answered; verify the text matches the code
- [x] 3.2 Run `./gradlew build` in `backend/` and verify it passes

## Workflow follow-up

- Commit after the user approves the message and files; push only when told.
- Archive the change and sync its specs.
