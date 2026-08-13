package com.lctx9.techstore.service.product;

import com.lctx9.techstore.dto.request.product.BrandRequest;
import com.lctx9.techstore.dto.response.product.BrandResponse;

import java.util.List;

public interface BrandService {
    List<BrandResponse> getAllBrands();
    BrandResponse getBrandById(Long id);
    BrandResponse createBrand(BrandRequest request);
    BrandResponse updateBrand(Long id, BrandRequest request);
    void deleteBrand(Long id);
}
