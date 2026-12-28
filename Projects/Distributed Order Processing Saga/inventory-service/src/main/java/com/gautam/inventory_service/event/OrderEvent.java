package com.gautam.inventory_service.event;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderEvent(UUID orderId, UUID customerId, UUID productId, int quantity,
                         BigDecimal amount, String status) {
}