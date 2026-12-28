# SOPE project audit

**Audit date:** 2026-12-07  
**Scope:** `Projects/SOPE` in the checked-out `Spring_boot_Codebase` repository. This is a static source review plus the baseline Maven test run. No application code was changed during the audit.  
**Evidence labels:** *Verified* means directly present in source/configuration or observed during the command run. *Risk* means a consequence inferred from verified code. *Not present* means not found in the complete SOPE file inventory.

## Follow-up after the Phase 0 baseline

The findings below describe the source as it stood during the audit. Phase 1 task SOPE-1.1 has since introduced an explicit `PaymentResult`, a payment-aware order transition, and tests for approval and decline. The original finding that an unpaid order could be marked paid through `next` is resolved in the current implementation; persistence, concurrency, async event reliability, security, API DTOs, and the remaining baseline limitations still apply. See `docs/learning/01-java-and-low-level-design.md` and ADR 0001 for the change.

## Executive summary

SOPE is a small Spring MVC demonstration that exposes payment selection, an in-memory order lifecycle, and decorator-based pricing. It shows useful pattern examples, constructor injection, a custom not-found response, and asynchronous Spring application events. The existing Maven wrapper test suite passes (3 tests, 0 failures) on Java 25.0.5.1 with Maven Wrapper 3.3.4 and Spring Boot 4.0.1.

The central gap is that the examples are independent demonstrations rather than one order workflow: payment does not affect an order; advancing an order marks it paid without checking a payment result; inventory and email only print messages; and the order store is process-local. JPA/H2 start at application boot but no entity or repository exists. The README describes several features as more complete than source verifies and claims a broader test suite than exists.

This is a learning prototype, not a production-ready order service. Keep the useful pattern examples while first making behavior and API contracts accurate, then integrate a minimal order workflow before adding persistence or distributed infrastructure.

## Environment and baseline

| Item | Observed |
|---|---|
| Runtime | OpenJDK 25.0.5.1 (Ubuntu build) |
| Maven | Wrapper 3.3.4; wrapper distribution Maven 3.9.12 |
| Spring Boot | Parent 4.0.1 in `pom.xml` |
| Java target | 25 in `pom.xml`; the wrapper test run used Java 25 |
| Repository state | `Projects/SOPE` had no tracked or untracked changes before audit. The enclosing checkout has extensive unrelated pre-existing changes; they were not modified. |
| Command | `./mvnw test` from `Projects/SOPE` |
| Result | BUILD SUCCESS; 3 tests run, 0 failures, 0 errors, 0 skipped. Test classes: `OrderStateTest` (2), `SopeApplicationTests` (1). |
| Runtime observations | Spring context initialized H2 and Hibernate; Spring Data reported 0 repository interfaces. Hibernate reported Open EntityManager in View enabled. Mockito/JDK dynamic-agent warnings appeared, but did not fail tests. |

The wrapper downloaded Maven dependencies during the first run. No clean build was used, so the existing `target` directory was not deliberately deleted.

## Current functionality and architecture

- `SopeApplication` starts Spring Boot and enables async method execution.
- `OrderController` exposes checkout, create, advance, status, and price endpoints under `/api/orders`.
- `PaymentService` indexes all `PaymentStrategy` beans by string type and invokes the selected strategy.
- `OrderService` stores mutable `Order` instances in a `ConcurrentHashMap` and allocates IDs with `AtomicLong`.
- `Order` delegates transitions to `NewState`, `PaidState`, and `ShippedState`.
- `PricingService` composes base price, tax, and packaging decorators. The controller separately duplicates the same construction logic.
- `OrderService` publishes `OrderPlacedEvent`; two `@Async` listeners print simulated email/inventory messages.
- `GlobalExceptionHandler` maps missing orders to 404 and all other exceptions to 500 JSON maps.
- JPA, H2, and an order-state JPA converter are present, but no persistent domain model uses them.
- Postman exports contain only blank placeholder GET requests.

```mermaid
graph TD
  Client --> Controller[OrderController]
  Controller --> PaymentService
  PaymentService --> Strategies[CreditCard / PayPal / Bitcoin strategies]
  Controller --> OrderService
  OrderService --> OrderMap[(ConcurrentHashMap in process)]
  OrderService --> Order[Mutable Order + State objects]
  OrderService --> Publisher[Spring ApplicationEventPublisher]
  Publisher --> AsyncListeners[Email and inventory simulation listeners]
  Controller --> Pricing[Inline decorators]
  Controller -. parallel implementation .-> PricingService
  SpringBoot --> H2[H2 + JPA auto-configuration; no entity/repository]
```

### Source inventory inspected

