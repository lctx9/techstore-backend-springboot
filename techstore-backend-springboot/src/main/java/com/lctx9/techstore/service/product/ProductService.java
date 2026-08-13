package com.lctx9.techstore.service.product;

import com.lctx9.techstore.dto.request.product.ProductRequest;
import com.lctx9.techstore.dto.response.product.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    Page<ProductResponse> getActiveProducts(Pageable pageable);
    Page<ProductResponse> searchProducts(Long categoryId, Long brandId, String search, Pageable pageable);
    ProductResponse getProductById(Long id);
    
    // Admin / Manager APIs
    Page<ProductResponse> getAllProductsForAdmin(Pageable pageable);
    ProductResponse createProduct(ProductRequest request);
    ProductResponse updateProduct(Long id, ProductRequest request);
    void softDeleteProduct(Long id);
}
