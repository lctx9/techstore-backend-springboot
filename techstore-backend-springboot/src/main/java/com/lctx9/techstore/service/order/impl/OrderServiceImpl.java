package com.lctx9.techstore.service.order.impl;

import com.lctx9.techstore.dto.request.order.OrderRequest;
import com.lctx9.techstore.dto.response.order.OrderItemResponse;
import com.lctx9.techstore.dto.response.order.OrderResponse;
import com.lctx9.techstore.dto.response.product.ProductVariantResponse;
import com.lctx9.techstore.entity.cart.Cart;
import com.lctx9.techstore.entity.cart.CartItem;
import com.lctx9.techstore.entity.order.Order;
import com.lctx9.techstore.entity.order.OrderItem;
import com.lctx9.techstore.entity.order.OrderStatus;
import com.lctx9.techstore.entity.user.User;
import com.lctx9.techstore.exception.BadRequestException;
import com.lctx9.techstore.exception.ResourceNotFoundException;
import com.lctx9.techstore.repository.cart.CartRepository;
import com.lctx9.techstore.repository.order.OrderItemRepository;
import com.lctx9.techstore.repository.order.OrderRepository;
import com.lctx9.techstore.service.cart.CartService;
import com.lctx9.techstore.service.inventory.InventoryService;
import com.lctx9.techstore.service.order.OrderService;
import com.lctx9.techstore.service.user.UserService;
import com.lctx9.techstore.event.OrderPlacedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final CartRepository cartRepository;
    private final UserService userService;
    private final InventoryService inventoryService;
    private final ApplicationEventPublisher eventPublisher;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartService cartService,
            CartRepository cartRepository,
            UserService userService,
            InventoryService inventoryService,
            ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.userService = userService;
        this.inventoryService = inventoryService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OrderResponse createOrder(String email, OrderRequest request) {
        Cart cart = cartRepository.findByUserEmail(email)
                .orElseThrow(() -> new BadRequestException("Your cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Your cart is empty");
        }

        User user = userService.getUserByEmail(email);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .shippingAddress(request.getShippingAddress())
                .totalAmount(BigDecimal.ZERO)
                .build();

        for (CartItem item : cart.getItems()) {
            inventoryService.reserveStock(item.getProductVariant().getId(), item.getQuantity());

            BigDecimal price = item.getProductVariant().getPrice();
            BigDecimal subTotal = price.multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(subTotal);

            orderItems.add(OrderItem.builder()
                    .order(order)
                    .productVariant(item.getProductVariant())
                    .quantity(item.getQuantity())
                    .price(price)
                    .build());
        }

        order.setTotalAmount(totalAmount);
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);

        cartService.clearCart(email);

        eventPublisher.publishEvent(new OrderPlacedEvent(this, savedOrder));

        return mapToOrderResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(String email, Long id) {
        Order order = orderRepository.findByIdAndUserEmail(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found or you do not have access"));
        return mapToOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getMyOrders(String email, Pageable pageable) {
        return orderRepository.findByUserEmail(email, pageable).map(this::mapToOrderResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable).map(this::mapToOrderResponse);
    }

    @Override
    @Transactional
    public void confirmOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        validateStateTransition(order.getStatus(), OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void cancelOrderInternal(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        validateStateTransition(order.getStatus(), OrderStatus.CANCELLED);
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(String email, Long id) {
        Order order = orderRepository.findByIdAndUserEmail(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        validateStateTransition(order.getStatus(), OrderStatus.CANCELLED);
        
        OrderStatus oldStatus = order.getStatus();
        for (OrderItem item : order.getItems()) {
            if (oldStatus == OrderStatus.PENDING) {
                inventoryService.releaseStock(item.getProductVariant().getId(), item.getQuantity());
            } else if (oldStatus == OrderStatus.CONFIRMED) {
                inventoryService.releaseConfirmedStock(item.getProductVariant().getId(), item.getQuantity());
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);
        return mapToOrderResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatusAdmin(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        validateStateTransition(order.getStatus(), status);

        if (status == OrderStatus.CANCELLED) {
            OrderStatus oldStatus = order.getStatus();
            for (OrderItem item : order.getItems()) {
                if (oldStatus == OrderStatus.PENDING) {
                    inventoryService.releaseStock(item.getProductVariant().getId(), item.getQuantity());
                } else if (oldStatus == OrderStatus.CONFIRMED) {
                    inventoryService.releaseConfirmedStock(item.getProductVariant().getId(), item.getQuantity());
                }
            }
        }

        order.setStatus(status);
        Order saved = orderRepository.save(order);
        return mapToOrderResponse(saved);
    }

    private void validateStateTransition(OrderStatus current, OrderStatus next) {
        if (current == next) return;

        boolean valid = false;
        switch (current) {
            case PENDING -> valid = (next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED);
            case CONFIRMED -> valid = (next == OrderStatus.SHIPPED || next == OrderStatus.CANCELLED);
            case SHIPPED -> valid = (next == OrderStatus.DELIVERED);
            case DELIVERED, CANCELLED -> valid = false;
        }

        if (!valid) {
            throw new BadRequestException("Invalid state transition from " + current + " to " + next);
        }
    }

    private OrderResponse mapToOrderResponse(Order order) {
        if (order == null) return null;
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(order.getItems().stream()
                        .map(this::mapToOrderItemResponse)
                        .collect(Collectors.toList()))
                .build();
    }

    private OrderItemResponse mapToOrderItemResponse(OrderItem item) {
        if (item == null) return null;
        return OrderItemResponse.builder()
                .id(item.getId())
                .productVariant(ProductVariantResponse.builder()
                        .id(item.getProductVariant().getId())
                        .productId(item.getProductVariant().getProduct().getId())
                        .productName(item.getProductVariant().getProduct().getName())
                        .sku(item.getProductVariant().getSku())
                        .price(item.getProductVariant().getPrice())
                        .attributesJson(item.getProductVariant().getAttributesJson())
                        .build())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .build();
    }
}
