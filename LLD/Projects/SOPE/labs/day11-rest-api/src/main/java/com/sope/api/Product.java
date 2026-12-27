package com.sope.api;

import java.math.BigDecimal;
import java.util.Objects;

public final class Product {

    private final String sku;
    private final String name;
    private final BigDecimal price;

    public Product(String sku, String name,
                   BigDecimal price) {

        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("Invalid SKU");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid name");
        }

        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        this.sku = sku;
        this.name = name;
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Product other)) {
            return false;
        }

        return sku.equals(other.sku);
    }

    @Override
    public int hashCode() {
        return sku.hashCode();
    }
}