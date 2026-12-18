package com.pyme.backend.dto.response;

import com.pyme.backend.entity.Role;

import java.time.Instant;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        Boolean active,
        Instant createdAt
) {
}
