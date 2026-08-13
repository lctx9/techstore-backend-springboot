package com.lctx9.techstore.service.cart;

import com.lctx9.techstore.dto.request.cart.CartItemRequest;
import com.lctx9.techstore.dto.response.cart.CartResponse;

public interface CartService {
    CartResponse getCartByUserEmail(String email);
    CartResponse addToCart(String email, CartItemRequest request);
    CartResponse updateCartItemQuantity(String email, Long itemId, int quantity);
    CartResponse removeFromCart(String email, Long itemId);
    void clearCart(String email);
}
