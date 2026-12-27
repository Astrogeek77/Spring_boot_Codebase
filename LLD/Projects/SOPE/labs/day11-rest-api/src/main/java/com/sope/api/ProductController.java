package com.sope.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductCatalog catalog;

    public ProductController(ProductCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public List<ProductResponse> getProducts() {

        List<ProductResponse> response = new ArrayList<>();

        for (Product product : catalog.findAll()) {

            response.add(new ProductResponse(
                    product.getSku(),
                    product.getName(),
                    product.getPrice()));
        }

        response.sort(
                Comparator.comparing(ProductResponse::sku));

        return response;
    }
}