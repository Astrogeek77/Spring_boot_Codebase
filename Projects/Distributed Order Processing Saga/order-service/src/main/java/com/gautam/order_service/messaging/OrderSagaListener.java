package com.gautam.order_service.messaging;

import com.gautam.order_service.event.OrderEvent;
import com.gautam.order_service.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderSagaListener {
    private final OrderService orderService;

    public OrderSagaListener(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(topics = "inventory-failed-topic", groupId = "order-inventory-failure")
    public void onInventoryFailed(OrderEvent event) {
        orderService.updateStatus(event.orderId(), "CANCELLED");
    }

    @KafkaListener(topics = "payment-failed-topic", groupId = "order-payment-failure")
    public void onPaymentFailed(OrderEvent event) {
        orderService.updateStatus(event.orderId(), "CANCELLED");
    }

    @KafkaListener(topics = "payment-processed-topic", groupId = "order-payment-success")
    public void onPaymentProcessed(OrderEvent event) {
        orderService.updateStatus(event.orderId(), "COMPLETED");
    }
}