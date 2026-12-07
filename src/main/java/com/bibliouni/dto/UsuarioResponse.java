package com.bibliouni.dto;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Datos públicos de un usuario (sin contraseña).
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record UsuarioResponse(Long id, String nombre, String email, String codigoUniversitario,
                              boolean activo, Set<String> roles, LocalDateTime fechaRegistro) {
}
