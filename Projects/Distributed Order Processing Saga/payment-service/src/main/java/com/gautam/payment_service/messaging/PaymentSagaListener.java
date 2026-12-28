package com.gautam.payment_service.messaging;

import com.gautam.payment_service.event.OrderEvent;
import com.gautam.payment_service.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentSagaListener {
    private final PaymentService paymentService;

    public PaymentSagaListener(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @KafkaListener(topics = "inventory-reserved-topic", groupId = "payment-processing")
    public void onInventoryReserved(OrderEvent event) {
        paymentService.process(event);
    }
}