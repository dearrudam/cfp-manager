CREATE TABLE proposals (
    id uuid PRIMARY KEY,
    cfp_id uuid NOT NULL REFERENCES cfps (id) ON DELETE CASCADE,
    owner_id uuid NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    draft_id uuid REFERENCES drafts (id) ON DELETE SET NULL,
    title varchar(255) NOT NULL,
    abstract text NOT NULL,
    level varchar(20) NOT NULL,
    duration_minutes integer NOT NULL,
    status varchar(20) NOT NULL,
    created_at timestamptz NOT NULL,
    CONSTRAINT proposals_level_check CHECK (level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),
    CONSTRAINT proposals_status_check CHECK (status IN ('SUBMITTED', 'EVAL', 'APPROVED', 'REJECTED'))
);

CREATE INDEX proposals_owner_created_at_idx ON proposals (owner_id, created_at DESC);
CREATE INDEX proposals_cfp_status_idx ON proposals (cfp_id, status);

CREATE TABLE proposal_speakers (
    id uuid PRIMARY KEY,
    proposal_id uuid NOT NULL REFERENCES proposals (id) ON DELETE CASCADE,
    user_id uuid NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT proposal_speakers_proposal_user_unique UNIQUE (proposal_id, user_id)
);
