package com.gautam.SOPE.orderengine.state;

import com.gautam.SOPE.orderengine.payment.PaymentResult;

public class NewState implements OrderState {
    @Override
    public OrderState next() {
        throw new IllegalStateException("An order must be paid before it can advance.");
    }

    @Override
    public boolean acceptsPayment() {
        return true;
    }

    @Override
    public OrderState paymentSucceeded(PaymentResult result) {
        if (result == null || !result.approved()) {
            throw new IllegalArgumentException("Only an approved payment can confirm an order.");
        }
        return new PaidState();
    }

    @Override
    public void printStatus() {
        System.out.println("Order is currently in [NEW] state. Waiting for payment.");
    }
}
