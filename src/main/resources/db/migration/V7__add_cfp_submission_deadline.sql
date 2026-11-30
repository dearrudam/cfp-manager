ALTER TABLE cfps ADD COLUMN submission_deadline timestamptz;

UPDATE cfps SET submission_deadline = events.start_at FROM events WHERE events.id = cfps.event_id;

ALTER TABLE cfps ALTER COLUMN submission_deadline SET NOT NULL;
