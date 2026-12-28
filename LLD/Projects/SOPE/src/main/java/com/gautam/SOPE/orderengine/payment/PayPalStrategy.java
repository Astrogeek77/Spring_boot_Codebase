package com.gautam.SOPE.orderengine.payment;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class PayPalStrategy implements PaymentStrategy {
    @Override
    public PaymentResult processPayment(BigDecimal amount) {
        // This is a deterministic simulation, not a real provider redirect.
        System.out.println("Simulating PayPal payment of: " + amount);
        return PaymentResult.approved("PayPal simulation approved");
    }

    @Override
    public String getPaymentType() {
        return "PAYPAL";
    }
}
