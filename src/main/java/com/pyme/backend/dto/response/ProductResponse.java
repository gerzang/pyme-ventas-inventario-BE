package com.pyme.backend.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        Long categoryId,
        String categoryName,
        String name,
        String description,
        String sku,
        BigDecimal costPrice,
        BigDecimal salePrice,
        Integer stock,
        Integer minStock,
        boolean lowStock,
        String unitType,
        String imageUrl,
        Boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
