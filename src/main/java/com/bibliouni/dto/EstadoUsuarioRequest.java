package com.bibliouni.dto;

import jakarta.validation.constraints.NotNull;

/**
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record EstadoUsuarioRequest(
        @NotNull(message = "Debe indicar si el usuario está activo")
        Boolean activo) {
}
