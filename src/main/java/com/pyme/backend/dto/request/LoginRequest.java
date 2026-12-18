package com.pyme.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank
        @Email(message = "El email debe tener un formato válido")
        String email,

        @NotBlank
        String password
) {
}
