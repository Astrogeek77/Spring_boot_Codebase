package com.sope.api;

import java.math.BigDecimal;

public record ProductResponse(
        String sku,
        String name,
        BigDecimal price
) {}