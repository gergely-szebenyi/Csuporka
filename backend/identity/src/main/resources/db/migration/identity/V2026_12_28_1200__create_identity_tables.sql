-- Users and households (be-common-users). Every module creates its own schema; nothing lives in public.
CREATE SCHEMA identity;

CREATE TABLE identity.households (
    id         uuid PRIMARY KEY,
    -- NULL: a personal household. A shared household's name is 1-50 characters.
    name       text NULL CHECK (name IS NULL OR char_length(name) BETWEEN 1 AND 50),
    created_at timestamptz NOT NULL
);

CREATE TABLE identity.users (
    id               uuid PRIMARY KEY,
    provider         text NOT NULL CHECK (provider IN ('GOOGLE', 'APPLE')),
    provider_user_id text NOT NULL,
    household_id     uuid NOT NULL REFERENCES identity.households (id) ON DELETE RESTRICT,
    created_at       timestamptz NOT NULL,
    CONSTRAINT users_provider_identity_unique UNIQUE (provider, provider_user_id)
);

CREATE INDEX users_household_id_idx ON identity.users (household_id);
