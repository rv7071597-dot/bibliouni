package com.bibliouni.model;

/**
 * Estado de un préstamo. Un préstamo ACTIVO cuya fecha límite ya pasó se informa como vencido.
 *
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
public enum EstadoPrestamo {
    ACTIVO,
    DEVUELTO
}
