package com.lctx9.techstore.service.recommendation.impl;

import com.lctx9.techstore.dto.response.product.BrandResponse;
import com.lctx9.techstore.dto.response.product.CategoryResponse;
import com.lctx9.techstore.dto.response.product.ProductResponse;
import com.lctx9.techstore.dto.response.product.ProductVariantResponse;
import com.lctx9.techstore.entity.product.Brand;
import com.lctx9.techstore.entity.product.Category;
import com.lctx9.techstore.entity.product.Product;
import com.lctx9.techstore.entity.product.ProductVariant;
import com.lctx9.techstore.exception.ResourceNotFoundException;
import com.lctx9.techstore.repository.product.ProductRepository;
import com.lctx9.techstore.service.recommendation.RecommendationService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    private final ProductRepository productRepository;

    public RecommendationServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getSimilarProducts(Long productId, int limit) {
        Product product = productRepository.findActiveById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        Pageable pageable = PageRequest.of(0, limit);
        List<Product> products = productRepository.findSimilarProducts(
                productId,
                product.getCategory().getId(),
                product.getBrand().getId(),
                pageable
        );

        return products.stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getFrequentlyBoughtTogether(Long productId, int limit) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        }

        Pageable pageable = PageRequest.of(0, limit);
        List<Product> products = productRepository.findFrequentlyBoughtTogether(productId, pageable);

        return products.stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    private ProductResponse mapToProductResponse(Product product) {
        if (product == null) return null;
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .basePrice(product.getBasePrice())
                .category(mapToCategoryResponse(product.getCategory()))
                .brand(mapToBrandResponse(product.getBrand()))
                .active(product.isActive())
                .deletedAt(product.getDeletedAt())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .variants(product.getVariants() != null ? product.getVariants().stream()
                        .map(this::mapToVariantResponse)
                        .collect(Collectors.toList()) : List.of())
                .build();
    }

    private CategoryResponse mapToCategoryResponse(Category category) {
        if (category == null) return null;
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .slug(category.getSlug())
                .parentCategoryId(category.getParentCategory() != null ? category.getParentCategory().getId() : null)
                .parentCategoryName(category.getParentCategory() != null ? category.getParentCategory().getName() : null)
                .build();
    }

    private BrandResponse mapToBrandResponse(Brand brand) {
        if (brand == null) return null;
        return BrandResponse.builder()
                .id(brand.getId())
                .name(brand.getName())
                .description(brand.getDescription())
                .logoUrl(brand.getLogoUrl())
                .build();
    }

    private ProductVariantResponse mapToVariantResponse(ProductVariant variant) {
        if (variant == null) return null;
        return ProductVariantResponse.builder()
                .id(variant.getId())
                .productId(variant.getProduct().getId())
                .productName(variant.getProduct().getName())
                .sku(variant.getSku())
                .attributesJson(variant.getAttributesJson())
                .price(variant.getPrice())
                .createdAt(variant.getCreatedAt())
                .updatedAt(variant.getUpdatedAt())
                .build();
    }
}
