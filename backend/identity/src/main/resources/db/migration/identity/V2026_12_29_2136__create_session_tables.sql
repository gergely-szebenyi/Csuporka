-- Sessions and refresh tokens (be-auth). One session per signed-in device; ending it deletes the row.
CREATE TABLE identity.sessions (
    id         uuid PRIMARY KEY,
    user_id    uuid NOT NULL REFERENCES identity.users (id) ON DELETE CASCADE,
    created_at timestamptz NOT NULL,
    -- When the session's current refresh token expires; every refresh moves it.
    expires_at timestamptz NOT NULL
);

CREATE INDEX sessions_user_id_idx ON identity.sessions (user_id);
CREATE INDEX sessions_expires_at_idx ON identity.sessions (expires_at);

CREATE TABLE identity.refresh_tokens (
    -- SHA-256 of the token as lowercase hex; the token itself is never stored.
    token_hash text PRIMARY KEY CHECK (char_length(token_hash) = 64),
    session_id uuid NOT NULL REFERENCES identity.sessions (id) ON DELETE CASCADE,
    created_at timestamptz NOT NULL,
    -- NULL: the session's current token. Rotated tokens stay, so that their reuse is recognized.
    rotated_at timestamptz NULL
);

CREATE INDEX refresh_tokens_session_id_idx ON identity.refresh_tokens (session_id);
CREATE UNIQUE INDEX refresh_tokens_one_current_idx ON identity.refresh_tokens (session_id) WHERE rotated_at IS NULL;
