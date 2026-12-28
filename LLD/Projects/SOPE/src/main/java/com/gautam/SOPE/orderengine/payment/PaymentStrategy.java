package com.gautam.SOPE.orderengine.payment;

import java.math.BigDecimal;

public interface PaymentStrategy {
    PaymentResult processPayment(BigDecimal amount);
    String getPaymentType(); // Helper to identify the strategy
}