package com.sope.lab;

import java.math.BigDecimal;
import java.util.Objects;

public final class Order {

    private final String id;
    private final BigDecimal amount; // helps preserve exact business amount

    private OrderStatus status;

    public Order(String id, BigDecimal amount) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                "Order ID must not be blank"
            );
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive"
            );
        }

        this.id = id;
        this.amount = amount;
        this.status = OrderStatus.PENDING;
    }

    public String getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void applyPaymentResult(PaymentResult result) {

        Objects.requireNonNull(result, "Payment result required");

        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                "Payment cannot modify order in state: " + status
            );
        }

        status = switch (result) {
            case SUCCESS -> OrderStatus.CONFIRMED;
            case DECLINED -> OrderStatus.PAYMENT_FAILED;
            case UNKNOWN -> OrderStatus.PAYMENT_UNCERTAIN;
        };
    }
}
