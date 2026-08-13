package com.lctx9.techstore.service;

import com.lctx9.techstore.entity.promotion.Voucher;
import com.lctx9.techstore.repository.promotion.VoucherRepository;
import com.lctx9.techstore.service.promotion.VoucherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class VoucherConcurrencyTest {

    @Autowired
    private VoucherService voucherService;

    @Autowired
    private VoucherRepository voucherRepository;

    @BeforeEach
    void setUp() {
        voucherRepository.deleteAll();

        voucherRepository.save(Voucher.builder()
                .code("SALE50")
                .discountType("PERCENTAGE")
                .discountValue(BigDecimal.valueOf(50))
                .minOrderAmount(BigDecimal.valueOf(100))
                .startDate(LocalDateTime.now().minusDays(1))
                .endDate(LocalDateTime.now().plusDays(5))
                .usageLimit(5)
                .usedCount(0)
                .build());
    }

    @Test
    void applyVoucher_ConcurrentRequests_OnlyAllowsMaxLimit() throws InterruptedException {
        int numberOfThreads = 50;
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(numberOfThreads);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 0; i < numberOfThreads; i++) {
            executorService.submit(() -> {
                try {
                    latch.await();
                    voucherService.applyVoucher("SALE50", BigDecimal.valueOf(200));
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    finishLatch.countDown();
                }
            });
        }

        latch.countDown();
        finishLatch.await();
        executorService.shutdown();

        assertEquals(5, successCount.get(), "Exactly 5 voucher applications should succeed");
        assertEquals(45, failureCount.get(), "Exactly 45 voucher applications should fail due to usage limit reached");

        Voucher voucher = voucherRepository.findByCode("SALE50").orElseThrow();
        assertEquals(5, voucher.getUsedCount());
    }
}
