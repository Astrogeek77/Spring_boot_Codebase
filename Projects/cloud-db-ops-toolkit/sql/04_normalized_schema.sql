
BEGIN;

CREATE SCHEMA IF NOT EXISTS sope_v2;

-- Customer master
CREATE TABLE IF NOT EXISTS sope_v2.customers (
    customer_id BIGINT GENERATED ALWAYS AS IDENTITY
        PRIMARY KEY,

    customer_name VARCHAR(150) NOT NULL,

    email VARCHAR(254) NOT NULL UNIQUE,

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP
);

-- Product master
CREATE TABLE IF NOT EXISTS sope_v2.products (
    product_id BIGINT GENERATED ALWAYS AS IDENTITY
        PRIMARY KEY,

    sku VARCHAR(30) NOT NULL UNIQUE,

    product_name VARCHAR(150) NOT NULL,

    current_price NUMERIC(12, 2) NOT NULL
        CHECK (
            current_price > 0
            AND current_price <> 'NaN'::numeric
        ),

    stock_quantity INTEGER NOT NULL
        CHECK (stock_quantity >= 0)
);

-- Order header
CREATE TABLE IF NOT EXISTS sope_v2.orders (
    order_id BIGINT GENERATED ALWAYS AS IDENTITY
        PRIMARY KEY,

    customer_id BIGINT NOT NULL
        REFERENCES sope_v2.customers(customer_id)
        ON DELETE RESTRICT,

    status VARCHAR(25) NOT NULL
        DEFAULT 'PENDING'
        CHECK (
            status IN (
                'PENDING',
                'CONFIRMED',
                'PAYMENT_FAILED',
                'PAYMENT_UNCERTAIN',
                'CANCELLED'
            )
        ),

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP
);

-- Order lines
CREATE TABLE IF NOT EXISTS sope_v2.order_items (
    order_id BIGINT NOT NULL
        REFERENCES sope_v2.orders(order_id)
        ON DELETE RESTRICT,

    line_number INTEGER NOT NULL
        CHECK (line_number > 0),

    product_id BIGINT NOT NULL
        REFERENCES sope_v2.products(product_id)
        ON DELETE RESTRICT,

    quantity INTEGER NOT NULL
        CHECK (quantity > 0),

    purchase_price NUMERIC(12, 2) NOT NULL
        CHECK (
            purchase_price >= 0
            AND purchase_price <> 'NaN'::numeric
        ),

    PRIMARY KEY (order_id, line_number)
);

COMMIT;