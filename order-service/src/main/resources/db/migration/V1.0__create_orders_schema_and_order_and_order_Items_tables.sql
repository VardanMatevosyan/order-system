CREATE SCHEMA IF NOT EXISTS orders;

CREATE TABLE IF NOT EXISTS orders.orders
(
    id              UUID            NOT NULL    DEFAULT uuidv7(),
    user_id         UUID            NOT NULL,
    total_price     NUMERIC(19, 2),
    status          VARCHAR(100)    NOT NULL,

    -- ShippingAddress (embedded)
    country         VARCHAR(100)    NOT NULL,
    city            VARCHAR(100)    NOT NULL,
    street          VARCHAR(200)    NOT NULL,
    building_number INTEGER         NOT NULL,
    flat_number     INTEGER,
    postal_code     VARCHAR(100)    NOT NULL,

    created_at      TIMESTAMP       NOT NULL,
    updated_at      TIMESTAMP,
    version         BIGINT          NOT NULL    DEFAULT 0,

    CONSTRAINT pk_orders PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_order_id ON orders.orders (id);
CREATE INDEX IF NOT EXISTS idx_user_id ON orders.orders (user_id);
CREATE INDEX IF NOT EXISTS idx_status ON orders.orders (status);
CREATE INDEX IF NOT EXISTS idx_created_at ON orders.orders (created_at);


CREATE TABLE IF NOT EXISTS orders.order_items
(
    id         UUID             NOT NULL    DEFAULT uuidv7(),
    order_id   UUID             NOT NULL,
    product_id UUID             NOT NULL,
    quantity   INTEGER          NOT NULL,
    price      NUMERIC(19, 2)   NOT NULL,

    CONSTRAINT pk_order_items       PRIMARY KEY (id),
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id)
        REFERENCES orders.orders (id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_order_id ON orders.order_items (order_id);