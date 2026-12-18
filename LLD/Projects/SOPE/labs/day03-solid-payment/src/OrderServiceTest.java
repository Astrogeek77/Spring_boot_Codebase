
import java.math.BigDecimal;

public class OrderServiceTest {

    private static int passed = 0;

    public static void main(String[] args) {

        testSuccessfulPayment();
        testDeclinedPayment();
        testUnknownPayment();
        testDuplicatePayment();
        testInvalidAmount();
        testProviderSubstitution();
        testInvalidStateTransition();

        System.out.println(
            "\nAll " + passed + " tests passed."
        );
    }

    private static Order newOrder() {
        return new Order(
            "TEST-001",
            new BigDecimal("100.00")
        );
    }

    private static void check(
            boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void pass(String name) {
        passed++;
        System.out.println("PASS: " + name);
    }

    private static void expectException(
            Class<? extends RuntimeException> type,
            Runnable operation) {

        try {
            operation.run();
        } catch (RuntimeException ex) {
            if (type.isInstance(ex)) {
                return;
            }
            throw ex;
        }

        throw new AssertionError(
            "Expected exception: " + type.getSimpleName()
        );
    }

    private static void testSuccessfulPayment() {

        Order order = newOrder();

        PaymentGateway fake =
            o -> PaymentResult.SUCCESS;

        new OrderService(fake).processPayment(order);

        check(
            order.getStatus() == OrderStatus.CONFIRMED,
            "Successful payment must confirm order"
        );

        pass("Successful payment");
    }

    private static void testDeclinedPayment() {

        Order order = newOrder();

        PaymentGateway fake =
            o -> PaymentResult.DECLINED;

        new OrderService(fake).processPayment(order);

        check(
            order.getStatus() == OrderStatus.PAYMENT_FAILED,
            "Declined payment must fail order"
        );

        pass("Declined payment");
    }

    private static void testUnknownPayment() {

        Order order = newOrder();

        PaymentGateway fake =
            o -> PaymentResult.UNKNOWN;

        new OrderService(fake).processPayment(order);

        check(
            order.getStatus()
                == OrderStatus.PAYMENT_UNCERTAIN,
            "Unknown outcome must remain uncertain"
        );

        pass("Unknown payment outcome");
    }

    private static void testDuplicatePayment() {

        Order order = newOrder();
        int[] calls = {0};

        PaymentGateway fake = o -> {
            calls[0]++;
            return PaymentResult.SUCCESS;
        };

        OrderService service = new OrderService(fake);

        service.processPayment(order);

        expectException(
            IllegalStateException.class,
            () -> service.processPayment(order)
        );

        check(
            calls[0] == 1,
            "Gateway must be called only once"
        );

        pass("Duplicate payment prevention");
    }

    private static void testInvalidAmount() {

        expectException(
            IllegalArgumentException.class,
            () -> new Order(
                "TEST-002",
                new BigDecimal("-100")
            )
        );

        expectException(
            IllegalArgumentException.class,
            () -> new Order(
                "TEST-003",
                BigDecimal.ZERO
            )
        );

        pass("Invalid amount rejection");
    }

    private static void testProviderSubstitution() {

        PaymentGateway[] providers = {
            new CardPaymentGateway(),
            new UpiPaymentGateway()
        };

        for (PaymentGateway provider : providers) {

            Order order = newOrder();

            new OrderService(provider)
                .processPayment(order);

            check(
                order.getStatus()
                    == OrderStatus.CONFIRMED,
                "Provider must honor payment contract"
            );
        }

        pass("Provider substitution");
    }

    private static void testInvalidStateTransition() {

        Order order = newOrder();

        order.applyPaymentResult(
            PaymentResult.SUCCESS
        );

        expectException(
            IllegalStateException.class,
            () -> order.applyPaymentResult(
                PaymentResult.DECLINED
            )
        );

        check(
            order.getStatus() == OrderStatus.CONFIRMED,
            "Confirmed state must remain unchanged"
        );

        pass("Invalid state transition rejection");
    }
}
