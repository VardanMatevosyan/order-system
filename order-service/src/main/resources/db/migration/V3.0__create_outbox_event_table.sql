CREATE TABLE IF NOT EXISTS orders.outbox_events (
    id                  UUID            NOT NULL    DEFAULT uuidv7(),
    aggregate_id        UUID            NOT NULL,
    aggregate_type      VARCHAR(255)    NOT NULL,
    event_type          VARCHAR(150)    NOT NULL,
    payload             TEXT            NOT NULL,
    topic_name          VARCHAR(150),
    error_reason         TEXT,
    published           BOOLEAN         NOT NULL DEFAULT FALSE,
    published_at        TIMESTAMP,
    retry_count         INT             NOT NULL,
    last_attempt_at     TIMESTAMP,
    version             BIGINT          NOT NULL DEFAULT 0,
    created_at          TIMESTAMP       NOT NULL,

    CONSTRAINT pk_outbox_events PRIMARY KEY(id)
);

CREATE INDEX IF NOT EXISTS idx_aggregate_id ON orders.outbox_events (aggregate_id);
CREATE INDEX IF NOT EXISTS idx_created_at ON orders.outbox_events (created_at);
CREATE INDEX IF NOT EXISTS idx_event_type ON orders.outbox_events (event_type);
CREATE INDEX IF NOT EXISTS idx_published_and_created_at ON orders.outbox_events (published, created_at);
