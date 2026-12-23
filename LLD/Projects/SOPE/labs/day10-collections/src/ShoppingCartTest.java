import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

public class ShoppingCartTest {

    private static int passed = 0;

    private static Product product(String sku, String price) {
        return new Product(sku, "Test Product",
                new BigDecimal(price));
    }

    public static void main(String[] args) {

        testLogicalEquality();
        testHashSetUniqueness();
        testDuplicateCatalogRegistration();
        testQuantityAggregation();
        testTotalCalculation();
        testHistoricalPricing();
        testInvalidQuantity();
        testRemoval();
        testInsertionOrder();
        testReadOnlySnapshot();

        System.out.println("All " + passed + " tests passed.");
    }

    static void testLogicalEquality() {
        Product a = product("P001", "100");
        Product b = product("P001", "200");

        check(a != b
                && a.equals(b)
                && b.equals(a)
                && a.hashCode() == b.hashCode()
                && !a.equals(null),
                "Logical equality");
    }

    static void testHashSetUniqueness() {
        Set<Product> set = new HashSet<>();

        set.add(product("P001", "100"));
        set.add(product("P001", "200"));

        check(set.size() == 1, "HashSet uniqueness");
    }

    static void testDuplicateCatalogRegistration() {
        ProductCatalog catalog = new ProductCatalog();

        catalog.register(product("P001", "100"));

        expectException(IllegalArgumentException.class,
                () -> catalog.register(product("P001", "200")));

        check(catalog.size() == 1
                && catalog.findBySku("P001").getPrice()
                .compareTo(new BigDecimal("100")) == 0,
                "Duplicate catalog registration");
    }

    static void testQuantityAggregation() {
        ShoppingCart cart = new ShoppingCart();
        Product p = product("P001", "100");

        cart.addProduct(p, 2);
        cart.addProduct(p, 3);

        check(cart.distinctProducts() == 1
                && cart.getItems().get(0).quantity() == 5,
                "Quantity aggregation");
    }

    static void testTotalCalculation() {
        ShoppingCart cart = new ShoppingCart();

        cart.addProduct(product("P001", "65000"), 1);
        cart.addProduct(product("P002", "2500"), 1);
        cart.addProduct(product("P003", "500"), 2);

        check(cart.calculateTotal()
                .compareTo(new BigDecimal("68500")) == 0,
                "Total calculation");
    }

    static void testHistoricalPricing() {
        ShoppingCart cart = new ShoppingCart();

        cart.addProduct(product("P001", "100"), 1);
        cart.addProduct(product("P001", "150"), 2);

        check(cart.calculateTotal()
                .compareTo(new BigDecimal("300")) == 0,
                "Historical pricing");
    }

    static void testInvalidQuantity() {
        ShoppingCart cart = new ShoppingCart();
        Product p = product("P001", "100");

        expectException(IllegalArgumentException.class,
                () -> cart.addProduct(p, 0));

        expectException(IllegalArgumentException.class,
                () -> cart.addProduct(p, -1));

        check(cart.distinctProducts() == 0,
                "Invalid quantity");
    }

    static void testRemoval() {
        ShoppingCart cart = new ShoppingCart();

        cart.addProduct(product("P001", "100"), 1);

        check(cart.removeProduct("P001")
                && cart.distinctProducts() == 0
                && !cart.removeProduct("P001"),
                "Product removal");
    }

    static void testInsertionOrder() {
        ShoppingCart cart = new ShoppingCart();

        cart.addProduct(product("P002", "100"), 1);
        cart.addProduct(product("P001", "200"), 1);
        cart.addProduct(product("P002", "100"), 1);

        check(cart.getItems().get(0).product()
                .getSku().equals("P002")
                && cart.getItems().get(1).product()
                .getSku().equals("P001"),
                "Insertion order");
    }

    static void testReadOnlySnapshot() {
        ShoppingCart cart = new ShoppingCart();

        cart.addProduct(product("P001", "100"), 1);

        var snapshot = cart.getItems();

        expectException(UnsupportedOperationException.class,
                snapshot::clear);

        cart.addProduct(product("P001", "100"), 1);

        check(snapshot.get(0).quantity() == 1
                && cart.getItems().get(0).quantity() == 2,
                "Read-only snapshot");
    }

    static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }

        passed++;
        System.out.println("PASS: " + name);
    }

    static void expectException(
            Class<? extends RuntimeException> expected,
            Runnable action) {

        try {
            action.run();
        } catch (RuntimeException ex) {
            if (expected.isInstance(ex)) {
                return;
            }
            throw ex;
        }

        throw new AssertionError(
                "Expected exception: " + expected.getSimpleName());
    }
}