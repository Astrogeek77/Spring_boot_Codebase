
BEGIN;

INSERT INTO inventory.products
    (sku, product_name, price, stock_quantity)
VALUES
    ('P001', 'Laptop', 65000.00, 10),
    ('P002', 'Keyboard', 2500.00, 50),
    ('P003', 'Monitor', 15000.00, 20)
ON CONFLICT (sku) DO NOTHING;

INSERT INTO sales.orders
    (product_id, quantity, total_amount, status)
SELECT
    product_id,
    2,
    price * 2,
    'PENDING'
FROM inventory.products
WHERE sku = 'P002'
AND NOT EXISTS (
    SELECT 1 FROM sales.orders
);

INSERT INTO sales.orders
    (product_id, quantity, total_amount, status)
SELECT
    product_id,
    1,
    price,
    'CONFIRMED'
FROM inventory.products
WHERE sku = 'P003'
AND NOT EXISTS (
    SELECT 1
    FROM sales.orders o
    WHERE o.product_id = inventory.products.product_id
      AND o.status = 'CONFIRMED'
);

COMMIT;
