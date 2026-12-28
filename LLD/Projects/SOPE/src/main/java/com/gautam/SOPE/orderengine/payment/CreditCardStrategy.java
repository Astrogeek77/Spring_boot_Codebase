package com.gautam.SOPE.orderengine.payment;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class CreditCardStrategy implements PaymentStrategy {
    @Override
    public PaymentResult processPayment(BigDecimal amount) {
        // This is a deterministic simulation, not a real payment authorization.
        System.out.println("Simulating Credit Card payment of: " + amount);
        return PaymentResult.approved("Credit card simulation approved");
    }

    @Override
    public String getPaymentType() {
        return "CREDIT_CARD";
    }
}
