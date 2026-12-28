package com.gautam.SOPE.orderengine.state;

import com.gautam.SOPE.orderengine.payment.PaymentResult;

public interface OrderState {
    OrderState next();

    default boolean acceptsPayment() {
        return false;
    }

    default OrderState paymentSucceeded(PaymentResult result) {
        throw new IllegalStateException("Payment cannot be applied in the current order state.");
    }

    void printStatus();
}
