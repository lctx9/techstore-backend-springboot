package com.lctx9.techstore.dto.request.promotion;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class FlashSaleRequest {

    @NotNull(message = "Product variant ID is required")
    private Long variantId;

    @NotNull(message = "Flash price is required")
    @Positive(message = "Flash price must be positive")
    private BigDecimal flashPrice;

    @Positive(message = "Quantity limit must be positive")
    private int quantityLimit;

    @NotNull(message = "Start date is required")
    private LocalDateTime startTime;

    @NotNull(message = "End date is required")
    private LocalDateTime endTime;
}
