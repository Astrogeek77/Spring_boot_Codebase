package com.sope.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class CartService {

    private final ProductCatalog catalog;

    private final Map<UUID, ShoppingCart> carts =
            new ConcurrentHashMap<>();

    public CartService(ProductCatalog catalog) {
        this.catalog = catalog;
    }

    public CartResponse createCart() {

        UUID id = UUID.randomUUID();
        ShoppingCart cart = new ShoppingCart();

        carts.put(id, cart);

        return toResponse(id, cart);
    }

    public CartResponse getCart(UUID id) {

        ShoppingCart cart = requireCart(id);

        synchronized (cart) {
            return toResponse(id, cart);
        }
    }

    public CartResponse addItem(
            UUID id, AddItemRequest request) {

        ShoppingCart cart = requireCart(id);

        Product product;

        try {
            product = catalog.findBySku(request.sku());
        } catch (IllegalArgumentException ex) {
            throw new ResourceNotFoundException(
                    "Product not found");
        }

        synchronized (cart) {

            cart.addProduct(product, request.quantity());

            return toResponse(id, cart);
        }
    }

    public void removeItem(UUID id, String sku) {

        ShoppingCart cart = requireCart(id);

        synchronized (cart) {

            if (!cart.removeProduct(sku)) {
                throw new ResourceNotFoundException(
                        "Cart item not found");
            }
        }
    }

    private ShoppingCart requireCart(UUID id) {

        ShoppingCart cart = carts.get(id);

        if (cart == null) {
            throw new ResourceNotFoundException(
                    "Cart not found");
        }

        return cart;
    }

    private CartResponse toResponse(
            UUID id, ShoppingCart cart) {

        List<CartItemResponse> items = new ArrayList<>();

        for (CartItem item : cart.getItems()) {

            items.add(new CartItemResponse(
                    item.product().getSku(),
                    item.product().getName(),
                    item.quantity(),
                    item.unitPrice(),
                    item.subtotal()));
        }

        return new CartResponse(
                id,
                List.copyOf(items),
                cart.calculateTotal(),
                "INR");
    }
}