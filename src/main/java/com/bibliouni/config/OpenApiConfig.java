package com.bibliouni.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger con autenticación Bearer: botón "Authorize" para pegar el access token.
 *
 * @author Grisel Merino Garcia – Validaciones, errores y documentación
 */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA = "bearerAuth";

    @Bean
    public OpenAPI bibliouniOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("BiblioUni API")
                        .version("1.0.0")
                        .description("API REST segura para la gestión de bibliotecas universitarias: libros, usuarios, "
                                + "préstamos y devoluciones. Autenticación JWT y roles ADMIN / USUARIO.\n\n"
                                + "1) Ejecute POST /api/auth/login  2) Copie el accessToken  3) Pulse Authorize y péguelo."))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA))
                .components(new Components().addSecuritySchemes(ESQUEMA, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Pegue solo el accessToken (sin la palabra Bearer)")));
    }
}
