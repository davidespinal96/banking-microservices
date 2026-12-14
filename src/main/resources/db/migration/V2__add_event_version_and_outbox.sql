ALTER TABLE personas ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE outbox_events (
    event_id UUID PRIMARY KEY,
    routing_key VARCHAR(80) NOT NULL,
    payload TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    published_at TIMESTAMP WITH TIME ZONE,
    attempts INTEGER NOT NULL DEFAULT 0,
    last_error VARCHAR(1000)
);
CREATE INDEX ix_outbox_pending ON outbox_events(published_at, created_at);
