package com.bibliouni.dto;

/**
 * Respuesta del login y del refresh.
 *
 * @param accessToken  JWT para el encabezado Authorization: Bearer
 * @param refreshToken token para pedir un nuevo access token
 * @param tipo         siempre "Bearer"
 * @param expiraEn     segundos de vigencia del access token
 * @param usuario      datos del usuario autenticado
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
public record AuthResponse(String accessToken, String refreshToken, String tipo, long expiraEn,
                           UsuarioResponse usuario) {
}
