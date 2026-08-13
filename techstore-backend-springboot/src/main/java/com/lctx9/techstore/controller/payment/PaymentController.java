package com.lctx9.techstore.controller.payment;

import com.lctx9.techstore.entity.payment.Payment;
import com.lctx9.techstore.entity.payment.PaymentStatus;
import com.lctx9.techstore.service.payment.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create")
    public ResponseEntity<String> createPayment(
            @RequestParam Long orderId,
            @RequestParam(defaultValue = "VNPAY_MOCK") String provider) {
        String redirectUrl = paymentService.createPaymentRedirection(orderId, provider);
        return ResponseEntity.ok(redirectUrl);
    }

    @GetMapping(value = "/simulate", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> simulatePaymentPage(@RequestParam String transactionRef) {
        String html = """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Mock Payment Sandbox Gateway</title>
                    <style>
                        body { font-family: Arial, sans-serif; background-color: #f4f6f9; display: flex; align-items: center; justify-content: center; height: 100vh; margin: 0; }
                        .card { background: white; padding: 40px; border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.08); text-align: center; max-width: 400px; width: 100%; }
                        h2 { color: #1e293b; margin-bottom: 8px; }
                        p { color: #64748b; margin-bottom: 24px; font-size: 14px; word-break: break-all; }
                        .btn { display: block; width: 100%; padding: 12px; margin-bottom: 12px; border: none; border-radius: 6px; font-size: 16px; font-weight: bold; cursor: pointer; transition: background 0.2s; }
                        .btn-success { background-color: #10b981; color: white; }
                        .btn-success:hover { background-color: #059669; }
                        .btn-fail { background-color: #ef4444; color: white; }
                        .btn-fail:hover { background-color: #dc2626; }
                    </style>
                </head>
                <body>
                    <div class="card">
                        <h2>Sandbox Payment Portal</h2>
                        <p>Transaction Reference: <br><strong>%s</strong></p>
                        <form action="/api/v1/payments/callback" method="POST">
                            <input type="hidden" name="transactionRef" value="%s" />
                            <button type="submit" name="status" value="COMPLETED" class="btn btn-success">COMPLETED (Success)</button>
                            <button type="submit" name="status" value="FAILED" class="btn btn-fail">FAILED (Error)</button>
                        </form>
                    </div>
                </body>
                </html>
                """.formatted(transactionRef, transactionRef);

        return ResponseEntity.ok(html);
    }

    @PostMapping(value = "/callback", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<Void> processCallback(
            @RequestParam String transactionRef,
            @RequestParam PaymentStatus status) {
        Payment payment = paymentService.processPaymentCallback(transactionRef, status);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("http://localhost:5173/order-success?orderId=" + payment.getOrder().getId()))
                .build();
    }
}
