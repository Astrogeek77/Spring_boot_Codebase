# ADR 0001: Gate the paid state on a successful payment result

- **Status:** Accepted for the initial in-memory implementation
- **Date:** 2026-12-07

## Context

The original `NewState.next` transition changed an order to `PaidState` without calling a payment strategy. Payment strategy execution was exposed as a separate operation and returned no result, so the order lifecycle could not distinguish approval from failure.

## Problem

An order must not become paid unless the simulated payment operation explicitly reports approval. Invalid repeated payments should be rejected before invoking the strategy again.

## Constraints

- Keep the modular-monolith demo and existing Strategy and State examples.
- Keep payment simulated and local; do not store real payment information.
- Avoid persistence and external payment integrations in this task.

## Considered alternatives

1. Keep `void processPayment` and let `OrderService` assume success. This preserves the current interface but cannot represent failure.
2. Return an explicit `PaymentResult` from each strategy and let the order application service apply the result to the aggregate.
3. Replace State objects with a status enum and a transition table in this task.

## Selected approach

Use `PaymentResult` from each strategy. `OrderService.checkoutOrder` checks that the order accepts payment, invokes the selected strategy, and calls the domain's `confirmPayment` transition only when `approved` is true. `NewState.next` rejects a direct transition; `PaidState.next` still advances to `ShippedState`.

## Reasons

This is the smallest change that keeps the pattern demonstrations while making failure visible in the type-level contract. The domain transition remains explicit, and a rejected result leaves the state unchanged.

## Advantages

- The caller cannot infer payment success from a `void` call.
- Tests can exercise approval and decline without Spring context startup.
- Repeat checkout attempts after payment are rejected before a second strategy invocation.

## Disadvantages

- The in-memory aggregate is still mutable and not safe against concurrent checkouts; concurrency is a later phase.
- Payment simulations currently approve every valid positive amount; decline is exercised through a test strategy.
- State classes and a boolean payment capability remain a small custom state protocol.

## Consequences

- `/api/orders/{id}/checkout` coordinates payment and order state.
- `/api/orders/{id}/next` cannot mark a new order paid; it only advances after payment.
- `IllegalArgumentException` maps to HTTP 400 and invalid transitions map to HTTP 409.

## Reconsider when

- Persistence and optimistic locking are introduced.
- Payment operations become asynchronous or externally integrated.
- The order state model grows enough that an enum-based transition table is simpler to persist and maintain.
