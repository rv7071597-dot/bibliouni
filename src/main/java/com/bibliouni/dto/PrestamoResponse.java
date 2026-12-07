package com.bibliouni.dto;

import com.bibliouni.model.EstadoPrestamo;

import java.time.LocalDate;

/**
 * Préstamo con datos resumidos del usuario y del libro.
 *
 * @param vencido true si sigue ACTIVO y la fecha límite ya pasó
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record PrestamoResponse(Long id, Long usuarioId, String usuarioNombre, Long libroId, String libroTitulo,
                               LocalDate fechaPrestamo, LocalDate fechaLimite, LocalDate fechaDevolucion,
                               EstadoPrestamo estado, boolean vencido) {
}
