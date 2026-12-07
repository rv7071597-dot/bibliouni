package com.bibliouni.dto;

/**
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record LibroResponse(Long id, String isbn, String titulo, String autor, String editorial,
                            Integer anioPublicacion, int ejemplaresTotales, int ejemplaresDisponibles,
                            boolean disponible, CategoriaResponse categoria) {
}
