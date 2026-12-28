# SOPE implementation tracker

Statuses: Not started, Planned, In progress, Implemented, Verified, Reviewed, Blocked. “Verified” requires the listed checks to pass; “Reviewed” requires the user to review the phase outcome.

| ID | Phase | Task | Priority | Status | Files | Concepts | Depends on | Acceptance / checks | Documentation |
|---|---|---|---|---|---|---|---|---|---|
| SOPE-0.1 | 0 | Inspect repository, instructions, source, dependencies, tests, environment and Git status | P0 | Verified | Entire `Projects/SOPE`; enclosing Git status | Source audit, Git hygiene, Maven/JDK compatibility | None | Inventory reviewed; baseline `./mvnw test` succeeds | `docs/00-project-audit.md` |
| SOPE-0.2 | 0 | Write requirements and target architecture | P0 | Verified | `docs/01-requirements.md`, `docs/02-system-architecture.md` | Functional vs quality requirements; modular monolith | SOPE-0.1 | Documents distinguish current from target | Same |
| SOPE-0.3 | 0 | Correct README claims and setup instructions | P0 | Verified | `README.md` | Maven Wrapper, truthful API docs | SOPE-0.1 | Commands and claims match source; link and API contract checked | `README.md` |
| SOPE-0.4 | 0 | Establish roadmap and tracker | P0 | Verified | `docs/progress/roadmap.md`, this tracker | Phasing, dependency ordering | SOPE-0.1 | First task and acceptance criteria documented | `docs/progress/` |
| SOPE-0.5 | 0 | Record learning guide and Phase 0 review | P1 | Verified | `docs/learning/00-project-baseline.md` | Java/JDK/JVM, Maven, Spring Boot compatibility | SOPE-0.1 | Guide references observed project; user review pending | Learning guide |
| SOPE-0.6 | 0 | User reviews Phase 0 findings and approves next task | P0 | Reviewed | None | Phase 0 findings, proposed SOPE-1.1 | User said “continue” after the sync; treated as approval for the proposed first task | Phase 0 review recorded in conversation |
| SOPE-1.1 | 1 | Make payment result gate order transition | P1 | Verified | Order/payment services, state model, controller, tests | Invariants, Strategy, State, tests | SOPE-0.6 | `./mvnw test`: 7 passed, 0 failures/errors; diff check passed | `docs/learning/01-java-and-low-level-design.md`, ADR 0001 |
| SOPE-1.2 | 1 | Refine order, item, product, customer and pricing domain model | P1 | Planned | Domain and pricing classes/tests (to determine) | OOP, invariants, BigDecimal, State-vs-enum | SOPE-1.1 | Model scope agreed; focused domain/pricing tests pass | Phase 1 learning guide updates |
| SOPE-2.x | 2 | Establish REST DTO/validation/error contract | P1 | Planned | Controller/API tests/Postman | HTTP, DTOs, validation | SOPE-1.1 | HTTP behavior verified by MVC tests | Phase 2 docs |
| SOPE-3.x | 3 | Add persistent relational order storage | P2 | Planned | Persistence/config/migrations/tests | SQL, JPA, transactions | Phase 2 contract | Restart/history integration tests | Schema and learning docs |
| SOPE-4.x | 4 | Integrate reservation/payment/order workflow | P1 | Planned | Order/payment/inventory | Transaction, compensation | SOPE-3.x | Failure-path tests | Workflow docs |

## Baseline verification record

- Date: 2026-12-07.
- Command: `./mvnw test` from `Projects/SOPE`.
- Result: BUILD SUCCESS; 3 tests; 0 failures, errors, or skips.
- Environment: OpenJDK 25.0.5.1; Maven Wrapper 3.3.4 using Maven 3.9.12; Spring Boot 4.0.1.
- Notes: first run downloaded dependencies; context started H2 and Hibernate, found 0 repository interfaces. Mockito/JDK dynamic-agent warnings and Open EntityManager in View warning appeared.
- Git: SOPE subtree was clean before audit. Enclosing repository had extensive unrelated changes; none were altered intentionally. Local `main` was later fast-forwarded to `origin/main`; Phase 0 and Phase 1 changes remain uncommitted.

## Phase 1 task verification

- Task: SOPE-1.1, payment approval gates the Paid transition.
- Command: `./mvnw test` from `LLD/Projects/SOPE`.
- Result: BUILD SUCCESS; 7 tests, 0 failures, 0 errors, 0 skipped (2 state tests, 4 order service tests, 1 context test).
- Additional check: `git diff --check -- LLD/Projects/SOPE` passed.
- Known warning: Mockito self-attachment emitted JDK dynamic-agent warnings; tests still passed.
- Limitation: the mutable in-memory order is not safe against simultaneous payment attempts; concurrency is deferred to Phase 5.
