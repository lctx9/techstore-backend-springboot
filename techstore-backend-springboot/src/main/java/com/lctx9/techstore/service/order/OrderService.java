package com.lctx9.techstore.service.order;

import com.lctx9.techstore.dto.request.order.OrderRequest;
import com.lctx9.techstore.dto.response.order.OrderResponse;
import com.lctx9.techstore.entity.order.Order;
import com.lctx9.techstore.entity.order.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponse createOrder(String email, OrderRequest request);
    OrderResponse getOrderById(String email, Long id);
    Page<OrderResponse> getMyOrders(String email, Pageable pageable);
    Page<OrderResponse> getAllOrders(Pageable pageable);
    
    // State machine updates
    void confirmOrder(Long id);
    void cancelOrderInternal(Long id); // Triggered by payment fail/timeout
    OrderResponse cancelOrder(String email, Long id); // Triggered manually by user
    OrderResponse updateOrderStatusAdmin(Long id, OrderStatus status); // Triggered by admin/manager
}
