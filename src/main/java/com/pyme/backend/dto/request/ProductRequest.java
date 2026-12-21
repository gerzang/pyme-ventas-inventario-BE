package com.pyme.backend.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(
        Long categoryId,
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120)
        String name,
        @Size(max = 250)
        String description,
        @Size(max = 60)
        String sku,
        @DecimalMin(value = "0.00", message = "El costo no puede ser negativo")
        BigDecimal costPrice,
        @NotNull(message = "El precio de venta es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio de venta debe ser mayor a 0")
        BigDecimal salePrice,
        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,
        @Min(value = 0, message = "El stock mínimo no puede ser negativo")
        Integer minStock,
        @Size(max = 30)
        String unitType
) {
}
