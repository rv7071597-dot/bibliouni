package com.bibliouni.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Datos para registrar (POST) o actualizar (PUT) un libro.
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record LibroRequest(
        @Schema(example = "9780132350884", description = "ISBN-10 o ISBN-13, solo dígitos (el ISBN-10 puede terminar en X)")
        @NotBlank(message = "El ISBN es obligatorio")
        @Pattern(regexp = "^(\\d{9}[\\dX]|\\d{13})$", message = "El ISBN debe tener 10 o 13 dígitos")
        String isbn,

        @Schema(example = "Clean Code")
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no debe superar 150 caracteres")
        String titulo,

        @Schema(example = "Robert C. Martin")
        @NotBlank(message = "El autor es obligatorio")
        @Size(max = 100, message = "El autor no debe superar 100 caracteres")
        String autor,

        @Schema(example = "Prentice Hall")
        @Size(max = 100, message = "La editorial no debe superar 100 caracteres")
        String editorial,

        @Schema(example = "2008")
        @Min(value = 1450, message = "El año de publicación no es válido")
        @Max(value = 2100, message = "El año de publicación no es válido")
        Integer anioPublicacion,

        @Schema(example = "4")
        @NotNull(message = "Los ejemplares totales son obligatorios")
        @Min(value = 1, message = "Debe haber al menos 1 ejemplar")
        @Max(value = 500, message = "No se permiten más de 500 ejemplares por título")
        Integer ejemplaresTotales,

        @Schema(example = "1")
        @NotNull(message = "La categoría es obligatoria")
        @Positive(message = "El ID de la categoría debe ser mayor que 0")
        Long categoriaId) {
}
