package com.lctx9.techstore.event;

import org.springframework.context.ApplicationEvent;

public class PaymentFailedEvent extends ApplicationEvent {
    private final Long orderId;

    public PaymentFailedEvent(Object source, Long orderId) {
        super(source);
        this.orderId = orderId;
    }

    public Long getOrderId() {
        return orderId;
    }
}
