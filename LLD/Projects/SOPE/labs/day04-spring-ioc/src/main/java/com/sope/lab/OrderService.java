package com.sope.lab;

import java.util.Objects;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public final class OrderService {

    private final PaymentGateway paymentGateway;

    public OrderService(
        @Qualifier("upiGateway") 
        // @Qualifier("walletGateway")
        PaymentGateway paymentGateway) {

        this.paymentGateway = Objects.requireNonNull(
            paymentGateway,
            "Payment gateway is required"
        );

        System.out.println("[1] OrderService constructor executed");
    }

    @PostConstruct
    public void initialize(){
        System.out.println(
            "[2] OrderService initialized"
        );
    }

    public void processPayment(Order order) {

        Objects.requireNonNull(order, "Order is required");

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException(
                "Order is not eligible for payment"
            );
        }

        PaymentResult result = paymentGateway.charge(order);

        order.applyPaymentResult(result);
    }


    @PreDestroy
    public void clenaup(){
         System.out.println(
            "[4] OrderService destruction callback"
        );
    }
}
