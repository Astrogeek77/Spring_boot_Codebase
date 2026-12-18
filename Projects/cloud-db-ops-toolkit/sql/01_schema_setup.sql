
BEGIN;

CREATE SCHEMA IF NOT EXISTS inventory;
CREATE SCHEMA IF NOT EXISTS sales;

CREATE TABLE IF NOT EXISTS inventory.products (
    product_id BIGINT GENERATED ALWAYS AS IDENTITY
        PRIMARY KEY,

    sku VARCHAR(30) NOT NULL UNIQUE,

    product_name VARCHAR(150) NOT NULL,

    price NUMERIC(12, 2) NOT NULL
        CHECK (price > 0),

    stock_quantity INTEGER NOT NULL
        CHECK (stock_quantity >= 0)
);

CREATE TABLE IF NOT EXISTS sales.orders (
    order_id BIGINT GENERATED ALWAYS AS IDENTITY
        PRIMARY KEY,

    product_id BIGINT NOT NULL
        REFERENCES inventory.products(product_id),

    quantity INTEGER NOT NULL
        CHECK (quantity > 0),

    total_amount NUMERIC(12, 2) NOT NULL
        CHECK (total_amount >= 0),

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'PROCESSING',
            'CONFIRMED',
            'CANCELLED'
        )),

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP
);

COMMIT;
