package com.lctx9.techstore.event.listener;

import com.lctx9.techstore.entity.order.Order;
import com.lctx9.techstore.event.OrderPlacedEvent;
import com.lctx9.techstore.event.PaymentCompletedEvent;
import com.lctx9.techstore.event.PaymentFailedEvent;
import com.lctx9.techstore.repository.order.OrderRepository;
import com.lctx9.techstore.service.order.OrderService;
import com.lctx9.techstore.service.notification.NotificationService;
import io.micrometer.core.instrument.Counter;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final NotificationService notificationService;
    private final Counter orderSuccessCounter;
    private final Counter orderCancelledCounter;

    public OrderEventListener(
            OrderService orderService,
            OrderRepository orderRepository,
            NotificationService notificationService,
            Counter orderSuccessCounter,
            Counter orderCancelledCounter) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.notificationService = notificationService;
        this.orderSuccessCounter = orderSuccessCounter;
        this.orderCancelledCounter = orderCancelledCounter;
    }

    @EventListener
    public void handleOrderPlaced(OrderPlacedEvent event) {
        Order order = event.getOrder();
        notificationService.sendOrderStatusNotification(order.getUser().getEmail(), order.getId(), "PENDING");
        orderSuccessCounter.increment();
    }

    @EventListener
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        orderService.confirmOrder(event.getOrderId());
        orderRepository.findById(event.getOrderId()).ifPresent(order -> 
            notificationService.sendOrderStatusNotification(order.getUser().getEmail(), order.getId(), "CONFIRMED")
        );
    }

    @EventListener
    public void handlePaymentFailed(PaymentFailedEvent event) {
        orderService.cancelOrderInternal(event.getOrderId());
        orderCancelledCounter.increment();
        orderRepository.findById(event.getOrderId()).ifPresent(order -> 
            notificationService.sendOrderStatusNotification(order.getUser().getEmail(), order.getId(), "CANCELLED")
        );
    }
}
