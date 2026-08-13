package com.lctx9.techstore.controller.inventory;

import com.lctx9.techstore.entity.inventory.Inventory;
import com.lctx9.techstore.service.inventory.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/inventory")
@PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
public class AdminInventoryController {

    private final InventoryService inventoryService;

    public AdminInventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/variant/{variantId}")
    public ResponseEntity<Inventory> getInventoryByVariantId(@PathVariable Long variantId) {
        return ResponseEntity.ok(inventoryService.getInventoryByVariantId(variantId));
    }

    @PutMapping("/variant/{variantId}")
    public ResponseEntity<Void> updateStock(
            @PathVariable Long variantId,
            @RequestParam int quantity) {
        inventoryService.updateStock(variantId, quantity);
        return ResponseEntity.ok().build();
    }
}
