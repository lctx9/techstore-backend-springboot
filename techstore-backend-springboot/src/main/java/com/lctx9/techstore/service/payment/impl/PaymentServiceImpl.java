package com.lctx9.techstore.service.payment.impl;

import com.lctx9.techstore.entity.order.Order;
import com.lctx9.techstore.entity.payment.Payment;
import com.lctx9.techstore.entity.payment.PaymentStatus;
import com.lctx9.techstore.event.PaymentCompletedEvent;
import com.lctx9.techstore.event.PaymentFailedEvent;
import com.lctx9.techstore.exception.BadRequestException;
import com.lctx9.techstore.exception.ResourceNotFoundException;
import com.lctx9.techstore.repository.order.OrderRepository;
import com.lctx9.techstore.repository.payment.PaymentRepository;
import com.lctx9.techstore.service.payment.PaymentService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public PaymentServiceImpl(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            ApplicationEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public String createPaymentRedirection(Long orderId, String provider) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        paymentRepository.findByOrderId(orderId).ifPresent(paymentRepository::delete);

        String transactionRef = UUID.randomUUID().toString();

        Payment payment = Payment.builder()
                .order(order)
                .provider(provider)
                .status(PaymentStatus.PENDING)
                .transactionRef(transactionRef)
                .amount(order.getTotalAmount())
                .build();

        paymentRepository.save(payment);

        return "/api/v1/payments/simulate?transactionRef=" + transactionRef;
    }

    @Override
    @Transactional
    public Payment processPaymentCallback(String transactionRef, PaymentStatus status) {
        Payment payment = paymentRepository.findByTransactionRef(transactionRef)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for ref: " + transactionRef));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new BadRequestException("Payment transaction is already processed");
        }

        payment.setStatus(status);
        Payment saved = paymentRepository.save(payment);

        if (status == PaymentStatus.COMPLETED) {
            eventPublisher.publishEvent(new PaymentCompletedEvent(this, payment.getOrder().getId()));
        } else {
            eventPublisher.publishEvent(new PaymentFailedEvent(this, payment.getOrder().getId()));
        }

        return saved;
    }
}
