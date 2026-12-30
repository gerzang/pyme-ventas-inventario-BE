package com.pyme.backend.dto.response;

import java.math.BigDecimal;

public record SaleItemResponse(
        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal unitPriceSnapshot,
        BigDecimal lineTotal
) {
}
