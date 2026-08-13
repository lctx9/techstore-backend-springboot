package com.lctx9.techstore.service.cart.impl;

import com.lctx9.techstore.dto.request.cart.CartItemRequest;
import com.lctx9.techstore.dto.response.cart.CartItemResponse;
import com.lctx9.techstore.dto.response.cart.CartResponse;
import com.lctx9.techstore.dto.response.product.ProductVariantResponse;
import com.lctx9.techstore.entity.cart.Cart;
import com.lctx9.techstore.entity.cart.CartItem;
import com.lctx9.techstore.entity.inventory.Inventory;
import com.lctx9.techstore.entity.product.ProductVariant;
import com.lctx9.techstore.entity.user.User;
import com.lctx9.techstore.exception.BadRequestException;
import com.lctx9.techstore.exception.ResourceNotFoundException;
import com.lctx9.techstore.repository.cart.CartItemRepository;
import com.lctx9.techstore.repository.cart.CartRepository;
import com.lctx9.techstore.repository.product.ProductVariantRepository;
import com.lctx9.techstore.service.cart.CartService;
import com.lctx9.techstore.service.inventory.InventoryService;
import com.lctx9.techstore.service.user.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository variantRepository;
    private final UserService userService;
    private final InventoryService inventoryService;

    public CartServiceImpl(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductVariantRepository variantRepository,
            UserService userService,
            InventoryService inventoryService) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.variantRepository = variantRepository;
        this.userService = userService;
        this.inventoryService = inventoryService;
    }

    @Override
    @Transactional
    public CartResponse getCartByUserEmail(String email) {
        Cart cart = getOrCreateCart(email);
        return mapToCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addToCart(String email, CartItemRequest request) {
        Cart cart = getOrCreateCart(email);
        ProductVariant variant = variantRepository.findById(request.getProductVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("Product variant not found"));

        Inventory inventory = inventoryService.getInventoryByVariantId(variant.getId());
        
        CartItem existingItem = cartItemRepository.findByCartIdAndProductVariantId(cart.getId(), variant.getId())
                .orElse(null);

        int newQuantity = request.getQuantity();
        if (existingItem != null) {
            newQuantity += existingItem.getQuantity();
        }

        if (inventory.getQuantityAvailable() < newQuantity) {
            throw new BadRequestException("Not enough items in stock. Available: " + inventory.getQuantityAvailable());
        }

        if (existingItem != null) {
            existingItem.setQuantity(newQuantity);
            cartItemRepository.save(existingItem);
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .productVariant(variant)
                    .quantity(request.getQuantity())
                    .build();
            cartItemRepository.save(item);
            cart.getItems().add(item);
        }

        return mapToCartResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse updateCartItemQuantity(String email, Long itemId, int quantity) {
        Cart cart = getOrCreateCart(email);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Item does not belong to your cart");
        }

        Inventory inventory = inventoryService.getInventoryByVariantId(item.getProductVariant().getId());
        if (inventory.getQuantityAvailable() < quantity) {
            throw new BadRequestException("Not enough items in stock. Available: " + inventory.getQuantityAvailable());
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return mapToCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeFromCart(String email, Long itemId) {
        Cart cart = getOrCreateCart(email);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new BadRequestException("Item does not belong to your cart");
        }

        cartItemRepository.delete(item);
        cart.getItems().remove(item);
        return mapToCartResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public void clearCart(String email) {
        Cart cart = getOrCreateCart(email);
        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart(String email) {
        return cartRepository.findByUserEmail(email)
                .orElseGet(() -> {
                    User user = userService.getUserByEmail(email);
                    Cart newCart = Cart.builder()
                            .user(user)
                            .items(new ArrayList<>())
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    private CartResponse mapToCartResponse(Cart cart) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        java.util.List<CartItemResponse> itemResponses = new ArrayList<>();

        for (CartItem item : cart.getItems()) {
            BigDecimal subTotal = item.getProductVariant().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(subTotal);

            itemResponses.add(CartItemResponse.builder()
                    .id(item.getId())
                    .productVariant(mapToVariantResponse(item.getProductVariant()))
                    .quantity(item.getQuantity())
                    .subTotal(subTotal)
                    .build());
        }

        return CartResponse.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .items(itemResponses)
                .totalAmount(totalAmount)
                .build();
    }

    private ProductVariantResponse mapToVariantResponse(ProductVariant variant) {
        return ProductVariantResponse.builder()
                .id(variant.getId())
                .productId(variant.getProduct().getId())
                .productName(variant.getProduct().getName())
                .sku(variant.getSku())
                .attributesJson(variant.getAttributesJson())
                .price(variant.getPrice())
                .createdAt(variant.getCreatedAt())
                .updatedAt(variant.getUpdatedAt())
                .build();
    }
}
