package com.pyme.backend.dto.request;

import com.pyme.backend.entity.MovementType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InventoryAdjustmentRequest(
        @NotNull(message = "El producto es obligatorio")
        Long productId,
        
        @NotNull(message = "El tipo de movimiento es obligatorio")
        MovementType type,

        @NotNull(message = "La cantidad es obligatoria")
        Integer quantity,

        @Size(max= 80, message = "El motivo no puede superar 80 caracteres")
        String reason
) {
}
