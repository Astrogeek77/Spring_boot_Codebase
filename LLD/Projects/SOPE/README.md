# Smart Order Processing Engine (SOPE)

SOPE is a small Spring Boot learning application with separate demonstrations of payment strategies, an order state machine, pricing decorators, and asynchronous Spring application events. It is an educational prototype; orders currently live in process memory, payment providers only print simulated messages, and the event listeners do not reserve inventory or send email.

## Current examples

- **Strategy:** `PaymentService` selects a Spring-managed payment strategy by type (`CREDIT_CARD`, `PAYPAL`, or `BITCOIN`). These strategies are simulations and do not contact providers.
- **State:** an in-memory order starts New, becomes Paid only after an approved simulated payment, then can advance to Shipped. A declined payment leaves it New.
- **Decorator:** base price can be wrapped with a 10% tax and/or a fixed `5.00` packaging charge. The demo does not define currency or jurisdiction-specific tax rules.
- **Spring application events:** order creation publishes an in-process event to asynchronous listeners that print simulated email/inventory messages. They are not durable integrations.
- **Errors:** missing orders return 404, invalid payment inputs return 400, and invalid order transitions return 409. Unexpected exceptions return 500.

## Technology and environment

- Java 25 (configured in `pom.xml`; tested with OpenJDK 25.0.5.1)
- Spring Boot 4.0.1
- Maven Wrapper 3.3.4, configured to use Maven 3.9.12
- Spring MVC, Spring Data JPA, H2, JUnit 5

JPA and H2 are on the classpath, but the order store is currently an in-memory `ConcurrentHashMap`; no JPA entity or repository persists orders.

## Run locally

From the SOPE project directory:

```bash
./mvnw test
./mvnw spring-boot:run
```

The server uses `http://localhost:8080` by default. A compatible JDK must be installed; Java 25 is the version configured by this project.

## Current endpoints

| Method | Path | Behavior |
|---|---|---|
| `POST` | `/api/orders/checkout?type=CREDIT_CARD&amount=100` | Runs the payment strategy demonstration without changing an order. |
| `POST` | `/api/orders/create` | Creates a process-local order and publishes the simulated event. |
| `POST` | `/api/orders/{id}/checkout?type=CREDIT_CARD&amount=100` | Runs a payment simulation for that order; approval moves New to Paid, decline leaves it New. |
| `POST` | `/api/orders/{id}/next` | Advances a paid order to Shipped; an unpaid order receives a conflict response. |
| `GET` | `/api/orders/{id}` | Returns the plain-text state; a missing order returns the JSON 404 error body. |
| `GET` | `/api/orders/price?cost=100&tax=true&pack=true` | Applies 10% tax and a fixed 5.00 packaging amount. |

These endpoints have no authentication, customer ownership checks, or durable storage. Payment, inventory, and email remain simulations; the deterministic payment strategies currently approve valid positive amounts. Do not send real payment data.

## Tests

Run `./mvnw test`. The current suite has 2 state tests, 4 order-service tests, and 1 Spring context-load test. The latest run passed all 7 tests. This is not comprehensive API, concurrency, or persistence coverage.

## Documentation

See [`docs/README.md`](docs/README.md) for the audit, requirements, architecture, learning guide, roadmap, and tracker. The proposed requirements and architecture describe future work and must not be read as current features.
