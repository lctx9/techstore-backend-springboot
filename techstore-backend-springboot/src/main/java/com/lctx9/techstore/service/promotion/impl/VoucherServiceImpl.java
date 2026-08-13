package com.lctx9.techstore.service.promotion.impl;

import com.lctx9.techstore.dto.request.promotion.VoucherRequest;
import com.lctx9.techstore.dto.response.promotion.VoucherResponse;
import com.lctx9.techstore.entity.promotion.Voucher;
import com.lctx9.techstore.exception.BadRequestException;
import com.lctx9.techstore.exception.ResourceNotFoundException;
import com.lctx9.techstore.repository.promotion.VoucherRepository;
import com.lctx9.techstore.service.promotion.VoucherService;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepository;

    public VoucherServiceImpl(VoucherRepository voucherRepository) {
        this.voucherRepository = voucherRepository;
    }

    @Override
    @Transactional
    public VoucherResponse createVoucher(VoucherRequest request) {
        if (voucherRepository.existsByCode(request.getCode())) {
            throw new BadRequestException("Voucher code already exists: " + request.getCode());
        }

        Voucher voucher = Voucher.builder()
                .code(request.getCode().toUpperCase())
                .discountType(request.getDiscountType().toUpperCase())
                .discountValue(request.getDiscountValue())
                .minOrderAmount(request.getMinOrderAmount())
                .maxDiscountAmount(request.getMaxDiscountAmount())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .usageLimit(request.getUsageLimit())
                .usedCount(0)
                .build();

        Voucher saved = voucherRepository.save(voucher);
        return mapToVoucherResponse(saved);
    }

    @Override
    public VoucherResponse applyVoucher(String code, BigDecimal orderAmount) {
        int maxRetries = 3;
        int attempt = 0;
        while (attempt < maxRetries) {
            try {
                return applyVoucherTransaction(code, orderAmount);
            } catch (ObjectOptimisticLockingFailureException e) {
                attempt++;
                if (attempt >= maxRetries) {
                    throw new BadRequestException("System is busy, please try applying the voucher again.");
                }
                try {
                    Thread.sleep(50);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new BadRequestException("Voucher application interrupted.");
                }
            }
        }
        throw new BadRequestException("Failed to apply voucher.");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public VoucherResponse applyVoucherTransaction(String code, BigDecimal orderAmount) {
        Voucher voucher = voucherRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Voucher not found: " + code));

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(voucher.getStartDate()) || now.isAfter(voucher.getEndDate())) {
            throw new BadRequestException("Voucher is expired or not active yet");
        }

        if (orderAmount.compareTo(voucher.getMinOrderAmount()) < 0) {
            throw new BadRequestException("Order amount does not meet the minimum requirement: " + voucher.getMinOrderAmount());
        }

        if (voucher.getUsedCount() >= voucher.getUsageLimit()) {
            throw new BadRequestException("Voucher has reached its usage limit.");
        }

        voucher.setUsedCount(voucher.getUsedCount() + 1);
        Voucher saved = voucherRepository.save(voucher);
        return mapToVoucherResponse(saved);
    }

    @Override
    @Transactional
    public void releaseVoucher(String code) {
        Voucher voucher = voucherRepository.findByCode(code.toUpperCase()).orElse(null);
        if (voucher != null && voucher.getUsedCount() > 0) {
            voucher.setUsedCount(voucher.getUsedCount() - 1);
            voucherRepository.save(voucher);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<VoucherResponse> getAllVouchers() {
        return voucherRepository.findAll().stream()
                .map(this::mapToVoucherResponse)
                .collect(Collectors.toList());
    }

    private VoucherResponse mapToVoucherResponse(Voucher voucher) {
        if (voucher == null) return null;
        return VoucherResponse.builder()
                .id(voucher.getId())
                .code(voucher.getCode())
                .discountType(voucher.getDiscountType())
                .discountValue(voucher.getDiscountValue())
                .minOrderAmount(voucher.getMinOrderAmount())
                .maxDiscountAmount(voucher.getMaxDiscountAmount())
                .startDate(voucher.getStartDate())
                .endDate(voucher.getEndDate())
                .usageLimit(voucher.getUsageLimit())
                .usedCount(voucher.getUsedCount())
                .build();
    }
}
