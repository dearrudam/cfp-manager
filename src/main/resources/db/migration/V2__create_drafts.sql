CREATE TABLE drafts (
    id uuid PRIMARY KEY,
    owner_id uuid NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    title varchar(255) NOT NULL,
    abstract text NOT NULL,
    level varchar(20) NOT NULL,
    duration_minutes integer NOT NULL,
    created_at timestamp with time zone NOT NULL
);

CREATE INDEX drafts_owner_created_at_idx ON drafts (owner_id, created_at DESC);
