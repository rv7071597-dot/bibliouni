package com.bibliouni.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record RefreshTokenRequest(
        @NotBlank(message = "El refresh token es obligatorio")
        String refreshToken) {
}
