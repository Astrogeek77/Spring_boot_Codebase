package com.gautam.SOPE.orderengine.payment;

/** Result of the local payment simulation; it is not a real provider authorization. */
public record PaymentResult(boolean approved, String message) {

    public static PaymentResult approved(String message) {
        return new PaymentResult(true, message);
    }

    public static PaymentResult declined(String message) {
        return new PaymentResult(false, message);
    }
}
