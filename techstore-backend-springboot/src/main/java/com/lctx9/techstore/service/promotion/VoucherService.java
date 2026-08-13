package com.lctx9.techstore.service.promotion;

import com.lctx9.techstore.dto.request.promotion.VoucherRequest;
import com.lctx9.techstore.dto.response.promotion.VoucherResponse;

import java.math.BigDecimal;
import java.util.List;

public interface VoucherService {
    VoucherResponse createVoucher(VoucherRequest request);
    VoucherResponse applyVoucher(String code, BigDecimal orderAmount);
    void releaseVoucher(String code);
    List<VoucherResponse> getAllVouchers();
}
