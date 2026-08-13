package com.lctx9.techstore.service.promotion.impl;

import com.lctx9.techstore.dto.request.promotion.FlashSaleRequest;
import com.lctx9.techstore.dto.response.product.ProductVariantResponse;
import com.lctx9.techstore.dto.response.promotion.FlashSaleResponse;
import com.lctx9.techstore.entity.product.ProductVariant;
import com.lctx9.techstore.entity.promotion.FlashSale;
import com.lctx9.techstore.exception.BadRequestException;
import com.lctx9.techstore.exception.ResourceNotFoundException;
import com.lctx9.techstore.repository.product.ProductVariantRepository;
import com.lctx9.techstore.repository.promotion.FlashSaleRepository;
import com.lctx9.techstore.service.promotion.FlashSaleService;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlashSaleServiceImpl implements FlashSaleService {

    private final FlashSaleRepository flashSaleRepository;
    private final ProductVariantRepository variantRepository;

    public FlashSaleServiceImpl(
            FlashSaleRepository flashSaleRepository,
            ProductVariantRepository variantRepository) {
        this.flashSaleRepository = flashSaleRepository;
        this.variantRepository = variantRepository;
    }

    @Override
    @Transactional
    public FlashSaleResponse createFlashSale(FlashSaleRequest request) {
        ProductVariant variant = variantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("Product variant not found: " + request.getVariantId()));

        FlashSale flashSale = FlashSale.builder()
                .productVariant(variant)
                .flashPrice(request.getFlashPrice())
                .quantityLimit(request.getQuantityLimit())
                .quantitySold(0)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();

        FlashSale saved = flashSaleRepository.save(flashSale);
        return mapToFlashSaleResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FlashSaleResponse> getActiveFlashSales() {
        return flashSaleRepository.findAllActive(LocalDateTime.now()).stream()
                .map(this::mapToFlashSaleResponse)
                .collect(Collectors.toList());
    }

    @Override
    public FlashSaleResponse purchaseFlashSaleItem(Long variantId, int quantity) {
        int maxRetries = 3;
        int attempt = 0;
        while (attempt < maxRetries) {
            try {
                return purchaseFlashSaleItemTransaction(variantId, quantity);
            } catch (ObjectOptimisticLockingFailureException e) {
                attempt++;
                if (attempt >= maxRetries) {
                    throw new BadRequestException("Flash Sale is highly requested, please try purchasing again.");
                }
                try {
                    Thread.sleep(50);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new BadRequestException("Flash Sale purchase interrupted.");
                }
            }
        }
        throw new BadRequestException("Failed to purchase Flash Sale item.");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public FlashSaleResponse purchaseFlashSaleItemTransaction(Long variantId, int quantity) {
        FlashSale flashSale = flashSaleRepository.findActiveByVariantId(variantId, LocalDateTime.now())
                .orElseThrow(() -> new BadRequestException("No active Flash Sale found for this product variant"));

        if (flashSale.getQuantitySold() + quantity > flashSale.getQuantityLimit()) {
            throw new BadRequestException("Flash Sale quantity limit exceeded. Only " + 
                    (flashSale.getQuantityLimit() - flashSale.getQuantitySold()) + " items left.");
        }

        flashSale.setQuantitySold(flashSale.getQuantitySold() + quantity);
        FlashSale saved = flashSaleRepository.save(flashSale);
        return mapToFlashSaleResponse(saved);
    }

    private FlashSaleResponse mapToFlashSaleResponse(FlashSale fs) {
        if (fs == null) return null;
        return FlashSaleResponse.builder()
                .id(fs.getId())
                .productVariant(ProductVariantResponse.builder()
                        .id(fs.getProductVariant().getId())
                        .productId(fs.getProductVariant().getProduct().getId())
                        .productName(fs.getProductVariant().getProduct().getName())
                        .sku(fs.getProductVariant().getSku())
                        .attributesJson(fs.getProductVariant().getAttributesJson())
                        .price(fs.getProductVariant().getPrice())
                        .build())
                .flashPrice(fs.getFlashPrice())
                .quantityLimit(fs.getQuantityLimit())
                .quantitySold(fs.getQuantitySold())
                .startTime(fs.getStartTime())
                .endTime(fs.getEndTime())
                .build();
    }
}
