# PostgreSQL Architecture and Database Diagnostics

## Objective

Develop a local PostgreSQL environment for learning database architecture, schema management, data integrity and operational troubleshooting.

## Environment

- PostgreSQL 17
- Docker
- Database: sope_db
- Host port: 5433
- Persistent named volume: pg-learning-data

## Database Design

- inventory.products: Product master and stock information.
- sales.orders: Order records referencing inventory products.
- Primary keys, foreign keys, unique constraints and check constraints enforce data integrity.
- NUMERIC is used for exact decimal monetary values.

## Diagnostic Capabilities

- Database identity and configuration inspection.
- Database and relation storage measurement.
- Active session monitoring.
- Blocking session identification.
- Transaction statistics inspection.

## Blocking Simulation

Session A updates an order inside an open transaction. Session B attempts a conflicting update. Session C identifies the blocking relationship using pg_stat_activity and pg_blocking_pids().

The blocking condition is resolved by safely ending Session A's transaction.

## Oracle-to-PostgreSQL Observations

- PostgreSQL roles and schemas are separate concepts.
- PostgreSQL supports transactional execution of most ordinary DDL.
- Empty strings and NULL values are distinct in PostgreSQL.
- PostgreSQL system catalogs and statistics views provide operational diagnostics.

## Validation Results

- Schema creation: Pending verification.
- Synthetic data and cross-schema join: Pending verification.
- Check constraint test: Pending verification.
- Unique constraint test: Pending verification.
- Foreign key constraint test: Pending verification.
- Database health script: Pending verification.
- Blocking simulation and resolution: Pending verification.

Update these results after executing the corresponding tests.

## Limitations

This is a local educational implementation using synthetic data. It does not implement production access controls, inventory reservation, full order lifecycle management or cloud deployment.

## Cost

No AWS infrastructure is provisioned.