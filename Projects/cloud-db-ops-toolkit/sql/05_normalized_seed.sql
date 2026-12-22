
BEGIN;

INSERT INTO sope_v2.customers (
    customer_name, email
)
VALUES
    ('Rahul Sharma', 'rahul@example.com'),
    ('Priya Verma', 'priya@example.com')
ON CONFLICT (email) DO NOTHING;

INSERT INTO sope_v2.products (
    sku, product_name, current_price, stock_quantity
)
VALUES
    ('P001', 'Laptop',   65000.00, 10),
    ('P002', 'Mouse',      500.00, 50),
    ('P003', 'Keyboard', 2500.00, 30)
ON CONFLICT (sku) DO NOTHING;

-- Create one synthetic order and its three lines.
WITH new_order AS (
    INSERT INTO sope_v2.orders (
        customer_id, status
    )
    SELECT customer_id, 'CONFIRMED'
    FROM sope_v2.customers
    WHERE email = 'rahul@example.com'
    RETURNING order_id
)
INSERT INTO sope_v2.order_items (
    order_id,
    line_number,
    product_id,
    quantity,
    purchase_price
)
SELECT
    o.order_id,
    items.line_number,
    p.product_id,
    items.quantity,
    p.current_price
FROM new_order o
CROSS JOIN (
    VALUES
        (1, 'P001', 1),
        (2, 'P002', 2),
        (3, 'P003', 1)
) AS items(line_number, sku, quantity)
JOIN sope_v2.products p
    ON p.sku = items.sku;

COMMIT;