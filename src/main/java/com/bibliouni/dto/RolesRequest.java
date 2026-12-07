package com.bibliouni.dto;

import com.bibliouni.model.NombreRol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

/**
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record RolesRequest(
        @Schema(example = "[\"USUARIO\", \"ADMIN\"]")
        @NotEmpty(message = "Debe indicar al menos un rol")
        Set<NombreRol> roles) {
}
