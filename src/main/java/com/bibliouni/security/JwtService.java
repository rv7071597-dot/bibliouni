package com.bibliouni.security;

import com.bibliouni.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

/**
 * Genera y valida los access tokens JWT (firmados con HMAC-SHA256).
 * El token lleva el correo como subject, el ID, el nombre y los roles del usuario.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@Service
public class JwtService {

    private static final String EMISOR = "bibliouni";

    private final SecretKey clave;
    private final long expiracionMs;

    public JwtService(@Value("${jwt.secret}") String secretoBase64,
                      @Value("${jwt.access-token-expiration-ms}") long expiracionMs) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretoBase64));
        this.expiracionMs = expiracionMs;
    }

    public String generarAccessToken(Usuario usuario) {
        Date ahora = new Date();
        List<String> roles = usuario.getRoles().stream().map(r -> r.getNombre().name()).sorted().toList();
        return Jwts.builder()
                .issuer(EMISOR)
                .subject(usuario.getEmail())
                .claim("uid", usuario.getId())
                .claim("nombre", usuario.getNombre())
                .claim("roles", roles)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expiracionMs))
                .signWith(clave)
                .compact();
    }

    /**
     * Verifica firma, emisor y expiración.
     *
     * @throws io.jsonwebtoken.ExpiredJwtException si el token expiró
     * @throws io.jsonwebtoken.JwtException         si es inválido o fue alterado
     */
    public Claims validar(String token) {
        return Jwts.parser()
                .verifyWith(clave)
                .requireIssuer(EMISOR)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Vigencia del access token en segundos (se informa al cliente). */
    public long getExpiracionSegundos() {
        return expiracionMs / 1000;
    }
}
