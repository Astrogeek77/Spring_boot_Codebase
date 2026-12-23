import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {

        ProductCatalog catalog = new ProductCatalog();

        catalog.register(new Product(
                "P001", "Laptop",
                new BigDecimal("65000.00")));

        catalog.register(new Product(
                "P002", "Keyboard",
                new BigDecimal("2500.00")));

        catalog.register(new Product(
                "P003", "Mouse",
                new BigDecimal("500.00")));

        ShoppingCart cart = new ShoppingCart();

        cart.addProduct(catalog.findBySku("P001"), 1);
        cart.addProduct(catalog.findBySku("P002"), 1);
        cart.addProduct(catalog.findBySku("P003"), 2);

        for (CartItem item : cart.getItems()) {

            System.out.printf("%s | Qty: %d | Total: %s%n",
                    item.product().getName(),
                    item.quantity(),
                    item.subtotal());
        }

        System.out.println(
                "Distinct products: " + cart.distinctProducts());

        System.out.println(
                "Order total: " + cart.calculateTotal());
    }
}