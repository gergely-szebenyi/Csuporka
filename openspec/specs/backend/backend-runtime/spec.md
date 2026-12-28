# backend-runtime Specification

## Purpose

Defines how the backend runs: which profiles exist, where its database settings come from, the local development database, migrations at startup, the health endpoint and the log format.

## Requirements

### Requirement: The backend has local, staging and prod profiles

The backend SHALL offer exactly three profiles: `local` for a developer machine, `staging` and `prod` for the servers. No profile SHALL be active by default.

#### Scenario: Start without a profile
- **GIVEN** no profile is set
- **WHEN** the backend starts
- **THEN** it runs on the base configuration and no profile's settings apply

#### Scenario: Start with the local profile
- **GIVEN** the `local` profile is set
- **WHEN** the backend starts
- **THEN** the `local` settings apply

### Requirement: Server database settings come from environment variables

Outside the `local` profile, the backend SHALL read its database connection from the environment variables `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`, with no default value. When any of them is missing, the backend SHALL fail to start.

#### Scenario: Staging start with the database variables
- **GIVEN** the `staging` profile is set and `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` point at a reachable PostgreSQL
- **WHEN** the backend starts
- **THEN** it connects to that database and starts

#### Scenario: Missing database variable
- **GIVEN** the `prod` profile is set and `DB_PASSWORD` is not set
- **WHEN** the backend starts
- **THEN** it fails to start

#### Scenario: No profile and no database variables
- **GIVEN** no profile and none of the `DB_*` variables is set
- **WHEN** the backend starts
- **THEN** it fails to start instead of connecting to a local database

### Requirement: The local profile uses the local database

With the `local` profile, the backend SHALL connect to the local development database at `localhost:5432`, database `csuporka`, user `csuporka`, password `csuporka`, without any environment variable or secret file. The backend SHALL NOT read a `.env` file in any profile.

#### Scenario: Local start with no environment variables
- **GIVEN** the local development database is running and no `DB_*` variable is set
- **WHEN** the backend starts with the `local` profile
- **THEN** it connects to the local development database and starts

#### Scenario: A .env file is present
- **GIVEN** a `.env` file in `backend/` or `backend/app/` that sets `DB_URL`
- **WHEN** the backend starts with the `local` profile
- **THEN** it connects to the local development database and ignores the file

### Requirement: A local development database is provided

The repository SHALL describe a local PostgreSQL 17 database, on a glibc-based image so that Hungarian collation behaves as on Supabase (`specs/contract/domain-recipe`, "The recipe collection is ordered by name"). The developer SHALL start it with one command from `backend/`, and its data SHALL survive stopping and starting it.

#### Scenario: Starting the local database
- **GIVEN** a container runtime is running
- **WHEN** the developer runs `docker compose up -d` in `backend/`
- **THEN** a PostgreSQL 17 database `csuporka` accepts the user `csuporka` with password `csuporka` on `localhost:5432`

#### Scenario: Data survives a restart
- **GIVEN** the local database holds a row
- **WHEN** the developer stops it with `docker compose down` and starts it again with `docker compose up -d`
- **THEN** the row is still there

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

### Requirement: The health endpoint reports liveness

The backend SHALL answer `GET /actuator/health` without an access token with status 200 and exactly the body `{"status":"UP"}` while the process runs. The answer SHALL NOT depend on the database and SHALL contain no details. This defines the health check named in `specs/contract/api-conventions`, "Endpoints outside the API".

#### Scenario: Health check without a token
- **WHEN** a client calls `GET /actuator/health` without an `Authorization` header
- **THEN** the answer is 200 with the body `{"status":"UP"}` and nothing else

#### Scenario: Database down after startup
- **GIVEN** the backend has started and the database then stops answering
- **WHEN** a client calls `GET /actuator/health`
- **THEN** the answer is still 200 with the body `{"status":"UP"}`

### Requirement: No other management endpoint is exposed

Apart from `/actuator/health`, the backend SHALL expose no management endpoint over HTTP.

#### Scenario: Management index
- **WHEN** a client calls `GET /actuator`
- **THEN** the backend does not answer with a list of management endpoints

#### Scenario: Environment endpoint
- **WHEN** a client calls `GET /actuator/env`
- **THEN** the backend does not answer with its configuration

### Requirement: Server logs are JSON

With the `staging` and `prod` profiles, the backend SHALL write its console log as one JSON object per line in the Logstash format. With the `local` profile and with no profile, it SHALL write plain text lines.

#### Scenario: Log line on staging
- **GIVEN** the `staging` profile is set
- **WHEN** the backend writes a log entry at startup
- **THEN** the line is a JSON object with the fields `@timestamp`, `level`, `logger_name` and `message`

#### Scenario: Log line locally
- **GIVEN** the `local` profile is set
- **WHEN** the backend writes a log entry at startup
- **THEN** the line is plain text, not JSON

### Requirement: The log setup turns on no request or SQL parameter logging

No profile SHALL enable logging of HTTP request contents or of SQL statements with their parameters, so that the rule of `specs/contract/api-auth-tokens`, "Logs hold no tokens or personal data", holds from the start.

#### Scenario: Query at startup on prod
- **GIVEN** the `prod` profile is set
- **WHEN** the backend runs its startup queries
- **THEN** no SQL statement or bound parameter appears in the log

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
