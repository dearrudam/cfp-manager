CREATE TABLE evaluations (
    id uuid PRIMARY KEY,
    proposal_id uuid NOT NULL REFERENCES proposals (id) ON DELETE CASCADE,
    evaluator_id uuid NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    score integer NOT NULL,
    CONSTRAINT evaluations_score_check CHECK (score BETWEEN 1 AND 5),
    CONSTRAINT evaluations_proposal_evaluator_unique UNIQUE (proposal_id, evaluator_id)
);
