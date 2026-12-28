package com.gautam.SOPE.orderengine.model;

import com.gautam.SOPE.orderengine.payment.PaymentResult;
import com.gautam.SOPE.orderengine.state.OrderState;
import com.gautam.SOPE.orderengine.state.NewState;

public class Order {

    private OrderState state;

    // Default constructor sets initial state
    public Order() {
        this.state = new NewState();
    }

    public OrderState getState() {
        return state;
    }

    public boolean acceptsPayment() {
        return state.acceptsPayment();
    }

    public void confirmPayment(PaymentResult result) {
        state = state.paymentSucceeded(result);
    }

    // Lifecycle progression is separate from payment authorization.
    public void nextState() {
        state = state.next();
    }

    public void printStatus() {
        state.printStatus();
    }
}
