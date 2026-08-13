package com.lctx9.techstore.service;

import com.lctx9.techstore.entity.inventory.Inventory;
import com.lctx9.techstore.entity.product.Brand;
import com.lctx9.techstore.entity.product.Category;
import com.lctx9.techstore.entity.product.Product;
import com.lctx9.techstore.entity.product.ProductVariant;
import com.lctx9.techstore.repository.inventory.InventoryRepository;
import com.lctx9.techstore.repository.product.BrandRepository;
import com.lctx9.techstore.repository.product.CategoryRepository;
import com.lctx9.techstore.repository.product.ProductRepository;
import com.lctx9.techstore.repository.product.ProductVariantRepository;
import com.lctx9.techstore.service.inventory.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class InventoryConcurrencyTest {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductVariantRepository variantRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BrandRepository brandRepository;

    private Long variantId;

    @BeforeEach
    void setUp() {
        inventoryRepository.deleteAll();
        variantRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        brandRepository.deleteAll();

        Category category = categoryRepository.save(Category.builder().name("Laptops").slug("laptops").build());
        Brand brand = brandRepository.save(Brand.builder().name("Dell").build());
        
        Product product = productRepository.save(Product.builder()
                .name("Dell XPS 13")
                .basePrice(BigDecimal.valueOf(1000))
                .category(category)
                .brand(brand)
                .active(true)
                .build());

        ProductVariant variant = variantRepository.save(ProductVariant.builder()
                .product(product)
                .sku("DELL-XPS13-01")
                .price(BigDecimal.valueOf(1200))
                .build());

        variantId = variant.getId();

        inventoryRepository.save(Inventory.builder()
                .productVariant(variant)
                .quantityAvailable(5)
                .quantityReserved(0)
                .build());
    }

    @Test
    void reserveStock_ConcurrentRequests_OnlyAllowsMaxAvailable() throws InterruptedException {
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
                    inventoryService.reserveStock(variantId, 1);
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

        assertEquals(5, successCount.get(), "Exactly 5 reservations should succeed");
        assertEquals(45, failureCount.get(), "Exactly 45 reservations should fail due to stock depletion");

        Inventory inventory = inventoryRepository.findByProductVariantId(variantId).orElseThrow();
        assertEquals(0, inventory.getQuantityAvailable());
        assertEquals(5, inventory.getQuantityReserved());
    }
}
