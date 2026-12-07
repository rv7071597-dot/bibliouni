package com.bibliouni.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Registro de un préstamo (solo ADMIN).
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record PrestamoRequest(
        @Schema(example = "2")
        @NotNull(message = "El ID del usuario es obligatorio")
        @Positive(message = "El ID del usuario debe ser mayor que 0")
        Long usuarioId,

        @Schema(example = "3")
        @NotNull(message = "El ID del libro es obligatorio")
        @Positive(message = "El ID del libro debe ser mayor que 0")
        Long libroId,

        @Schema(example = "14", description = "Días de préstamo (1 a 30). Si se omite, son 14.")
        @Min(value = 1, message = "El préstamo debe ser de al menos 1 día")
        @Max(value = 30, message = "El préstamo no puede superar 30 días")
        Integer diasPrestamo) {
}
