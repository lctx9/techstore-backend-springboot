package com.lctx9.techstore.service.recommendation;

import com.lctx9.techstore.dto.response.product.ProductResponse;

import java.util.List;

public interface RecommendationService {
    List<ProductResponse> getSimilarProducts(Long productId, int limit);
    List<ProductResponse> getFrequentlyBoughtTogether(Long productId, int limit);
}
