package com.bibliouni.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 401 personalizado: falta el token o no es válido.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        Object motivo = request.getAttribute(JwtAuthenticationFilter.ATRIBUTO_ERROR_JWT);
        String mensaje = motivo != null
                ? motivo.toString()
                : "Debe iniciar sesión: envíe el encabezado Authorization: Bearer <token>";
        RespuestaErrorJson.escribir(request, response, HttpStatus.UNAUTHORIZED, mensaje);
    }
}
