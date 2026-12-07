package com.bibliouni.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato único de todas las respuestas de error (incluidos 401 y 403 de seguridad).
 *
 * @param detalles errores por campo en las validaciones; vacío en los demás casos
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record ErrorResponse(LocalDateTime timestamp, int status, String error, String mensaje, String path,
                            Map<String, String> detalles) {
}
