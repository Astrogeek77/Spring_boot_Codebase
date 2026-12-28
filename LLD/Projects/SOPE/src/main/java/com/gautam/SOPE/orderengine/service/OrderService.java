package com.gautam.SOPE.orderengine.service;

import com.gautam.SOPE.orderengine.event.OrderPlacedEvent;
import com.gautam.SOPE.orderengine.exception.OrderNotFoundException;
import com.gautam.SOPE.orderengine.model.Order;
import com.gautam.SOPE.orderengine.payment.PaymentResult;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderService {

    private final Map<Long, Order> orderDatabase = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    // Spring's Event Broadcaster
    private final ApplicationEventPublisher eventPublisher;
    private final PaymentService paymentService;

    public OrderService(ApplicationEventPublisher eventPublisher, PaymentService paymentService) {
        this.eventPublisher = eventPublisher;
        this.paymentService = paymentService;
    }

    public Long createOrder() {
        long id = idGenerator.getAndIncrement();
        Order order = new Order();
        orderDatabase.put(id, order);

        System.out.println("Order stored in process memory: " + id);
        eventPublisher.publishEvent(new OrderPlacedEvent(this, order));

        return id;
    }

    public PaymentResult checkoutOrder(Long orderId, String paymentType, BigDecimal amount) {
        Order order = getOrder(orderId);
        if (!order.acceptsPayment()) {
            throw new IllegalStateException("Order " + orderId + " is not awaiting payment.");
        }

        PaymentResult result = paymentService.checkout(paymentType, amount);
        if (result.approved()) {
            order.confirmPayment(result);
        }
        return result;
    }

    public String advanceOrderStatus(Long orderId) {
        Order order = getOrder(orderId);
        order.nextState();
        return order.getState().getClass().getSimpleName();
    }

    private Order getOrder(Long orderId) {
        Order order = orderDatabase.get(orderId);
        if (order == null) {
            throw new OrderNotFoundException("Order with ID " + orderId + " does not exist.");
        }
        return order;
    }

    public String getStatus(Long orderId) {
        return getOrder(orderId).getState().getClass().getSimpleName();
    }
}
