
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
