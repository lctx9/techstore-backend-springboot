package com.lctx9.techstore.controller.promotion;

import com.lctx9.techstore.dto.request.promotion.FlashSaleRequest;
import com.lctx9.techstore.dto.response.promotion.FlashSaleResponse;
import com.lctx9.techstore.service.promotion.FlashSaleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/flashsales")
public class FlashSaleController {

    private final FlashSaleService flashSaleService;

    public FlashSaleController(FlashSaleService flashSaleService) {
        this.flashSaleService = flashSaleService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<FlashSaleResponse> createFlashSale(@Valid @RequestBody FlashSaleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(flashSaleService.createFlashSale(request));
    }

    @GetMapping
    public ResponseEntity<List<FlashSaleResponse>> getActiveFlashSales() {
        return ResponseEntity.ok(flashSaleService.getActiveFlashSales());
    }

    @PostMapping("/purchase")
    public ResponseEntity<FlashSaleResponse> purchaseFlashSaleItem(
            @RequestParam Long variantId,
            @RequestParam int quantity) {
        return ResponseEntity.ok(flashSaleService.purchaseFlashSaleItem(variantId, quantity));
    }
}
