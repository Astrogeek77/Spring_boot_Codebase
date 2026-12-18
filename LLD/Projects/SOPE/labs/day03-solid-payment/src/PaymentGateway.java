
@FunctionalInterface
public interface PaymentGateway {

    PaymentResult charge(Order order);
}
