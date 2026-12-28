# SOPE implementation roadmap

This order is based on the audited baseline. Scope can be refined after each phase review.

| Phase | Focus | Priority / exit evidence | Complexity |
|---|---|---|---:|
| 0 | Baseline, documentation, build stability | Audit, requirements, architecture, roadmap, accurate README, tracker; baseline wrapper tests recorded | Low |
| 1 | Domain model and core Java | Define order invariants and explicit payment result; retain justified pattern examples; unit-test transitions/pricing | Medium |
| 2 | REST API engineering | DTOs, validation, stable response/error contracts, accurate HTTP statuses, useful Postman collection | Medium |
| 3 | Persistence | Select PostgreSQL, schema/migrations, mapped model/repository, database-backed history and integration tests | High |
| 4 | Workflow and transactions | Checkout, reservation, simulated payment, confirmation/failure and compensation; transaction behavior tested | High |
| 5 | Concurrency | Reproducible race tests; atomic reservations and duplicate request semantics | High |
| 6 | Events and reliability | Explicit event timing/executor/error policy; decide if durability/outbox is justified | Medium–High |
| 7 | Security | Authentication, authorization, ownership, safe errors and configuration appropriate to scope | High |
| 8 | Test consolidation | Unit, MVC, persistence, workflow, failure, concurrency and security coverage where applicable | Medium |
| 9 | Observability | Structured logs, health/metrics and troubleshooting guide | Medium |
| 10 | Performance | Reproducible workload and measured bottleneck before optimization | Medium–High |
| 11 | Docker and CI/CD | Reproducible local environment, image, compose, automated build/test pipeline | Medium |
| 12 | Distributed design | Separate proposal/experiment only if modular monolith has stable behavior and a justified boundary | High |

## First implementation task proposed for Phase 1

**SOPE-1.1: Make the order lifecycle payment-aware.** First agree on a minimal domain contract: an order begins pending, payment returns an explicit simulated result, only success confirms/marks paid, and failure leaves it unpaid. Refactor the smallest existing set of classes and add tests for success, failure, and invalid repeated transitions. Keep storage in memory for this task; do not combine this with persistence/API redesign.

**Prerequisites:** understand current `PaymentService`, `PaymentStrategy`, `OrderService`, `Order`, and three state classes; review the State-vs-enum trade-off in `docs/02-system-architecture.md`.

**Acceptance:** no path can mark paid without a successful payment result; failed payment does not advance state; behavior has focused tests; README/doc claims match implementation; build/test result recorded. This is a proposal for review, not yet started.
