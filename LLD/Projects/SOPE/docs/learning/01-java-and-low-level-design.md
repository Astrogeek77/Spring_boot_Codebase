# Phase 1 learning guide: domain state and payment strategy

**Difficulty:** Intermediate  
**Prerequisites:** Phase 0 baseline guide, Java interfaces/classes, basic JUnit 5  
**Learning objectives:** model a business invariant, return outcomes from interchangeable strategies, separate payment from lifecycle progression, and test success and failure without starting Spring.

## A. What it is

A **business invariant** is a rule that must remain true in every valid system state. Here the rule is: an order is Paid only after an approved payment result. A method returning `void` tells the caller that an operation ended, but not whether it succeeded. `PaymentResult` makes approval or decline explicit.

The **Strategy pattern** puts interchangeable algorithms behind one interface. SOPE uses `PaymentStrategy` for payment method selection. The **State pattern** delegates lifecycle behavior to the current state object. New, Paid, and Shipped each define what transitions they allow.

## B. Why it exists

Before Phase 1, `NewState.next` unconditionally made an order paid while `PaymentService.checkout` ran separately. A caller could advance order state without ever attempting payment. Connecting the result to the state transition puts the invariant in the order service/domain boundary.

A simpler enum transition function could also enforce the rule. State objects remain useful here as an educational example because behavior is intentionally represented by separate state classes. Reconsider that choice if the state count stays small and persistence makes the class-per-state approach cumbersome.

## C. Hypothetical engineering use case

In an online store, a payment adapter may return approved, declined, or unavailable. Only approval confirms payment. A declined result leaves the order pending; a technical exception should be surfaced and handled separately. This local simulation demonstrates the contract but does not model timeouts, authorization capture, refunds, or external provider consistency.

## D. Implementation in SOPE

- `payment/PaymentStrategy.java` now returns `PaymentResult`.
- `payment/PaymentResult.java` is an immutable record with `approved` and a message.
- The three built-in strategies explicitly return an approved simulation for valid amounts.
- `PaymentService.checkout` validates a positive amount, selects the strategy, and returns its result.
- `OrderState` exposes payment capability and returns a next-state value. `NewState` accepts payment and only returns `PaidState` for an approved result; other states reject payment by default.
- `OrderService.checkoutOrder` rejects orders that are not awaiting payment before calling the strategy. Approval is passed to `Order.confirmPayment`; decline leaves New unchanged.
- `NewState.next` now throws; `PaidState.next` moves the order to Shipped.
- `GlobalExceptionHandler` maps invalid input to 400 and invalid transitions to 409.
- `OrderServiceTest` injects a deterministic test strategy and a mocked event publisher; it verifies approved, declined, repeat, and invalid-amount behavior without booting Spring.

```mermaid
sequenceDiagram
  participant Client
  participant Controller
  participant Orders as OrderService
  participant Payment as PaymentService/Strategy
  participant Order as Order + State
  Client->>Controller: POST /api/orders/{id}/checkout
  Controller->>Orders: checkoutOrder(id, type, amount)
  Orders->>Order: acceptsPayment?
  alt order is not awaiting payment
    Orders-->>Controller: IllegalStateException
    Controller-->>Client: 409 Conflict
  else awaiting payment
    Orders->>Payment: checkout(type, amount)
    Payment-->>Orders: PaymentResult
    alt approved
      Orders->>Order: confirmPayment(result)
      Order->>Order: NewState validates and returns PaidState
    else declined
      Note over Order: remains NewState
    end
    Orders-->>Controller: result message
  end
```

## E. Under the hood

Spring injects all `PaymentStrategy` beans into `PaymentService` as a list. The service indexes them by `getPaymentType`, so runtime selection is a map lookup followed by interface dispatch. The order service invokes the strategy synchronously in the request thread. A real provider call could fail or time out; this demo currently has deterministic in-process strategies.

The state is a mutable reference inside an in-memory `Order`. The guard prevents ordinary repeated payment calls sequentially, but two concurrent requests can both observe New before either changes it. `ConcurrentHashMap` does not make this state transition atomic. Phase 5 will handle concurrency; do not claim concurrent checkout safety now.

