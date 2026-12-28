package com.gautam.order_service.api;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderRequest(UUID customerId, UUID productId, int quantity, BigDecimal amount) {
}