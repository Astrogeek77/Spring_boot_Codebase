import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Objects;
import java.math.BigDecimal;

public class HashExperiments {

    static final class MutableKey {

        private String sku;

        MutableKey(String sku) {
            this.sku = sku;
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof MutableKey other
                    && Objects.equals(sku, other.sku);
        }

        @Override
        public int hashCode() {
            return sku.hashCode();
        }
    }

    public static void main(String[] args) {

        // Experiment 1: Hash collisions

        Map<String, Integer> collisionMap = new HashMap<>();

        collisionMap.put("Aa", 10);
        collisionMap.put("BB", 20);

        System.out.println("Aa hash: " + "Aa".hashCode());
        System.out.println("BB hash: " + "BB".hashCode());

        System.out.println(
                "Collision map size: " + collisionMap.size());

        // Experiment 2: Logical equality

        Product first = new Product(
                "P001", "Laptop", new BigDecimal("65000"));

        Product second = new Product(
                "P001", "Laptop", new BigDecimal("68000"));

        Set<Product> products = new HashSet<>();

        products.add(first);
        products.add(second);

        System.out.println("Same reference: " + (first == second));
        System.out.println("Logically equal: " + first.equals(second));
        System.out.println("Set size: " + products.size());

        // Experiment 3: Mutable keys

        MutableKey key = new MutableKey("P001");

        Map<MutableKey, Integer> inventory = new HashMap<>();

        inventory.put(key, 10);

        System.out.println(
                "Before mutation: " + inventory.get(key));

        key.sku = "P009";

        System.out.println(
                "After mutation: " + inventory.get(key));

        System.out.println(
                "Map size: " + inventory.size());
    }
}