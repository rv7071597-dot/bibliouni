package com.bibliouni.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record CategoriaRequest(
        @Schema(example = "Inteligencia Artificial")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre no debe superar 60 caracteres")
        String nombre,

        @Schema(example = "Aprendizaje automático y redes neuronales")
        @Size(max = 200, message = "La descripción no debe superar 200 caracteres")
        String descripcion) {
}
