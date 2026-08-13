package com.lctx9.techstore.service.inventory;

import com.lctx9.techstore.entity.inventory.Inventory;

public interface InventoryService {
    Inventory getInventoryByVariantId(Long variantId);
    
    // Concurrency reservation operations
    void reserveStock(Long variantId, int quantity);
    void confirmStock(Long variantId, int quantity);
    void releaseStock(Long variantId, int quantity);
    void releaseConfirmedStock(Long variantId, int quantity); // For cancellation of confirmed orders
    
    // Admin operation
    void updateStock(Long variantId, int totalQuantity);
}
