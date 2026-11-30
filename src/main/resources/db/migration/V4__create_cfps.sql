CREATE TABLE cfps (
    id uuid PRIMARY KEY,
    event_id uuid NOT NULL UNIQUE REFERENCES events (id) ON DELETE CASCADE,
    status varchar(20) NOT NULL,
    opened_at timestamptz,
    closed_at timestamptz,
    CONSTRAINT cfps_status_check CHECK (status IN ('CLOSED', 'OPEN'))
);

CREATE TABLE cfp_committee_members (
    id uuid PRIMARY KEY,
    cfp_id uuid NOT NULL REFERENCES cfps (id) ON DELETE CASCADE,
    user_id uuid NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT cfp_committee_members_cfp_user_unique UNIQUE (cfp_id, user_id)
);
