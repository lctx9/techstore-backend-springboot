package com.lctx9.techstore.dto.response.promotion;

import com.lctx9.techstore.dto.response.product.ProductVariantResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlashSaleResponse {
    private Long id;
    private ProductVariantResponse productVariant;
    private BigDecimal flashPrice;
    private int quantityLimit;
    private int quantitySold;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
