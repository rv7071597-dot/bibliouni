package com.bibliouni.exception;

/**
 * La operación incumple una regla del negocio o un dato duplicado. Se responde con 409.
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
