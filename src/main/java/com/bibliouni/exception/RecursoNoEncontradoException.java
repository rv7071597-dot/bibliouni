package com.bibliouni.exception;

/**
 * El recurso buscado no existe. Se responde con 404.
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public class RecursoNoEncontradoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RecursoNoEncontradoException(String recurso, Long id) {
        super(recurso + " con ID " + id + " no existe");
    }

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
