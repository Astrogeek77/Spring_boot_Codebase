# Phase 0 learning guide: project baseline and build stability

**Difficulty:** Beginner to intermediate  
**Prerequisites:** basic Java, command line, and Git  
**Objectives:** read a Maven/Spring project, distinguish configured technology from used behavior, check compatibility, and reproduce the baseline.

## What the baseline shows

A **JDK** provides tools such as `javac` and the JVM; the **JVM** runs compiled bytecode. The POM's `java.version` controls Maven compiler configuration, while the machine's `java -version` reports the JDK used for this run. SOPE selects Java 25 and Boot 4.0.1; this environment ran Java 25.0.5.1 and the project compiled/tested successfully.

**Maven** resolves dependencies, compiles source, runs tests, and packages an artifact through lifecycle phases. `./mvnw test` uses the checked-in wrapper configuration to obtain Maven 3.9.12 and runs lifecycle steps through `test`. It does not prove production readiness; it proves the configured test suite builds and passes in this environment.

A Spring Boot **starter** groups dependencies and auto-configuration for a capability. Including JPA and H2 starts database infrastructure here, but it does not persist orders by itself: the source has no mapped order entity or repository. Always trace a dependency to actual use.

Spring Boot 4.0 supports Java 17 through 27 in its current system requirements. This validates that Java 25 is within the supported range, while the README's Java 21 / Boot 3.x statement remains inconsistent with the POM. Compatibility is distinct from choosing a stable team/project baseline.

## Current request trace

```mermaid
sequenceDiagram
  participant U as Client
  participant D as DispatcherServlet
  participant C as OrderController
  participant S as OrderService
  participant M as ConcurrentHashMap
  U->>D: POST /api/orders/create
  D->>C: route request
  C->>S: createOrder()
  S->>M: put(id, mutable Order)
  S-->>C: id
  S-->>U: plain text response
  S-)Listener: publish OrderPlacedEvent
```

Payment checkout is another request path and does not participate in this order creation/transition trace.

## How to reproduce and inspect

From the SOPE directory:

```bash
java -version
./mvnw -version
./mvnw test
./mvnw spring-boot:run
```

Set a breakpoint in `OrderController.createOrder`, step into `OrderService.createOrder`, inspect `orderDatabase`, then step over `publishEvent`. For `POST /api/orders/{id}/next`, inspect `OrderService.advanceOrderStatus` and `NewState.next`: the current code transitions without checking payment.

## Alternatives and trade-offs

- **System Maven vs Maven Wrapper:** system Maven is convenient but version may differ by machine; the wrapper pins a distribution. Use the wrapper for project instructions and CI.
- **Java 21 vs Java 25:** Java 21 is an LTS release and may be a more conservative learning baseline; Java 25 is what this project currently configures and tested. Changing it is a project decision; don't infer a defect merely from the larger version.
- **H2 vs PostgreSQL:** H2 is fast and local but differs from PostgreSQL behavior. It currently exists without persisting the domain. Choose a database when implementing persistence and test the production database behavior.

## Common mistakes

- Equating a declared dependency with an implemented feature.
- Assuming `ConcurrentHashMap` makes values thread-safe.
- Treating a context-load test as a complete integration suite.
- Saying Spring Boot 4 and Java 25 are incompatible without checking the official compatibility range.
- Running `clean` reflexively when preserving generated or user files matters.

## Interview questions

1. What does `./mvnw test` verify, and what does it not verify?
2. How does the JDK differ from the JVM?
3. What does a Spring Boot starter do?
4. Why can JPA start while orders remain in memory?
5. What is the difference between build compatibility and project baseline choice?
6. Why doesn't `ConcurrentHashMap<Long, Order>` make `Order` thread-safe?
7. What happens to this application's orders after restart?
8. Why is a passing context-load test insufficient evidence for checkout correctness?
9. What does the Maven wrapper pin?
10. Why is an in-process Spring event not a durable message?

Answer by tying each concept to the observed files and limits in `docs/00-project-audit.md`.

## Exercises and knowledge check

- Explain the checkout and order-state endpoints as two separate call graphs; identify where they should meet.
- Inspect POM dependencies and map each to an actual class/configuration or mark it unused by current order flow.
- Run `./mvnw test` and record JDK, Maven, test count, failures, and warnings without claiming coverage that was not measured.
- In a debugger, pause after reading an order's state and describe what a second concurrent request could change.

Acceptance: explain the source of truth for Java version, how to reproduce tests, why H2 is not order persistence, and one concrete bug to address in Phase 1.

## References

- [Spring Boot 4.0 system requirements](https://docs.spring.io/spring-boot/4.0/system-requirements.html)
- [Maven Wrapper](https://maven.apache.org/wrapper/)
- [Maven lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)
- [Java documentation](https://docs.oracle.com/en/java/)
