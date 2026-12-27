package com.sope.api;

import java.math.BigDecimal;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogConfig {

    @Bean
    public ProductCatalog productCatalog() {

        ProductCatalog catalog = new ProductCatalog();

        catalog.register(new Product(
                "P001", "Laptop",
                new BigDecimal("65000.00")));

        catalog.register(new Product(
                "P002", "Keyboard",
                new BigDecimal("2500.00")));

        catalog.register(new Product(
                "P003", "Mouse",
                new BigDecimal("500.00")));

        return catalog;
    }
}