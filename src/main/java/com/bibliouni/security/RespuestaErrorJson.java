package com.bibliouni.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Escribe las respuestas 401 y 403 de la capa de seguridad con el mismo formato JSON
 * que usa el resto de la API (ErrorResponse). Se usa fuera de los controladores,
 * por eso arma el JSON directamente.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
final class RespuestaErrorJson {

    private RespuestaErrorJson() {
    }

    static void escribir(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
                         String mensaje) throws IOException {
        String json = "{"
                + "\"timestamp\":\"" + LocalDateTime.now() + "\","
                + "\"status\":" + status.value() + ","
                + "\"error\":\"" + status.getReasonPhrase() + "\","
                + "\"mensaje\":\"" + escapar(mensaje) + "\","
                + "\"path\":\"" + escapar(request.getRequestURI()) + "\","
                + "\"detalles\":{}"
                + "}";
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(json);
    }

    private static String escapar(String texto) {
        return texto == null ? "" : texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
