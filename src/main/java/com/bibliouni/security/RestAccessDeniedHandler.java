package com.bibliouni.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 403 personalizado: el usuario está autenticado pero su rol no tiene permiso.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        RespuestaErrorJson.escribir(request, response, HttpStatus.FORBIDDEN,
                "Acceso denegado: su rol no tiene permiso para esta operación");
    }
}
