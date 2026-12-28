package com.gautam.SOPE.orderengine.model;

import com.gautam.SOPE.orderengine.payment.PaymentResult;
import com.gautam.SOPE.orderengine.state.NewState;
import com.gautam.SOPE.orderengine.state.PaidState;
import com.gautam.SOPE.orderengine.state.ShippedState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrderStateTest {

    @Test
    void testOrderLifecycleFlow() {
        // 1. Setup - Create the object
        Order order = new Order();

        // 2. Assert Initial State
        // explicitly check the class type to verify the state
        assertTrue(order.getState() instanceof NewState, "Order should start in NEW state");

        // The state machine must not infer a successful payment from a generic next() call.
        assertThrows(IllegalStateException.class, order::nextState);
        assertTrue(order.getState() instanceof NewState);

        // Payment confirmation is an explicit domain transition.
        assertThrows(IllegalArgumentException.class,
                () -> order.confirmPayment(PaymentResult.declined("test decline")));
        assertTrue(order.getState() instanceof NewState, "Declined payment must leave the order NEW");

        order.confirmPayment(PaymentResult.approved("test approval"));
        assertTrue(order.getState() instanceof PaidState, "Successful payment should move the order to PAID");

        // Shipment is the next lifecycle transition after payment.
        order.nextState();

        // Verify the order has reached its final lifecycle state.
        assertTrue(order.getState() instanceof ShippedState, "Order should transition to SHIPPED state");
    }

    @Test
    void testShippedStateIsFinal() {
        // Setup an order manually in the SHIPPED state to save time
        Order order = new Order();
        order.confirmPayment(PaymentResult.approved("test approval"));
        order.nextState();

        // Act - Try to move past the final state
        order.nextState();

        // Assert - Should still be SHIPPED (idempotency)
        assertTrue(order.getState() instanceof ShippedState, "Order should remain in SHIPPED state");
    }
}
