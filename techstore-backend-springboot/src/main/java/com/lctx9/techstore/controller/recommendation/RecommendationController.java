package com.lctx9.techstore.controller.recommendation;

import com.lctx9.techstore.dto.response.product.ProductResponse;
import com.lctx9.techstore.service.recommendation.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/{id}/recommendations")
    public ResponseEntity<List<ProductResponse>> getSimilarProducts(
            @PathVariable Long id,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(recommendationService.getSimilarProducts(id, limit));
    }

    @GetMapping("/{id}/frequently-bought-together")
    public ResponseEntity<List<ProductResponse>> getFrequentlyBoughtTogether(
            @PathVariable Long id,
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(recommendationService.getFrequentlyBoughtTogether(id, limit));
    }
}
