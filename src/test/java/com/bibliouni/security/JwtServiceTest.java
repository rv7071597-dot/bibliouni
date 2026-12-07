package com.bibliouni.security;

import com.bibliouni.model.NombreRol;
import com.bibliouni.model.Rol;
import com.bibliouni.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias de generación y validación de tokens JWT.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
class JwtServiceTest {

    private static final String SECRETO = "Qmlibl1VbmktSURBVC1EZXNhcnJvbGxvLUNvbXBvbmVudGVzLU5lZ29jaW8tMjAyNg==";

    private Usuario usuarioAdmin() {
        Usuario u = new Usuario("Admin", "admin@test.pe", "hash", null);
        ReflectionTestUtils.setField(u, "id", 1L);
        u.setRoles(Set.of(new Rol(NombreRol.ADMIN)));
        return u;
    }

    @Test
    void generaYValidaElToken() {
        JwtService service = new JwtService(SECRETO, 60_000);

        Claims claims = service.validar(service.generarAccessToken(usuarioAdmin()));

        assertEquals("admin@test.pe", claims.getSubject());
        assertEquals(List.of("ADMIN"), claims.get("roles", List.class));
    }

    @Test
    void rechazaUnTokenExpirado() {
        JwtService service = new JwtService(SECRETO, -1_000);
        String token = service.generarAccessToken(usuarioAdmin());

        assertThrows(ExpiredJwtException.class, () -> service.validar(token));
    }

    @Test
    void rechazaUnTokenAlterado() {
        JwtService service = new JwtService(SECRETO, 60_000);
        String token = service.generarAccessToken(usuarioAdmin());
        String alterado = token.substring(0, token.length() - 4) + "abcd";

        assertThrows(JwtException.class, () -> service.validar(alterado));
    }
}
