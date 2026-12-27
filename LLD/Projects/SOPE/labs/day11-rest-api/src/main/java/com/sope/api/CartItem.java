package com.sope.api;

import java.math.BigDecimal;
import java.util.Objects;

public record CartItem(
        Product product,
        int quantity,
        BigDecimal unitPrice) {

    public CartItem {
        Objects.requireNonNull(product);

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive");
        }

        if (unitPrice == null || unitPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid unit price");
        }
    }

    public BigDecimal subtotal() {
        return unitPrice.multiply(
                BigDecimal.valueOf(quantity));
    }

    public CartItem increaseQuantity(int additional) {

        if (additional <= 0) {
            throw new IllegalArgumentException(
                    "Invalid additional quantity");
        }

        return new CartItem(
                product,
                Math.addExact(quantity, additional),
                unitPrice);
    }
}