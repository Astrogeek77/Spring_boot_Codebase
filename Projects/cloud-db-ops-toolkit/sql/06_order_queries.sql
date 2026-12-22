
SELECT
    o.order_id,
    c.customer_name,
    i.line_number,
    p.product_name,
    i.quantity,
    i.purchase_price,
    i.quantity * i.purchase_price AS line_total
FROM sope_v2.orders o
JOIN sope_v2.customers c
    ON c.customer_id = o.customer_id
JOIN sope_v2.order_items i
    ON i.order_id = o.order_id
JOIN sope_v2.products p
    ON p.product_id = i.product_id
ORDER BY o.order_id, i.line_number;


SELECT
    o.order_id,
    c.customer_name,
    o.status,
    COALESCE(
        SUM(i.quantity * i.purchase_price), 0
    ) AS order_total
FROM sope_v2.orders o
JOIN sope_v2.customers c
    ON c.customer_id = o.customer_id
LEFT JOIN sope_v2.order_items i
    ON i.order_id = o.order_id
GROUP BY
    o.order_id,
    c.customer_name,
    o.status
ORDER BY o.order_id;


SELECT
    c.customer_id,
    c.customer_name,
    COUNT(DISTINCT o.order_id) AS confirmed_orders,
    COALESCE(
        SUM(i.quantity * i.purchase_price), 0
    ) AS total_spent
FROM sope_v2.customers c
LEFT JOIN sope_v2.orders o
    ON o.customer_id = c.customer_id
    AND o.status = 'CONFIRMED'
LEFT JOIN sope_v2.order_items i
    ON i.order_id = o.order_id
GROUP BY
    c.customer_id,
    c.customer_name
ORDER BY total_spent DESC;