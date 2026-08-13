package com.lctx9.techstore.service.notification;

public interface NotificationService {
    void sendOrderStatusNotification(String email, Long orderId, String status);
}
