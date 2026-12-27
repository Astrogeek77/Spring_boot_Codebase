# SOPE REST API — Day 11

## Objective
Expose the collection-based shopping cart through
validated HTTP endpoints.

## Architecture
Controller -> Service -> Domain Model

## Design decisions
- Constructor dependency injection.
- Separate request and response DTOs.
- Jakarta Bean Validation.
- Server-side monetary calculations.
- ProblemDetail error responses.
- ConcurrentHashMap cart registry.
- Per-cart synchronization.

## API contract
Document all five endpoints and response status codes.

## Verification
- Expected shopping cart total: INR 68500.
- Automated test target: 10/10.
- Manual HTTP checks: pending.

Replace expected results with actual results.

## Limitations
- In-memory storage.
- Single-JVM concurrency protection.
- No authentication or authorization.
- No inventory reservation.
- No distributed idempotency.
- No PostgreSQL integration.

## Future improvements
Persistent storage, transactions, security,
idempotency and observability.