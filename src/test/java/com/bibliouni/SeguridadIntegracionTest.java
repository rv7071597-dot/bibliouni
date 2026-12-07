package com.bibliouni;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integración de la seguridad con la aplicación completa y una base H2 en memoria
 * (se cargan los datos iniciales: admin, María, Jorge, 10 libros y 3 préstamos).
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@SpringBootTest
class SeguridadIntegracionTest {

    @Autowired
    private WebApplicationContext contexto;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    private String login(String email, String clave) throws Exception {
        String cuerpo = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + clave + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cuerpo, "$.accessToken");
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    @Test
    void sinTokenResponde401ConMensaje() throws Exception {
        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void tokenAlteradoResponde401() throws Exception {
        mockMvc.perform(get("/api/libros").header(HttpHeaders.AUTHORIZATION, "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("El token es inválido o fue alterado"));
    }

    @Test
    void credencialesIncorrectasResponden401() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@bibliouni.edu.pe\",\"password\":\"Incorrecta1\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioConsultaElCatalogo() throws Exception {
        String token = login("maria.lopez@bibliouni.edu.pe", "Maria2026*");
        mockMvc.perform(get("/api/libros").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").exists());
    }

    @Test
    void usuarioNoPuedeAgregarLibros() throws Exception {
        String token = login("maria.lopez@bibliouni.edu.pe", "Maria2026*");
        mockMvc.perform(post("/api/libros").header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"9780000000001\",\"titulo\":\"X\",\"autor\":\"Y\",\"ejemplaresTotales\":1,\"categoriaId\":1}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void adminAgregaLibro() throws Exception {
        String token = login("admin@bibliouni.edu.pe", "Admin2026*");
        mockMvc.perform(post("/api/libros").header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"9780000000002\",\"titulo\":\"Libro de prueba\",\"autor\":\"Autor\","
                                + "\"anioPublicacion\":2020,\"ejemplaresTotales\":2,\"categoriaId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(2));
    }

    @Test
    void validacionDeLibroResponde400ConDetalles() throws Exception {
        String token = login("admin@bibliouni.edu.pe", "Admin2026*");
        mockMvc.perform(post("/api/libros").header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"123\",\"titulo\":\"\",\"ejemplaresTotales\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.isbn").exists())
                .andExpect(jsonPath("$.detalles.titulo").exists());
    }

    @Test
    void usuarioVeSuHistorial() throws Exception {
        String token = login("maria.lopez@bibliouni.edu.pe", "Maria2026*");
        mockMvc.perform(get("/api/prestamos/mis-prestamos").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.libroTitulo == 'Clean Code')]").exists());
    }

    @Test
    void usuarioNoPuedeVerTodosLosPrestamos() throws Exception {
        String token = login("maria.lopez@bibliouni.edu.pe", "Maria2026*");
        mockMvc.perform(get("/api/prestamos").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden());
    }

    @Test
    void prestamoSinEjemplaresResponde409() throws Exception {
        String token = login("admin@bibliouni.edu.pe", "Admin2026*");
        // Libro 7 = "Introduction to Algorithms": su único ejemplar está prestado.
        mockMvc.perform(post("/api/prestamos").header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuarioId\":2,\"libroId\":7}"))
                .andExpect(status().isConflict());
    }

    @Test
    void refreshTokenRotaYNoSePuedeReutilizar() throws Exception {
        String cuerpo = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"jorge.salas@bibliouni.edu.pe\",\"password\":\"Jorge2026*\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String refresh = JsonPath.read(cuerpo, "$.refreshToken");
        String peticion = "{\"refreshToken\":\"" + refresh + "\"}";

        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(peticion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());
        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(peticion))
                .andExpect(status().isUnauthorized());
    }
}
