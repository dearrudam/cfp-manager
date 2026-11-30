CREATE TABLE events (
    id uuid PRIMARY KEY,
    name text NOT NULL,
    description text NOT NULL,
    start_at timestamptz NOT NULL,
    end_at timestamptz NOT NULL,
    owner_id uuid NOT NULL REFERENCES users (id)
);

CREATE INDEX events_start_at_index ON events (start_at, id);
