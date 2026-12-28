package com.gautam.inventory_service.messaging;

import com.gautam.inventory_service.event.OrderEvent;
import com.gautam.inventory_service.service.InventoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventorySagaListener {
    private final InventoryService inventoryService;

    public InventorySagaListener(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(topics = "order-created-topic", groupId = "inventory-reservation")
    public void onOrderCreated(OrderEvent event) {
        inventoryService.reserve(event);
    }

    @KafkaListener(topics = "payment-failed-topic", groupId = "inventory-compensation")
    public void onPaymentFailed(OrderEvent event) {
        inventoryService.compensate(event);
    }
}