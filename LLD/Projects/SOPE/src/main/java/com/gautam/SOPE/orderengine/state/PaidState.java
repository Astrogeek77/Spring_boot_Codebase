package com.gautam.SOPE.orderengine.state;

public class PaidState implements OrderState {
    @Override
    public OrderState next() {
        System.out.println("Order has been shipped!");
        return new ShippedState();
    }

    @Override
    public void printStatus() {
        System.out.println("Order is currently in [PAID] state. Preparing for shipment.");
    }
}
