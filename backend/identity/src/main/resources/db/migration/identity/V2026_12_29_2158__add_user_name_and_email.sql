-- The user's name and email address for display (be-profile). NULL: the provider gave none.
ALTER TABLE identity.users
    ADD COLUMN name  text NULL CHECK (name IS NULL OR char_length(name) BETWEEN 1 AND 100),
    ADD COLUMN email text NULL;
