
BEGIN;

DO $$
DECLARE
    v_order_id BIGINT;
    v_product_id BIGINT;
    v_before NUMERIC;
    v_after NUMERIC;
BEGIN
    SELECT MIN(order_id)
    INTO v_order_id
    FROM sope_v2.orders;

    SELECT product_id
    INTO v_product_id
    FROM sope_v2.products
    WHERE sku = 'P001';

    IF v_order_id IS NULL OR v_product_id IS NULL THEN
        RAISE EXCEPTION 'Required seed data missing';
    END IF;

    -- Test 1: Duplicate customer email
    BEGIN
        INSERT INTO sope_v2.customers (
            customer_name, email
        )
        VALUES ('Duplicate', 'rahul@example.com');

        RAISE EXCEPTION 'TEST 1 FAILED';
    EXCEPTION
        WHEN unique_violation THEN
            RAISE NOTICE 'PASS 1: Duplicate email rejected';
    END;

    -- Test 2: Invalid quantity
    BEGIN
        INSERT INTO sope_v2.order_items
        VALUES (
            v_order_id, 999,
            v_product_id, -1, 100
        );

        RAISE EXCEPTION 'TEST 2 FAILED';
    EXCEPTION
        WHEN check_violation THEN
            RAISE NOTICE 'PASS 2: Invalid quantity rejected';
    END;

    -- Test 3: Missing product
    BEGIN
        INSERT INTO sope_v2.order_items
        VALUES (v_order_id, 999, -1, 1, 100);

        RAISE EXCEPTION 'TEST 3 FAILED';
    EXCEPTION
        WHEN foreign_key_violation THEN
            RAISE NOTICE 'PASS 3: Invalid product rejected';
    END;

    -- Test 4: Duplicate order line
    BEGIN
        INSERT INTO sope_v2.order_items
        VALUES (
            v_order_id, 1,
            v_product_id, 1, 100
        );

        RAISE EXCEPTION 'TEST 4 FAILED';
    EXCEPTION
        WHEN unique_violation THEN
            RAISE NOTICE 'PASS 4: Duplicate line rejected';
    END;

    -- Test 5: NULL quantity
    BEGIN
        INSERT INTO sope_v2.order_items
        VALUES (
            v_order_id, 999,
            v_product_id, NULL, 100
        );

        RAISE EXCEPTION 'TEST 5 FAILED';
    EXCEPTION
        WHEN not_null_violation THEN
            RAISE NOTICE 'PASS 5: NULL quantity rejected';
    END;

    -- Test 6: Referenced product deletion
    BEGIN
        DELETE FROM sope_v2.products
        WHERE product_id = v_product_id;

        RAISE EXCEPTION 'TEST 6 FAILED';
    EXCEPTION
        WHEN foreign_key_violation THEN
            RAISE NOTICE 'PASS 6: Referenced product protected';
    END;

    -- Test 7: Historical price preservation
    SELECT SUM(quantity * purchase_price)
    INTO v_before
    FROM sope_v2.order_items
    WHERE order_id = v_order_id;

    UPDATE sope_v2.products
    SET current_price = 75000
    WHERE product_id = v_product_id;

    SELECT SUM(quantity * purchase_price)
    INTO v_after
    FROM sope_v2.order_items
    WHERE order_id = v_order_id;

    IF v_before IS NULL
        OR v_before IS DISTINCT FROM v_after THEN
        RAISE EXCEPTION 'TEST 7 FAILED';
    END IF;

    RAISE NOTICE
        'PASS 7: Historical total preserved at %',
        v_after;

    RAISE NOTICE 'All 7 database tests passed';
END;
$$;

-- Discard all test-related data changes.
ROLLBACK;