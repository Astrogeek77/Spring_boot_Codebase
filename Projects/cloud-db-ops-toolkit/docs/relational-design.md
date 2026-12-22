# SOPE — Normalized Relational Database Design

## Objective

Develop a normalized PostgreSQL database supporting customers, products, order headers and multiple order items while maintaining historical pricing and referential integrity.

## Schema

The sope_v2 schema contains four tables:

- customers
- products
- orders
- order_items

The previous sales and inventory schemas are preserved.

## Design decisions

- Identity columns provide surrogate primary keys.
- Customer email and product SKU are unique business identifiers.
- Order items use a composite primary key consisting of order_id and line_number.
- Foreign keys enforce customer, order and product relationships.
- CHECK and NOT NULL constraints enforce valid quantities and prices.
- RESTRICT protects referenced records from accidental deletion.
- NUMERIC is used for monetary values.
- Purchase prices are stored independently of current catalog prices.
- Order totals are calculated from order items.

## Validation

The implementation includes seven automated SQL tests covering duplicate emails, invalid quantities, missing products, duplicate order lines, NULL quantities, referenced product deletion and historical price preservation.

Actual test results: Pending local execution.

## Engineering limitations

- Existing Day 2 records have not been migrated.
- Inventory reservation and payment processing are not integrated.
- The seed order insertion is not idempotent.
- Status constraints do not enforce legal state transitions.
- Cross-row business invariants require additional transaction logic.
- Additional foreign key indexes will be evaluated using measured query workloads.
- Historical product names, taxes, discounts and finalized invoices are outside the current scope.

## Future enhancements

- Query optimization and indexing
- Versioned database migrations
- Spring Data JPA entity mappings
- Transactional order creation
- Concurrent inventory reservation
- Payment idempotency
- PostgreSQL deployment on Amazon RDS