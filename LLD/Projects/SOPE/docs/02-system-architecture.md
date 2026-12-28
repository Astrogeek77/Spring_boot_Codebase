# SOPE system architecture

**Status:** Proposed direction based on the current source audit. This is an incremental target, not a description of implemented components.

## Current architecture

The current application is a single Spring Boot MVC process. `OrderController` calls independent payment/order logic and constructs pricing decorators. `OrderService` owns an in-memory map and publishes an application event; listeners run asynchronously and print simulated work. H2/JPA auto-configuration starts, but no entity or repository participates in requests.

```mermaid
graph LR
  C[HTTP client] --> MVC[OrderController]
  MVC --> PS[PaymentService]
  PS --> P[Payment strategies]
  MVC --> OS[OrderService]
  OS --> M[(ConcurrentHashMap)]
  OS --> OP[ApplicationEventPublisher]
  OP --> L[Async print-only listeners]
  MVC --> D[Inline pricing decorators]
  MVC -. duplicate path .-> PR[PricingService]
  Boot --> DB[H2/JPA auto-configuration; unused by order flow]
```

## Phase 1 implementation update

The order remains in memory. `POST /api/orders/{id}/checkout` now invokes `PaymentService`; only an approved `PaymentResult` moves the order from `NewState` to `PaidState`. A declined result leaves it New. `POST /api/orders/{id}/next` rejects New orders and moves Paid orders to Shipped. The existing `/api/orders/checkout` endpoint remains a standalone strategy demonstration and does not modify an order. This is still a deterministic simulation, and the mutable aggregate is not safe against concurrent checkout requests.

## Recommended target: pragmatic modular monolith

Keep one deployable application and organize code primarily by business feature, with a small shared infrastructure area. Within a feature, use clear API/application/domain/persistence roles only when the behavior warrants them. This provides visible boundaries without imposing a full clean/hexagonal architecture on a small prototype.

```text
com.gautam.sope
  SopeApplication
  order/
    api/                 request/response DTOs and controller
    application/         use cases and orchestration
    domain/              Order, OrderItem, lifecycle rules
    persistence/         JPA mapping and repository adapter (Phase 3)
  payment/
    application/         payment orchestration/result
    domain/              strategy contract and payment types
    simulation/          deterministic simulated providers
  pricing/
    domain/              pricing rules and value types
    application/         pricing composition/use case
  inventory/             stock model and reservation use cases
  product/               catalog behavior
  customer/              customer behavior/ownership
  notification/          event consumers and notification simulation
  shared/
    api/                 error contract
    configuration/       executor and application configuration
```

Do not create every package or interface immediately. Introduce the persistence package when a database-backed use case is implemented. Keep framework annotations at application/API/infrastructure edges where practical; domain behavior should remain testable without starting Spring.

### Components and responsibilities

| Area | Responsibility | Dependencies |
|---|---|---|
| API/controller | HTTP mapping, DTO validation, status codes | Application use cases; no persistence details |
| Application/use case | Coordinate checkout, pricing, inventory, payment, and state changes | Domain rules and ports/adapters as real seams emerge |
| Domain | Order invariants, lifecycle, money/pricing concepts | Java types; no Spring MVC or database requirement |
| Persistence | Map and load/save aggregates and enforce durable constraints | Domain/application contracts, database driver/JPA |
| Payment simulation | Return an explicit result for a selected strategy | Payment contract; no real secrets/provider |
| Event/notification | React to committed business outcomes; current phase remains in-process | Immutable event contract and configured executor |
| Shared API/config | Common safe error representation and explicit technical configuration | Spring framework |

## Dependency rules

1. Controllers depend on application services/use cases, not repositories or entities.
2. Domain rules do not depend on controllers, Spring events, or JPA.
3. Persistence and external integrations depend inward on stable domain/application contracts.
4. Do not add an interface just to mirror every concrete class; add one when it isolates a genuine boundary, variation, or test seam.
5. Avoid cross-feature access to another feature's persistence model. Expose behavior through an application service or domain-level contract when needed.

## Request lifecycle (target after Phase 2–4)

```mermaid
sequenceDiagram
  participant Client
  participant MVC as Spring MVC
  participant Controller
  participant UseCase as Checkout use case
  participant Domain as Order/Pricing/Inventory rules
  participant Store as Repository/database
  participant Pay as Payment simulation
  participant Events as In-process event listeners
  Client->>MVC: POST /api/orders with DTO
  MVC->>Controller: route + deserialize + validate
  Controller->>UseCase: create/checkout command
  UseCase->>Domain: validate, price, reserve, create pending order
  UseCase->>Store: persist order/reservation (once persistence exists)
  UseCase->>Pay: request simulated payment
  Pay-->>UseCase: explicit success/failure result
  UseCase->>Domain: confirm paid or retain failed/pending state
  UseCase->>Store: commit state (transaction boundary to be designed)
  UseCase-->>Controller: result DTO
  Controller-->>Client: 201/200 or documented 4xx
  UseCase-->>Events: publish a post-commit event where required
  Events-->>Events: simulated notification; failures observable, not durable
```

The sequence is a target workflow. Today only controller-to-service calls, in-memory state, and an in-process event are implemented. Payment and order lifecycle are currently separate.

## Data and transaction boundaries

Phase 0 uses no order database despite H2/JPA startup. Phase 3 should decide a relational database (PostgreSQL is the roadmap preference), introduce migrations and persistent order history, and define transaction boundaries together with checkout. A single local transaction cannot atomically include a future external payment provider; because the current provider is simulated, first model the result and compensation clearly. Do not claim distributed atomicity. If external messaging later becomes necessary, evaluate an outbox only after a durable database workflow exists.

## Event flow

Current: `OrderService` publishes a mutable `OrderPlacedEvent`; Spring listeners execute in-process, asynchronously, and print messages. The event is neither durable nor a separate service boundary. Proposed near-term: immutable event data, explicit executor/error behavior, and clear transaction timing. Use a transactional event listener only once database transactions exist. A broker/outbox decision is deferred until durability requirements justify its operational cost.

## Security and deployment boundaries

There is no security filter chain today. The proposed local application remains one process, with a relational database introduced in Phase 3. Before multiple users or externally reachable deployment, define identity, ownership, roles, safe error responses, secret handling, and network boundaries. Do not store card numbers. Docker, CI, and cloud deployment are later roadmap work; no external resources are part of this architecture baseline.

## Architecture trade-offs

- **Modular monolith vs microservices:** one process keeps local transactions and debugging simple and fits the small team/learning scope. It limits independent scaling and deployment; split only when ownership, scale, or reliability boundaries demonstrate a need.
- **Package-by-feature vs package-by-layer:** feature packages keep order rules together as the domain grows; thin layered roles inside each feature preserve separation. A top-level global controller/service/repository layout is initially simpler but spreads feature changes across packages.
- **Pragmatic layering vs strict hexagonal architecture:** ports/adapters clarify real external boundaries, but creating abstractions for every class adds ceremony. Add them around database/payment/messaging boundaries when those are implemented.
- **Spring events vs broker:** application events are simple and local but not durable, replayable, or cross-process. A broker adds operations and delivery semantics; defer it.
- **State objects vs enum transition table:** State pattern is educational and can isolate complex per-state behavior. For a small persisted lifecycle, an enum and explicit transition function may be simpler. Phase 1 should compare them before choosing persistence representation.
