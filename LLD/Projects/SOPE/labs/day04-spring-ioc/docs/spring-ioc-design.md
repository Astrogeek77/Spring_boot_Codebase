# SOPE — Spring IoC and Dependency Injection

## Objective

Extend the Day 3 Java payment-processing architecture using Spring Boot-managed components, constructor injection and bean lifecycle management.

## Architecture

- Order remains an ordinary domain object.
- PaymentGateway defines the provider contract.
- CardPaymentGateway and UpiPaymentGateway are managed components.
- OrderService is a managed application service.
- Constructor injection supplies the selected payment provider.
- CommandLineRunner demonstrates application execution.

## Engineering Decisions

- Preserve domain invariants from Day 3.
- Use constructor injection for required dependencies.
- Use @Qualifier to select the payment provider.
- Keep individual order state outside singleton services.
- Use lifecycle callbacks to observe initialization and destruction.
- Separate isolated unit tests from Spring container integration tests.

## Bean Lifecycle Observations

1. Constructor execution.
2. PostConstruct initialization.
3. Application execution.
4. PreDestroy callback during context shutdown.

## Failure Scenarios

- Multiple eligible payment providers without a qualifier.
- Missing qualified dependency.
- Resolution using @Primary.
- Explicit selection using @Qualifier.

## Validation Results

- Seven business logic unit tests: Pending verification.
- Spring dependency wiring test: Pending verification.
- Spring singleton identity test: Pending verification.
- Lifecycle output: Pending verification.
- Dependency failure experiments: Pending verification.

Update these results after executing the application and tests.

## Known Limitations

- Payment providers are simulated.
- Order state is stored in memory.
- Distributed payment idempotency and reconciliation are not implemented.
- No REST API, database persistence or cloud infrastructure is configured.
- This module is an educational command-line application.

## Future Enhancements

Introduce REST controllers, PostgreSQL persistence, transaction management, concurrency controls, externalized configuration and cloud deployment in subsequent milestones.