- `pom.xml:5-70`, `.mvn/wrapper/maven-wrapper.properties:1-3`, `.gitignore`
- `README.md:1-69`, `src/main/resources/application.properties:1`
- `src/main/java/com/gautam/SOPE/SopeApplication.java:7-13`
- `orderengine/controller/OrderController.java:10-73`
- `orderengine/service/OrderService.java:13-55`, `PaymentService.java:12-33`, `PricingService.java:10-29`
- `orderengine/model/Order.java:6-30`
- `orderengine/state/OrderState.java:5-8`, `NewState.java:5-16`, `PaidState.java:5-16`, `ShippedState.java:5-16`
- `orderengine/payment/PaymentStrategy.java:5-8`, `CreditCardStrategy.java:6-17`, `PayPalStrategy.java:6-17`, `BitcoinStrategy.java:7-17`
- `orderengine/pricing/PriceComponent.java:5-7`, `BasePrice.java:5-17`, `PriceDecorator.java:6-18`, `TaxDecorator.java:5-17`, `PackagingDecorator.java:5-14`
- `orderengine/event/OrderPlacedEvent.java:6-17`, `orderengine/listener/OrderEventListener.java:8-31`
- `orderengine/exception/GlobalExceptionHandler.java:12-38`, `OrderNotFoundException.java:4-7`
- `orderengine/util/OrderStateConverter.java:7-24`
- `src/test/java/com/gautam/SOPE/orderengine/model/OrderStateTest.java:9-45`, `SopeApplicationTests.java:6-11`
- `postman/collections/*.json`, `postman/globals/workspace.postman_globals.json`

## Findings and risks

| Severity | Finding and evidence | Impact / scenario |
|---|---|---|
| **Critical** | **Verified:** order transition is not gated by payment. `OrderController.nextState` calls `OrderService.advanceOrderStatus` (`OrderController.java:41-45`); that calls `order.nextState()` (`OrderService.java:41-49`); `NewState.next` unconditionally changes to `PaidState` (`NewState.java:5-10`). `PaymentService.checkout` is a separate endpoint/service flow (`PaymentService.java:24-32`). | Any client can mark an order paid by calling `POST /{id}/next`, without a successful payment result. The current payment methods are print-only simulations. |
| **High** | **Verified:** order storage is an in-memory map (`OrderService.java:16-17,26-37`); JPA converter is unused (`OrderStateConverter.java:7-24`); no entity/repository exists; Spring reported 0 repository interfaces during test startup. | Restart loses orders; running more than one process splits order state. JPA/H2 dependencies add startup/dependency complexity without persisting orders. |
| **High** | **Verified:** `ConcurrentHashMap` protects map operations, but `Order.state` is mutable and neither synchronized nor volatile (`Order.java:6-25`); status reads access it directly (`OrderService.java:51-54`). | Concurrent advance/read operations can race; thread-safe map does not make mutable values thread-safe. Two simultaneous advances can both act on stale/current state and expose inconsistent behavior. |
| **High** | **Verified:** event listeners only print text (`OrderEventListener.java:11-31`); events contain a mutable `Order` reference (`OrderPlacedEvent.java:6-17`); `@Async` has no explicit executor or error handler. Interrupted sleep prints a stack trace and does not restore interrupt status. | No actual inventory reservation or notification occurs. Async errors are not returned to the request and default executor behavior is implicit. Passing a mutable aggregate across threads can expose later mutations. |
| **High** | **Verified:** all unmatched exceptions are returned with `ex.getMessage()` (`GlobalExceptionHandler.java:28-36`); no authentication/authorization dependency or security configuration is present. | Internal implementation details may be disclosed; all API operations are unauthenticated. Appropriate for a local demo only. |
| **Medium** | **Verified:** request parameters have no bean validation or domain constraints (`OrderController.java:25-29,55-71`; pricing constructors do not validate). | Negative/null-like or extreme price values can be accepted or cause errors; callers receive inconsistent errors. |
| **Medium** | **Verified:** API success responses are plain strings and `GET /{id}` returns a string "Not Found" instead of 404 (`OrderController.java:34-49`; `OrderService.java:51-54`). Generic exception handler maps `IllegalArgumentException` to 500. | Weak HTTP contract and hard-to-consume responses; invalid payment type should be a client error, not 500. |
| **Medium** | **Verified:** pricing is duplicated in `OrderController` and `PricingService` (`OrderController.java:55-71`, `PricingService.java:12-29`). Tax and packaging values are hard-coded; `PricingService` is not injected. | Duplicate behavior can drift. Existing decorator examples do not define currency, rounding, tax basis, or configurable rules. |
| **Medium** | **Verified:** only two state unit tests and one context-load test exist; no controller/payment/pricing/event/concurrency/persistence tests. Postman collections have empty URLs and placeholder names. | Core workflow failure cases and endpoint behavior are unverified. README test description is inaccurate. |
| **Medium** | **Verified:** README says Java 21 and Spring Boot 3.x (`README.md:21-25`) but POM selects Java 25 and Spring Boot 4.0.1 (`pom.xml:5-30`). README describes “production-ready”, “clean architecture”, actual notification services, comprehensive tests, and a placeholder unrelated clone URL (`README.md:3-8,18,27-29,33-44,63-69`). | Contributors can follow invalid setup guidance and infer capabilities that do not exist. |
| **Low** | **Verified:** `System.out.println` is used for business and listener logging; stack trace is printed directly (`OrderService.java:34`, state classes, payment strategies, listeners). | Logs lack levels, structure, correlation, and managed exception handling. |
| **Low** | **Verified:** `OrderStateConverter` uses `instanceof` and falls back to `UNKNOWN` or silently converts unknown database values to `NewState` (`OrderStateConverter.java:11-24`). | A future persisted corrupt/unknown state can silently become a valid new order; converter currently has no mapped entity. |
| **Low** | **Verified:** Boot warns that Open EntityManager in View is enabled during tests. | Unneeded today; after entities reach web responses it may allow database work during response rendering. Decide and configure before persistence is introduced. |
| **Optional enhancement** | **Verified:** Postman files are empty templates. **Potential:** add OpenAPI only after response/request contracts stabilize. | Better manual API exploration and onboarding, without adding documentation that describes unstable behavior. |

