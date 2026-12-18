
import java.util.Objects;

public final class OrderService {

    private final PaymentGateway paymentGateway;

    public OrderService(PaymentGateway paymentGateway) {

        this.paymentGateway = Objects.requireNonNull(
            paymentGateway,
            "Payment gateway is required"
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
}
