## REMOVED Requirements

### Requirement: Migrations run at startup

**Reason**: Its scenario "Start with no migration yet" describes the backend before its first migration, which this change adds.
**Migration**: Replaced by "Pending migrations run at startup", which keeps the same rule with scenarios for a backend that has migrations.

## ADDED Requirements

### Requirement: Pending migrations run at startup

The backend SHALL apply every pending database migration when it starts, before it serves requests, in every profile. When the database cannot be reached at startup, the backend SHALL fail to start.

#### Scenario: Start on an empty database
- **GIVEN** an empty database
- **WHEN** the backend starts
- **THEN** it applies every migration and starts

#### Scenario: Start with every migration applied
- **GIVEN** a database on which every migration has already run
- **WHEN** the backend starts
- **THEN** it applies nothing and starts

#### Scenario: Database unreachable at startup
- **GIVEN** the configured database does not answer
- **WHEN** the backend starts
- **THEN** it fails to start

### Requirement: No table lives in the public schema

Every table the backend creates, including the migration history, SHALL live in a schema other than `public`, so that nothing the backend stores is reachable through Supabase's Data API, which serves `public`.

#### Scenario: Tables after startup
- **GIVEN** the backend has started on an empty database
- **WHEN** the database's tables are listed
- **THEN** none of them is in the `public` schema

### Requirement: The stored schema matches the backend's model at startup

The backend SHALL check at startup that the database schema matches what its code expects, and SHALL fail to start when a table or column it needs is missing or has the wrong type. It SHALL NOT create or change tables itself outside migrations.

#### Scenario: Missing column
- **GIVEN** a database where a column the backend needs is missing
- **WHEN** the backend starts
- **THEN** it fails to start and the database is unchanged
