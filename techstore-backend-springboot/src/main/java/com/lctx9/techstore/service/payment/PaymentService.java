package com.lctx9.techstore.service.payment;

import com.lctx9.techstore.entity.payment.Payment;
import com.lctx9.techstore.entity.payment.PaymentStatus;

public interface PaymentService {
    String createPaymentRedirection(Long orderId, String provider);
    Payment processPaymentCallback(String transactionRef, PaymentStatus status);
}
