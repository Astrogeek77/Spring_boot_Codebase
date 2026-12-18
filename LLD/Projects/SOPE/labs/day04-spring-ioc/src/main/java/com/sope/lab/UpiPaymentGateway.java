package com.sope.lab;

import org.springframework.stereotype.Component;

@Component("upiGateway")
public final class UpiPaymentGateway
        implements PaymentGateway {

    @Override
    public PaymentResult charge(Order order) {

        System.out.println(
            "Simulating UPI payment: " + order.getId()
        );

        return PaymentResult.SUCCESS;
    }
}
