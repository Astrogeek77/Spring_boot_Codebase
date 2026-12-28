package com.gautam.SOPE.orderengine.payment;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class BitcoinStrategy implements PaymentStrategy{
    @Override
    public PaymentResult processPayment(BigDecimal amount) {
        // This is a deterministic simulation; no cryptocurrency is transferred.
        System.out.println("Simulating Bitcoin payment of: " + amount);
        return PaymentResult.approved("Bitcoin simulation approved");
    }

    @Override
    public String getPaymentType() {
        return "BITCOIN";
    }
}
