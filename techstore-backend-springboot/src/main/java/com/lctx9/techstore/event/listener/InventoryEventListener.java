package com.lctx9.techstore.event.listener;

import com.lctx9.techstore.entity.order.Order;
import com.lctx9.techstore.entity.order.OrderItem;
import com.lctx9.techstore.event.PaymentCompletedEvent;
import com.lctx9.techstore.event.PaymentFailedEvent;
import com.lctx9.techstore.repository.order.OrderRepository;
import com.lctx9.techstore.service.inventory.InventoryService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventListener {

    private final InventoryService inventoryService;
    private final OrderRepository orderRepository;

    public InventoryEventListener(InventoryService inventoryService, OrderRepository orderRepository) {
        this.inventoryService = inventoryService;
        this.orderRepository = orderRepository;
    }

    @EventListener
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        Order order = orderRepository.findById(event.getOrderId()).orElse(null);
        if (order != null) {
            for (OrderItem item : order.getItems()) {
                inventoryService.confirmStock(item.getProductVariant().getId(), item.getQuantity());
            }
        }
    }

    @EventListener
    public void handlePaymentFailed(PaymentFailedEvent event) {
        Order order = orderRepository.findById(event.getOrderId()).orElse(null);
        if (order != null) {
            for (OrderItem item : order.getItems()) {
                inventoryService.releaseStock(item.getProductVariant().getId(), item.getQuantity());
            }
        }
    }
}
