package com.lctx9.techstore.service.inventory.impl;

import com.lctx9.techstore.entity.inventory.Inventory;
import com.lctx9.techstore.entity.product.ProductVariant;
import com.lctx9.techstore.exception.BadRequestException;
import com.lctx9.techstore.exception.ResourceNotFoundException;
import com.lctx9.techstore.repository.inventory.InventoryRepository;
import com.lctx9.techstore.repository.product.ProductVariantRepository;
import com.lctx9.techstore.service.inventory.InventoryService;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductVariantRepository productVariantRepository;

    public InventoryServiceImpl(
            InventoryRepository inventoryRepository,
            ProductVariantRepository productVariantRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productVariantRepository = productVariantRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Inventory getInventoryByVariantId(Long variantId) {
        return inventoryRepository.findByProductVariantId(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for variant id: " + variantId));
    }

    @Override
    public void reserveStock(Long variantId, int quantity) {
        int maxRetries = 3;
        int attempt = 0;
        while (attempt < maxRetries) {
            try {
                reserveStockTransaction(variantId, quantity);
                return;
            } catch (ObjectOptimisticLockingFailureException e) {
                attempt++;
                if (attempt >= maxRetries) {
                    throw new BadRequestException("System is busy, please try ordering again.");
                }
                try {
                    Thread.sleep(50);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new BadRequestException("Order reservation interrupted.");
                }
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void reserveStockTransaction(Long variantId, int quantity) {
        Inventory inventory = inventoryRepository.findByProductVariantId(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for variant id: " + variantId));

        if (inventory.getQuantityAvailable() < quantity) {
            throw new BadRequestException("Insufficient stock for variant SKU: " + inventory.getProductVariant().getSku());
        }

        inventory.setQuantityAvailable(inventory.getQuantityAvailable() - quantity);
        inventory.setQuantityReserved(inventory.getQuantityReserved() + quantity);
        inventoryRepository.save(inventory);
    }

    @Override
    @Transactional
    public void confirmStock(Long variantId, int quantity) {
        Inventory inventory = getInventoryByVariantId(variantId);
        if (inventory.getQuantityReserved() < quantity) {
            throw new BadRequestException("Reserved quantity is less than confirmation quantity");
        }
        inventory.setQuantityReserved(inventory.getQuantityReserved() - quantity);
        inventoryRepository.save(inventory);
    }

    @Override
    @Transactional
    public void releaseStock(Long variantId, int quantity) {
        Inventory inventory = getInventoryByVariantId(variantId);
        if (inventory.getQuantityReserved() < quantity) {
            throw new BadRequestException("Reserved quantity is less than release quantity");
        }
        inventory.setQuantityReserved(inventory.getQuantityReserved() - quantity);
        inventory.setQuantityAvailable(inventory.getQuantityAvailable() + quantity);
        inventoryRepository.save(inventory);
    }

    @Override
    @Transactional
    public void releaseConfirmedStock(Long variantId, int quantity) {
        Inventory inventory = getInventoryByVariantId(variantId);
        inventory.setQuantityAvailable(inventory.getQuantityAvailable() + quantity);
        inventoryRepository.save(inventory);
    }

    @Override
    @Transactional
    public void updateStock(Long variantId, int totalQuantity) {
        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product variant not found"));
        
        Inventory inventory = inventoryRepository.findByProductVariantId(variantId)
                .orElseGet(() -> Inventory.builder()
                        .productVariant(variant)
                        .quantityAvailable(0)
                        .quantityReserved(0)
                        .build());
        
        inventory.setQuantityAvailable(totalQuantity);
        inventoryRepository.save(inventory);
    }
}