### Security and privacy

No actual card data is present in source or the Postman global values file. Payment classes only log a simulated amount. There is no Spring Security or access control, so all endpoints are publicly callable in the current local application. The catch-all error response includes exception messages. Do not add real card data; keep payment explicitly simulated and avoid storing sensitive payment credentials.

### Dependency and compatibility review

- `pom.xml` uses Spring Boot 4.0.1 and Java 25; this combination built and tested in the local Java 25 environment.
- `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `spring-boot-starter-data-jpa`, H2, and the Boot 4 test starters are declared. Test dependencies are split into web/JPA/validation test starters.
- The project also declares `spring-boot-h2console`; the app currently has no H2 console-specific configuration and does not need persistence for its in-memory order workflow.
- Java 25 is not intrinsically incompatible with Spring Boot 4: the official Spring Boot 4.0 system requirements list Java 17 as minimum and support through Java 27. For this project, the real issue is README/POM mismatch and whether Java 25 is a deliberate baseline. [Spring Boot 4.0 system requirements](https://docs.spring.io/spring-boot/4.0/system-requirements.html)
- Maven 3.9.12 is above the official Boot 4 minimum of 3.6.3. [Spring Boot 4.0 system requirements](https://docs.spring.io/spring-boot/4.0/system-requirements.html)

## Strengths to preserve

- Existing examples are small enough to study.
- Payment strategies are discovered through constructor injection rather than manually instantiated in `PaymentService`.
- The state example centralizes transition behavior in state objects.
- Pricing demonstrates composition through decorators.
- Application events decouple the order service from listener classes at the type level.
- The custom not-found exception maps to 404.
- Maven Wrapper makes the Maven version reproducible.

These patterns need accurate names and tests; their presence alone does not establish production behavior.

## Prioritized recommendations

| Priority | Recommendation | Complexity | Concepts to learn first |
|---|---|---:|---|
| P0 | Make README and API descriptions truthful; remove placeholder clone/setup and inflated coverage claims. | Low | Maven Wrapper, artifact coordinates, HTTP status and response contracts |
| P1 | Define order lifecycle invariants and integrate a simulated payment result with order transitions; make bad payment type/amount a 4xx response. | Medium | Domain invariants, Strategy, State, service boundaries, exception mapping |
| P1 | Replace free-form success strings with request/response DTOs and validation; return 404 for missing reads. | Medium | REST resources, DTOs, Bean Validation, HTTP semantics |
| P1 | Remove duplicated pricing path and define amount validation, rounding, and price assumptions. | Low–Medium | BigDecimal, money representation, Decorator, unit tests |
| P1 | Add behavior-focused unit and MVC tests for payment success/failure, invalid transitions, missing order, pricing boundaries, and event behavior. | Medium | JUnit 5, MVC slice, test doubles, Arrange-Act-Assert |
| P2 | Choose deliberately between in-memory demo and persistence; if persistence is next, add a mapped order model, repository, schema migration, and restart tests. | Medium–High | JPA entity lifecycle, transactions, SQL, migrations |
| P2 | Define concurrency semantics for order updates; ensure atomic transition or use persistent versioning when moving to DB. | Medium | Java Memory Model, locking, optimistic concurrency |
| P2 | Make event execution explicit and use immutable event payloads; define listener failure and retry expectations. | Medium | Spring event timing, executor, thread boundaries, transactional events |
| P3 | Add security, operational logging/health, Docker/CI only after API/workflow shape stabilizes. | Medium–High each | Security boundaries, observability, containers, CI |

## Audit limitations

The Postman exports were inspected as files but requests were not executed. No load, race, security penetration, or deployment tests were performed. The audit records the current local checkout; the GitHub branch was not used as the source of truth. No claims about production usage or performance are made.
