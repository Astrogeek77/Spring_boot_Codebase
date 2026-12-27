package com.sope.api;

import java.net.URI;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CartResponse> createCart() {

        CartResponse cart = service.createCart();

        URI location = URI.create(
                "/api/v1/carts/" + cart.cartId());

        return ResponseEntity
                .created(location)
                .body(cart);
    }

    @GetMapping("/{id}")
    public CartResponse getCart(@PathVariable UUID id) {
        return service.getCart(id);
    }

    @PostMapping("/{id}/items")
    public CartResponse addItem(
            @PathVariable UUID id,
            @Valid @RequestBody AddItemRequest request) {

        return service.addItem(id, request);
    }

    @DeleteMapping("/{id}/items/{sku}")
    public ResponseEntity<Void> removeItem(
            @PathVariable UUID id,
            @PathVariable String sku) {

        service.removeItem(id, sku);

        return ResponseEntity.noContent().build();
    }
}