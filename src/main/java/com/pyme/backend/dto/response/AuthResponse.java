package com.pyme.backend.dto.response;

import com.pyme.backend.entity.Role;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Long expiresIn,
        String name,
        Role role
) {
}
