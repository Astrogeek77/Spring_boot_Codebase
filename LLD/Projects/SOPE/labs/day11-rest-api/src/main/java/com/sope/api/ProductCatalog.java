package com.sope.api;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class ProductCatalog {

    private final Map<String, Product> products =
            new HashMap<>();

    public void register(Product product) {
        Objects.requireNonNull(product);

        Product existing = products.putIfAbsent(
                product.getSku(), product);

        if (existing != null) {
            throw new IllegalArgumentException(
                    "Duplicate SKU: " + product.getSku());
        }
    }

    public Product findBySku(String sku) {
        Product product = products.get(sku);

        if (product == null) {
            throw new IllegalArgumentException(
                    "Unknown SKU: " + sku);
        }

        return product;
    }

    public int size() {
        return products.size();
    }

    public java.util.List<Product> findAll() {
        return java.util.List.copyOf(products.values());
    }
}