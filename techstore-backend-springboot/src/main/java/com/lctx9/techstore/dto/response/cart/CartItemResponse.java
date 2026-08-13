package com.lctx9.techstore.dto.response.cart;

import com.lctx9.techstore.dto.response.product.ProductVariantResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {
    private Long id;
    private ProductVariantResponse productVariant;
    private int quantity;
    private BigDecimal subTotal;
}
