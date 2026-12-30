package com.pyme.backend.dto.response;

import com.pyme.backend.entity.SaleStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record SaleResponse(
        Long id,
        Long customerId,
        Long userId,
        String userName,
        Long discountRuleId,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal total,
        String paymentMethod,
        SaleStatus status,
        Instant createdAt,
        List<SaleItemResponse> items
) {
}
