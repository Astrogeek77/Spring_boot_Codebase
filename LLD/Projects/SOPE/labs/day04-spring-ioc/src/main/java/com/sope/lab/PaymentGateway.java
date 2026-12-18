package com.sope.lab;

@FunctionalInterface
public interface PaymentGateway {

    PaymentResult charge(Order order);
}
