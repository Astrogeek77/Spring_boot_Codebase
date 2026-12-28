# SOPE requirements baseline

**Status:** Proposed scope for incremental learning and implementation. These requirements describe the intended system, not features currently implemented.  
**Product:** A small e-commerce order-processing backend built first as a modular monolith.

## How to read this document

Functional requirements describe behavior the system offers (“what it does”). Non-functional requirements describe qualities and constraints on that behavior (“how well and under what conditions”). For example, “reserve stock for an order” is functional; “two simultaneous requests must not reserve the same last unit” is correctness and consistency. Quality requirements shape architecture, transactions, API contracts, and tests.

## Users and boundaries

- **Customer/API client:** manages a checkout request and can inspect their orders once customer identity/ownership is introduced.
- **Administrator:** manages catalog/inventory and operational actions once authorization exists.
- **External systems:** none in the initial baseline. Payment, notification, and fulfillment integrations remain simulations until explicitly designed.

Authentication and customer ownership are not implemented now. Later requirements must define whether this is a single-user demo or a multi-customer API before security implementation.

## Functional requirements

These are roadmap requirements, not current claims:

1. **Catalog:** create, update, retrieve, and deactivate products with stable identifiers, names, and currency-qualified prices.
2. **Inventory:** view stock, reserve requested quantities atomically, release reservations on cancellation/failure, and reject invalid or insufficient quantities.
3. **Customer:** represent customer identity and contact data; protect customer-owned order history when authentication is added.
4. **Order creation:** accept one or more product/quantity items, validate them, calculate and persist a price snapshot, and assign a stable order identifier.
5. **Pricing:** compose item totals with explicit discounts, tax, shipping, and packaging rules; define currency and rounding before implementation.
6. **Payment simulation:** select among payment strategies and return an explicit success/failure result and reference; do not process or store real card data.
7. **Lifecycle:** define allowed transitions for pending, paid/confirmed, shipped/fulfilled, cancelled, and payment-failed states. A paid state requires successful payment confirmation.
8. **Compensation:** release inventory after eligible cancellation or payment failure. Refund behavior remains simulated and must be represented as a result, not inferred from order state.
9. **History:** retrieve order detail and a customer's order history with pagination when persistence is implemented.
10. **Notifications:** publish order events and deliver simulated notifications with clearly documented in-process reliability limits.
11. **Administration:** support protected product/inventory and operational actions after roles and authorization are specified.
12. **API errors:** return stable machine-readable validation, not-found, conflict, and internal error responses without leaking implementation details.

## Non-functional requirements

- **Correctness:** business invariants must hold across normal and failure paths; test transitions and price boundaries.
- **Consistency:** inventory reservation and order state must not contradict each other. Define transaction boundaries before workflows become persistent.
- **Reliability/recoverability:** distinguish in-process events from durable messages; document what is lost on process restart.
- **Security:** validate inputs, authenticate and authorize protected operations before multi-user use, do not store payment secrets, and return safe errors.
- **Maintainability:** use package-by-feature boundaries and keep business rules out of controllers; add abstractions only where a test or real variation needs them.
- **Testability:** isolate domain rules for unit tests and verify HTTP/database behavior with appropriate integration tests.
- **Performance:** measure before optimizing; paginate history, avoid unbounded queries, and use concurrency controls that match the storage layer.
- **Observability:** use managed logs and health signals sufficient to diagnose request and workflow failures; do not log sensitive data.
- **Extensibility:** make additional pricing/payment behavior possible without widening unrelated responsibilities, while avoiding speculative plugin systems.
- **Scalability:** begin with one deployable process and a relational database; scale only after workload measurements and a clear bottleneck.

## Exercise assumptions for design discussions

These are hypothetical exercise inputs only, not observed traffic, capacity goals, or benchmark results:

- Early version: one application instance, one relational database, up to 100 concurrent API clients and roughly 10,000 orders/day.
- Order writes are more correctness-sensitive than notification delivery; history reads may eventually dominate.
- Payment, email, and warehouse calls are simulated and have no external service-level agreements.

Revisit these assumptions when designing indexes, connection pools, asynchronous delivery, caching, or service extraction. They are deliberately not acceptance claims for the current prototype.

## First workflow acceptance outline

A later implementation of checkout should prove at minimum:

- Valid order request creates an order with a stable initial state and calculated total.
- Invalid product/quantity/amount is rejected without side effects.
- Successful simulated payment is the only path to paid/confirmed.
- Failed payment leaves the order unpaid and releases any reservation already made.
- Unknown order reads return 404; invalid transitions return conflict or another documented client error.
- Duplicate checkout behavior is defined before retries are supported.
- Concurrent requests cannot reserve more stock than exists.

## Out of scope until separately justified

Real payment processing, real email, a message broker, microservices, Redis, cloud deployment, production traffic claims, and actual customer/card data. These require additional security, operational, and cost decisions.
