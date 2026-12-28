package com.gautam.order_service.service;

import com.gautam.order_service.api.OrderRequest;
import com.gautam.order_service.domain.OrderEntity;
import com.gautam.order_service.domain.OrderRepository;
import com.gautam.order_service.event.OrderEvent;
import java.util.UUID;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderService(OrderRepository orderRepository, KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public OrderEntity createOrder(OrderRequest request) {
        OrderEntity order = orderRepository.save(new OrderEntity(
                request.customerId(), request.productId(), request.quantity(), request.amount()));
        kafkaTemplate.send("order-created-topic", order.getId().toString(), toEvent(order));
        return order;
    }

    @Transactional
    public void updateStatus(UUID orderId, String status) {
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus(status);
            orderRepository.save(order);
        });
    }

    private OrderEvent toEvent(OrderEntity order) {
        return new OrderEvent(order.getId(), order.getCustomerId(), order.getProductId(),
                order.getQuantity(), order.getAmount(), order.getStatus());
    }
}