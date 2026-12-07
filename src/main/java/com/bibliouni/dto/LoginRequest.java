package com.bibliouni.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record LoginRequest(
        @Schema(example = "admin@bibliouni.edu.pe")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        String email,

        @Schema(example = "Admin2026*")
        @NotBlank(message = "La contraseña es obligatoria")
        String password) {
}
