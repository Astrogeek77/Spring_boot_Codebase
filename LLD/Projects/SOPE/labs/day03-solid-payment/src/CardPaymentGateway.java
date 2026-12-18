
public final class CardPaymentGateway
        implements PaymentGateway {

    @Override
    public PaymentResult charge(Order order) {

        System.out.println(
            "Simulating card payment: " + order.getId()
        );

        return PaymentResult.SUCCESS;
    }
}
