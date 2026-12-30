package com.pyme.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateSaleRequest(
        Long customerId,

        @NotBlank(message = "El método de pago es obligatorio")
        @Size(max = 50)
        String paymentMethod,
        @NotEmpty(message = "La venta debe incluir al menos un producto")
        @Valid
        List<SaleItemRequest> items
) {
}
