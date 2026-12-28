package com.gautam.SOPE.orderengine.service;

import com.gautam.SOPE.orderengine.payment.PaymentResult;
import com.gautam.SOPE.orderengine.payment.PaymentStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final Map<String, PaymentStrategy> paymentStrategies;

    // Constructor Injection: Spring auto-magically finds all classes implementing PaymentStrategy
    // and puts them into a List. We then convert that List to a Map for easy lookup.
    public PaymentService(List<PaymentStrategy> strategies) {
        this.paymentStrategies = strategies.stream()
                .collect(Collectors.toMap(PaymentStrategy::getPaymentType, Function.identity()));
    }

    public PaymentResult checkout(String paymentType, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }

        PaymentStrategy strategy = paymentStrategies.get(paymentType);
        if (strategy == null) {
            throw new IllegalArgumentException("Invalid payment type: " + paymentType);
        }

        return strategy.processPayment(amount);
    }
}
