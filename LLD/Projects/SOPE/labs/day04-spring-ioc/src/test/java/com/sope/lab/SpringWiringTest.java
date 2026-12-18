
package com.sope.lab;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import org.springframework.context.annotation
    .AnnotationConfigApplicationContext;

import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class SpringWiringTest {

    @Test
    void springInjectsQualifiedGateway() {

        try (var context =
                new AnnotationConfigApplicationContext()) {

            context.register(
                OrderService.class,
                CardPaymentGateway.class,
                UpiPaymentGateway.class
            );

            context.refresh();

            OrderService service =
                context.getBean(OrderService.class);

            Object injectedGateway =
                ReflectionTestUtils.getField(
                    service,
                    "paymentGateway"
                );

            assertSame(
                context.getBean("upiGateway"),
                injectedGateway
            );

            Order order = new Order(
                "SPRING-001",
                new BigDecimal("500.00")
            );

            service.processPayment(order);

            assertEquals(
                OrderStatus.CONFIRMED,
                order.getStatus()
            );
        }
    }

    @Test
    void orderServiceIsSingleton() {

        try (var context =
                new AnnotationConfigApplicationContext()) {

            context.register(
                OrderService.class,
                CardPaymentGateway.class,
                UpiPaymentGateway.class
            );

            context.refresh();

            OrderService first =
                context.getBean(OrderService.class);

            OrderService second =
                context.getBean(OrderService.class);

            assertSame(first, second);
        }
    }
}
