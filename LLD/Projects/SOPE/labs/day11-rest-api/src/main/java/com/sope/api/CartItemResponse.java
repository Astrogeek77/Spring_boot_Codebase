package com.sope.api;

import java.math.BigDecimal;

public record CartItemResponse(
        String sku,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {}