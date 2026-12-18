
package com.sope.lab;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private Order newOrder() {
        return new Order(
            "TEST-001",
            new BigDecimal("100.00")
        );
    }

    @Test
    void successfulPaymentConfirmsOrder() {

        Order order = newOrder();

        PaymentGateway fake =
            o -> PaymentResult.SUCCESS;

        new OrderService(fake).processPayment(order);

        assertEquals(
            OrderStatus.CONFIRMED,
            order.getStatus()
        );
    }

    @Test
    void declinedPaymentFailsOrder() {

        Order order = newOrder();

        PaymentGateway fake =
            o -> PaymentResult.DECLINED;

        new OrderService(fake).processPayment(order);

        assertEquals(
            OrderStatus.PAYMENT_FAILED,
            order.getStatus()
        );
    }

    @Test
    void unknownPaymentRemainsUncertain() {

        Order order = newOrder();

        PaymentGateway fake =
            o -> PaymentResult.UNKNOWN;

        new OrderService(fake).processPayment(order);

        assertEquals(
            OrderStatus.PAYMENT_UNCERTAIN,
            order.getStatus()
        );
    }

    @Test
    void duplicatePaymentIsRejected() {

        Order order = newOrder();

        AtomicInteger calls = new AtomicInteger();

        PaymentGateway fake = o -> {
            calls.incrementAndGet();
            return PaymentResult.SUCCESS;
        };

        OrderService service = new OrderService(fake);

        service.processPayment(order);

        assertThrows(
            IllegalStateException.class,
            () -> service.processPayment(order)
        );

        assertEquals(1, calls.get());
    }

    @Test
    void invalidAmountIsRejected() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Order(
                "INVALID",
                BigDecimal.ZERO
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Order(
                "INVALID",
                new BigDecimal("-10")
            )
        );
    }

    @Test
    void paymentProvidersAreInterchangeable() {

        PaymentGateway[] gateways = {
            new CardPaymentGateway(),
            new UpiPaymentGateway()
        };

        for (PaymentGateway gateway : gateways) {

            Order order = newOrder();

            new OrderService(gateway)
                .processPayment(order);

            assertEquals(
                OrderStatus.CONFIRMED,
                order.getStatus()
            );
        }
    }

    @Test
    void invalidStateTransitionIsRejected() {

        Order order = newOrder();

        order.applyPaymentResult(
            PaymentResult.SUCCESS
        );

        assertThrows(
            IllegalStateException.class,
            () -> order.applyPaymentResult(
                PaymentResult.DECLINED
            )
        );

        assertEquals(
            OrderStatus.CONFIRMED,
            order.getStatus()
        );
    }
}
