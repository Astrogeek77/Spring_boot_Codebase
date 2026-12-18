# SOPE — Payment Processing Design

## Objective

Implement an extensible and testable payment-processing module using Java 17, encapsulation, SOLID principles and composition.

## Components

- Order: Maintains order identity, amount and valid state transitions.
- OrderStatus: Defines supported order states.
- PaymentResult: Represents payment provider outcomes.
- PaymentGateway: Defines the payment abstraction.
- CardPaymentGateway and UpiPaymentGateway: Simulated implementations.
- OrderService: Coordinates payment processing using constructor injection.

## Engineering Decisions

- Use BigDecimal for monetary values.
- Protect order state through encapsulation.
- Separate provider outcomes from business states.
- Depend on payment abstractions rather than concrete providers.
- Reject invalid payment attempts before invoking the gateway.
- Distinguish uncertain payment outcomes from confirmed declines.
- Use fake payment providers for deterministic tests.

## JVM Observations

The Java compiler generates bytecode. Interface method calls use runtime dispatch to select the appropriate implementation. JVM optimizations may inline frequently executed calls.

## Validation

1. Successful payment: Pending verification.
2. Declined payment: Pending verification.
3. Unknown payment outcome: Pending verification.
4. Sequential duplicate payment prevention: Pending verification.
5. Invalid amount rejection: Pending verification.
6. Provider substitution: Pending verification.
7. Invalid state transition rejection: Pending verification.

Update these results after running the tests.

## Known Limitations

- All payment providers are simulated.
- Order state is stored in memory.
- Concurrent duplicate payments are not prevented.
- Payment reconciliation is not implemented.
- Database persistence and transaction management are deferred.
- No real payment credentials or financial transactions are involved.

## Future Enhancements

Introduce Spring-managed dependency injection, database persistence, transaction management, payment idempotency and reconciliation in subsequent learning milestones.