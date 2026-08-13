package com.lctx9.techstore.controller.cart;

import com.lctx9.techstore.dto.request.cart.CartItemRequest;
import com.lctx9.techstore.dto.response.cart.CartResponse;
import com.lctx9.techstore.service.cart.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<CartResponse> getCart(Principal principal) {
        return ResponseEntity.ok(cartService.getCartByUserEmail(principal.getName()));
    }

    @PostMapping
    public ResponseEntity<CartResponse> addToCart(
            Principal principal,
            @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(cartService.addToCart(principal.getName(), request));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateItemQuantity(
            Principal principal,
            @PathVariable Long itemId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(cartService.updateCartItemQuantity(principal.getName(), itemId, quantity));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(
            Principal principal,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(cartService.removeFromCart(principal.getName(), itemId));
    }
}
