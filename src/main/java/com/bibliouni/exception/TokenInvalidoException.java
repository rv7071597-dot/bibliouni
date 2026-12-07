package com.bibliouni.exception;

/**
 * Refresh token inexistente, revocado o vencido. Se responde con 401.
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public class TokenInvalidoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TokenInvalidoException(String mensaje) {
        super(mensaje);
    }
}
