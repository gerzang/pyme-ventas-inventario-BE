package com.pyme.backend.dto.response;

import com.pyme.backend.entity.MovementType;

import java.time.Instant;

public record InventoryMovementResponse(
        Long id,
        Long productId,
        String productName,
        Long userId,
        String userName,
        MovementType type,
        Integer quantity,
        Integer previousStock,
        Integer newStock,
        String reason,
        Instant createdAt
) {
}
