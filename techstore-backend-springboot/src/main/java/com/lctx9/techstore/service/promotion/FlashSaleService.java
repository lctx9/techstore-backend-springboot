package com.lctx9.techstore.service.promotion;

import com.lctx9.techstore.dto.request.promotion.FlashSaleRequest;
import com.lctx9.techstore.dto.response.promotion.FlashSaleResponse;

import java.util.List;

public interface FlashSaleService {
    FlashSaleResponse createFlashSale(FlashSaleRequest request);
    List<FlashSaleResponse> getActiveFlashSales();
    FlashSaleResponse purchaseFlashSaleItem(Long variantId, int quantity);
}
