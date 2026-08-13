package com.lctx9.techstore.service.product.impl;

import com.lctx9.techstore.dto.request.product.ProductRequest;
import com.lctx9.techstore.dto.request.product.ProductVariantRequest;
import com.lctx9.techstore.dto.response.product.BrandResponse;
import com.lctx9.techstore.dto.response.product.CategoryResponse;
import com.lctx9.techstore.dto.response.product.ProductResponse;
import com.lctx9.techstore.dto.response.product.ProductVariantResponse;
import com.lctx9.techstore.entity.product.*;
import com.lctx9.techstore.exception.BadRequestException;
import com.lctx9.techstore.exception.ResourceNotFoundException;
import com.lctx9.techstore.repository.product.*;
import com.lctx9.techstore.service.product.ProductService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductDocumentRepository productDocumentRepository;

    public ProductServiceImpl(
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            ProductDocumentRepository productDocumentRepository) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.productDocumentRepository = productDocumentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getActiveProducts(Pageable pageable) {
        return productRepository.findAllActive(pageable).map(this::mapToProductResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(Long categoryId, Long brandId, String search, Pageable pageable) {
        if (search != null && !search.trim().isEmpty()) {
            Page<ProductDocument> docs = productDocumentRepository
                    .findByNameContainingOrDescriptionContainingAndActiveTrue(search, search, pageable);
            
            List<ProductResponse> content = new ArrayList<>();
            for (ProductDocument doc : docs.getContent()) {
                Product product = productRepository.findActiveById(Long.valueOf(doc.getId())).orElse(null);
                if (product != null) {
                    if (categoryId != null && !product.getCategory().getId().equals(categoryId)) continue;
                    if (brandId != null && !product.getBrand().getId().equals(brandId)) continue;
                    content.add(mapToProductResponse(product));
                }
            }
            return new PageImpl<>(content, pageable, docs.getTotalElements());
        }

        return productRepository.searchProducts(categoryId, brandId, search, pageable).map(this::mapToProductResponse);
    }

    @Override
    @Cacheable(value = "products", key = "#id")
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        System.out.println("Executing getProductById from Database for product id: " + id);
        Product product = productRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found or inactive"));
        return mapToProductResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProductsForAdmin(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::mapToProductResponse);
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Brand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .basePrice(request.getBasePrice())
                .category(category)
                .brand(brand)
                .active(request.isActive())
                .build();

        List<ProductVariant> variants = new ArrayList<>();
        for (ProductVariantRequest vr : request.getVariants()) {
            if (variantRepository.existsBySku(vr.getSku())) {
                throw new BadRequestException("SKU already exists: " + vr.getSku());
            }
            variants.add(ProductVariant.builder()
                    .product(product)
                    .sku(vr.getSku())
                    .attributesJson(vr.getAttributesJson())
                    .price(vr.getPrice())
                    .build());
        }

        product.setVariants(variants);
        Product saved = productRepository.save(product);

        syncToElasticsearch(saved);

        return mapToProductResponse(saved);
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (product.getDeletedAt() != null) {
            throw new BadRequestException("Cannot update soft-deleted product");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Brand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setBasePrice(request.getBasePrice());
        product.setCategory(category);
        product.setBrand(brand);
        product.setActive(request.isActive());

        List<ProductVariant> currentVariants = product.getVariants();
        Map<Long, ProductVariant> currentVariantsMap = currentVariants.stream()
                .collect(Collectors.toMap(ProductVariant::getId, v -> v));

        List<ProductVariant> updatedVariants = new ArrayList<>();

        for (ProductVariantRequest vr : request.getVariants()) {
            if (vr.getId() != null) {
                ProductVariant existing = currentVariantsMap.get(vr.getId());
                if (existing == null) {
                    throw new BadRequestException("Variant id " + vr.getId() + " does not belong to this product");
                }
                if (!existing.getSku().equals(vr.getSku()) && variantRepository.existsBySku(vr.getSku())) {
                    throw new BadRequestException("SKU already exists: " + vr.getSku());
                }
                existing.setSku(vr.getSku());
                existing.setAttributesJson(vr.getAttributesJson());
                existing.setPrice(vr.getPrice());
                updatedVariants.add(existing);
            } else {
                if (variantRepository.existsBySku(vr.getSku())) {
                    throw new BadRequestException("SKU already exists: " + vr.getSku());
                }
                updatedVariants.add(ProductVariant.builder()
                        .product(product)
                        .sku(vr.getSku())
                        .attributesJson(vr.getAttributesJson())
                        .price(vr.getPrice())
                        .build());
            }
        }

        currentVariants.clear();
        currentVariants.addAll(updatedVariants);

        Product saved = productRepository.save(product);

        syncToElasticsearch(saved);

        return mapToProductResponse(saved);
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    @Transactional
    public void softDeleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (product.getDeletedAt() != null) {
            throw new BadRequestException("Product is already deleted");
        }
        product.setDeletedAt(LocalDateTime.now());
        productRepository.save(product);

        deleteFromElasticsearch(id);
    }

    private void syncToElasticsearch(Product product) {
        try {
            ProductDocument doc = ProductDocument.builder()
                    .id(product.getId().toString())
                    .name(product.getName())
                    .description(product.getDescription())
                    .basePrice(product.getBasePrice())
                    .categoryName(product.getCategory().getName())
                    .brandName(product.getBrand().getName())
                    .active(product.isActive() && product.getDeletedAt() == null)
                    .build();
            productDocumentRepository.save(doc);
        } catch (Exception e) {
            System.err.println("Failed to sync product to Elasticsearch: " + e.getMessage());
        }
    }

    private void deleteFromElasticsearch(Long productId) {
        try {
            productDocumentRepository.deleteById(productId.toString());
        } catch (Exception e) {
            System.err.println("Failed to delete product from Elasticsearch: " + e.getMessage());
        }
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
                .variants(product.getVariants().stream()
                        .map(this::mapToVariantResponse)
                        .collect(Collectors.toList()))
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