## F. Alternatives and trade-offs

| Option | Benefit | Cost |
|---|---|---|
| `void` strategy and assume success | Minimal interface | Cannot represent decline; unsafe invariant |
| Explicit `PaymentResult` | Models success/failure and is easy to test | More types and callers must inspect result |
| State objects | Keeps state-specific behavior polymorphic | More classes; state serialization needs deliberate mapping |
| Enum + transition function | Compact and straightforward to persist | Transition logic can grow into condition-heavy code |
| Orchestrate checkout in controller | Few files changed | HTTP layer owns a business workflow and is harder to test/reuse |
| Orchestrate in `OrderService` | Business transition is in the service/domain boundary | Service now coordinates payment and order state |

## G. Common mistakes

- Treating “method returned” as “payment approved”.
- Returning a boolean without a meaningful result contract when error detail matters.
- Advancing state before checking the result.
- Calling payment a second time before checking the current order state.
- Believing a sequential test proves concurrent safety.
- Describing the strategies as real card, PayPal, or Bitcoin integrations.

## H. Debugging guide

Set breakpoints in `OrderService.checkoutOrder`, `PaymentService.checkout`, a concrete strategy, `Order.confirmPayment`, and `NewState.paymentSucceeded`. For a decline, inspect `PaymentResult.approved()` and confirm the order service does not call `confirmPayment`. For an unpaid `/next`, inspect `NewState.next` and the resulting 409 response. Use the attempt counter test to prove a second checkout does not invoke the strategy after success.

## I. Interview preparation

1. **What invariant does this change enforce?** An order only becomes Paid after an approved payment result; direct `next` cannot create payment success.
2. **Why return `PaymentResult` instead of `void`?** The caller needs an explicit outcome to decide whether to transition the order.
3. **Why keep payment strategy selection in `PaymentService`?** It isolates selection and invocation from order lifecycle details.
4. **What does the State pattern contribute here?** Each current state owns the transitions it allows; New and Paid behave differently.
5. **Why does New reject `next`?** `next` means lifecycle progression, not payment authorization; payment has its own explicit method.
6. **Where is the checkout workflow coordinated?** In `OrderService`, so the controller remains an HTTP adapter.
7. **What happens after a declined result?** The result is returned and the order remains New.
8. **What happens on an unknown payment type or non-positive amount?** `PaymentService` throws `IllegalArgumentException`, mapped to 400.
9. **Does the map make checkout thread-safe?** No. The aggregate value is mutable; concurrent checkouts can race and are deferred to Phase 5.
10. **Why use a fake strategy in unit tests?** It controls approval/decline deterministically without Spring startup or external services.
11. **Why is an exception different from a decline result?** Decline is a completed business outcome; an exception represents an execution failure that may need different handling.
12. **When might an enum be better than State classes?** When there are few states and transition behavior is simple, especially if persistence simplicity matters more than per-state polymorphism.

## J. Practical exercises

- Add a `PaymentResult` reason code and test that decline details reach the caller.
- Add an MVC test proving unpaid `/next` returns 409 and a valid checkout transitions state.
- Draw the concurrent double-checkout interleaving and explain why this version is not safe under races.

Acceptance: explain why declined payment leaves state unchanged, trace the service call, and state the concurrency limitation accurately.

## K. Knowledge check

- What method is the only current path from New to Paid?
- Which class decides whether a strategy type exists?
- Which exception/status represents an invalid transition?
- What must be added before claiming provider-backed payments?

Answers: `Order.confirmPayment` after an approved result; `PaymentService`; `IllegalStateException` / 409; a real adapter, credentials/security design, timeout/error handling, and integration tests.

## References

- `src/main/java/com/gautam/SOPE/orderengine/payment/PaymentResult.java`
- `src/main/java/com/gautam/SOPE/orderengine/service/OrderService.java`
- `src/main/java/com/gautam/SOPE/orderengine/model/Order.java`
- `src/test/java/com/gautam/SOPE/orderengine/service/OrderServiceTest.java`
- [Java records](https://docs.oracle.com/en/java/javase/25/language/records.html)
- [JUnit 5 user guide](https://junit.org/junit5/docs/current/user-guide/)
