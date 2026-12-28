package com.gautam.SOPE.orderengine.state;

public class ShippedState implements OrderState {
    @Override
    public OrderState next() {
        System.out.println("Order is already shipped. No further steps.");
        return this;
    }

    @Override
    public void printStatus() {
        System.out.println("Order is currently in [SHIPPED] state.");
    }
}
