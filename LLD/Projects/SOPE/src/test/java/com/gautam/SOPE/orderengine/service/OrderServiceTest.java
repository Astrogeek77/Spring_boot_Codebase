package com.gautam.SOPE.orderengine.service;

import com.gautam.SOPE.orderengine.payment.PaymentResult;
import com.gautam.SOPE.orderengine.payment.PaymentStrategy;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class OrderServiceTest {

    @Test
    void successfulPaymentIsRequiredBeforeOrderBecomesPaid() {
        OrderService service = serviceReturning(PaymentResult.approved("approved"), new AtomicInteger());
        Long orderId = service.createOrder();

        PaymentResult result = service.checkoutOrder(orderId, "TEST", new BigDecimal("12.50"));

        assertTrue(result.approved());
        assertEquals("PaidState", service.getStatus(orderId));
        assertEquals("ShippedState", service.advanceOrderStatus(orderId));
    }

    @Test
    void declinedPaymentLeavesOrderUnpaid() {
        OrderService service = serviceReturning(PaymentResult.declined("declined"), new AtomicInteger());
        Long orderId = service.createOrder();

        PaymentResult result = service.checkoutOrder(orderId, "TEST", new BigDecimal("12.50"));

        assertFalse(result.approved());
        assertEquals("NewState", service.getStatus(orderId));
        assertThrows(IllegalStateException.class, () -> service.advanceOrderStatus(orderId));
    }

    @Test
    void alreadyPaidOrderIsRejectedBeforeAnotherPaymentAttempt() {
        AtomicInteger attempts = new AtomicInteger();
        OrderService service = serviceReturning(PaymentResult.approved("approved"), attempts);
        Long orderId = service.createOrder();
        service.checkoutOrder(orderId, "TEST", new BigDecimal("12.50"));

        assertThrows(IllegalStateException.class,
                () -> service.checkoutOrder(orderId, "TEST", new BigDecimal("12.50")));
        assertEquals(1, attempts.get());
    }

    @Test
    void invalidPaymentInputDoesNotChangeOrderState() {
        OrderService service = serviceReturning(PaymentResult.approved("approved"), new AtomicInteger());
        Long orderId = service.createOrder();

        assertThrows(IllegalArgumentException.class,
                () -> service.checkoutOrder(orderId, "TEST", BigDecimal.ZERO));
        assertEquals("NewState", service.getStatus(orderId));
    }

    private OrderService serviceReturning(PaymentResult result, AtomicInteger attempts) {
        PaymentStrategy strategy = new PaymentStrategy() {
            @Override
            public PaymentResult processPayment(BigDecimal amount) {
                attempts.incrementAndGet();
                return result;
            }

            @Override
            public String getPaymentType() {
                return "TEST";
            }
        };
        PaymentService paymentService = new PaymentService(List.of(strategy));
        return new OrderService(mock(ApplicationEventPublisher.class), paymentService);
    }
}
