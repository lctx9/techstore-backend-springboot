package com.lctx9.techstore.service.notification.impl;

import com.lctx9.techstore.service.notification.NotificationService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationServiceImpl(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void sendOrderStatusNotification(String email, Long orderId, String status) {
        String messageContent = "Order #" + orderId + " status updated to: " + status;
        
        try {
            messagingTemplate.convertAndSend("/topic/orders/" + email, messageContent);
            System.out.println("WebSocket notification sent to /topic/orders/" + email + " -> " + messageContent);
        } catch (Exception e) {
            System.err.println("Failed to send WebSocket notification: " + e.getMessage());
        }

        String htmlEmail = """
                ------------------------------------------------------------
                EMAIL NOTIFICATION:
                To: %s
                Subject: Update for your Order #%d
                
                Hello customer,
                Your Order #%d has been successfully updated.
                New Status: [ %s ]
                
                Thank you for choosing TechMart!
                ------------------------------------------------------------
                """.formatted(email, orderId, orderId, status);
        System.out.println(htmlEmail);
    }
}
