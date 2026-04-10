CREATE TABLE IF NOT EXISTS orders.idempotency_keys
(
    id               UUID           NOT NULL    DEFAULT uuidv7(),
    key              VARCHAR(255)   NOT NULL,
    aggregate_id     UUID           NOT NULL,
    request_payload  TEXT,
    response_payload TEXT,
    error_message    TEXT,
    status           VARCHAR(100)   NOT NULL,
    processed_at     TIMESTAMP,
    created_at       TIMESTAMP      NOT NULL,
    expires_at       TIMESTAMP,
    version          BIGINT         NOT NULL DEFAULT 0,

    CONSTRAINT pk_idempotency_keys PRIMARY KEY (id),
    CONSTRAINT uq_idempotency_key UNIQUE (key)
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_idempotency_key ON orders.idempotency_keys (key);
CREATE INDEX IF NOT EXISTS idx_aggregate_id ON orders.idempotency_keys (aggregate_id);
CREATE INDEX IF NOT EXISTS idx_expires_at ON orders.idempotency_keys (expires_at);