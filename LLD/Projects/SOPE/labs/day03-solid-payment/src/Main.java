
import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {

        PaymentGateway gateway =
            new CardPaymentGateway();

        OrderService service =
            new OrderService(gateway);

        Order order = new Order(
            "ORD-1001",
            new BigDecimal("1499.00")
        );

        System.out.println(
            "Before: " + order.getStatus()
        );

        service.processPayment(order);

        System.out.println(
            "After: " + order.getStatus()
        );
    }
}
