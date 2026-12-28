package com.gautam.inventory_service.service;

import com.gautam.inventory_service.domain.InventoryStock;
import com.gautam.inventory_service.domain.InventoryStockRepository;
import com.gautam.inventory_service.event.OrderEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
    private final InventoryStockRepository stockRepository;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public InventoryService(InventoryStockRepository stockRepository, KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.stockRepository = stockRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public void reserve(OrderEvent event) {
        InventoryStock stock = stockRepository.findById(event.productId()).orElse(null);
        if (stock == null || stock.getAvailableQuantity() < event.quantity()) {
            publish("inventory-failed-topic", event, "CANCELLED");
            return;
        }
        stock.setAvailableQuantity(stock.getAvailableQuantity() - event.quantity());
        stockRepository.save(stock);
        publish("inventory-reserved-topic", event, "RESERVED");
    }

    @Transactional
    public void compensate(OrderEvent event) {
        InventoryStock stock = stockRepository.findById(event.productId())
                .orElseGet(() -> new InventoryStock(event.productId(), 0));
        stock.setAvailableQuantity(stock.getAvailableQuantity() + event.quantity());
        stockRepository.save(stock);
    }

    private void publish(String topic, OrderEvent event, String status) {
        kafkaTemplate.send(topic, event.orderId().toString(), new OrderEvent(
                event.orderId(), event.customerId(), event.productId(), event.quantity(), event.amount(), status));
    }
}