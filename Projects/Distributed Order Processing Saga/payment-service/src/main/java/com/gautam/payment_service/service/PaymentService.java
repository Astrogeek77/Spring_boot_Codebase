package com.gautam.payment_service.service;

import com.gautam.payment_service.event.OrderEvent;
import java.math.BigDecimal;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    private static final BigDecimal FAILURE_LIMIT = new BigDecimal("1000.00");
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public PaymentService(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void process(OrderEvent event) {
        try {
            charge(event);
            publish("payment-processed-topic", event, "COMPLETED");
        } catch (InsufficientFundsException exception) {
            publish("payment-failed-topic", event, "CANCELLED");
        }
    }

    private void charge(OrderEvent event) {
        if (event.amount() != null && event.amount().compareTo(FAILURE_LIMIT) > 0) {
            throw new InsufficientFundsException();
        }
    }

    private void publish(String topic, OrderEvent event, String status) {
        kafkaTemplate.send(topic, event.orderId().toString(), new OrderEvent(
                event.orderId(), event.customerId(), event.productId(), event.quantity(), event.amount(), status));
    }

    private static class InsufficientFundsException extends RuntimeException {
    }
}