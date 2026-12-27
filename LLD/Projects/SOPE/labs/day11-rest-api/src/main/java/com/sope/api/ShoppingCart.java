package com.sope.api;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ShoppingCart {

    private final Map<String, CartItem> items =
            new LinkedHashMap<>();

    public void addProduct(Product product, int quantity) {

        Objects.requireNonNull(product);

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive");
        }

        items.compute(product.getSku(), (sku, existing) -> {

            if (existing == null) {
                return new CartItem(
                        product,
                        quantity,
                        product.getPrice());
            }

            return existing.increaseQuantity(quantity);
        });
    }

    public boolean removeProduct(String sku) {
        return items.remove(sku) != null;
    }

    public List<CartItem> getItems() {
        return List.copyOf(items.values());
    }

    public int distinctProducts() {
        return items.size();
    }

    public BigDecimal calculateTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : items.values()) {
            total = total.add(item.subtotal());
        }

        return total;
    }
}