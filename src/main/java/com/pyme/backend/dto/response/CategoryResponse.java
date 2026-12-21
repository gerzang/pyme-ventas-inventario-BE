package com.pyme.backend.dto.response;

import java.time.Instant;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        Boolean active,
        Instant createdAt
) {
}
