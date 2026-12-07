package com.bibliouni.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro de seguridad personalizado: lee el encabezado "Authorization: Bearer &lt;token&gt;",
 * valida el JWT y autentica al usuario para esta petición (sin sesión).
 * Si el token falla, guarda el motivo para que la respuesta 401 lo explique.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /** Atributo de la petición con el motivo del fallo del token. */
    public static final String ATRIBUTO_ERROR_JWT = "bibliouni.jwt.error";
    private static final String PREFIJO = "Bearer ";

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String encabezado = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (encabezado == null || !encabezado.startsWith(PREFIJO)) {
            chain.doFilter(request, response);
            return;
        }

        String token = encabezado.substring(PREFIJO.length()).trim();
        try {
            Claims claims = jwtService.validar(token);
            String email = claims.getSubject();
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails usuario = userDetailsService.loadUserByUsername(email);
                if (usuario.isEnabled()) {
                    UsernamePasswordAuthenticationToken autenticacion =
                            new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
                    autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(autenticacion);
                } else {
                    request.setAttribute(ATRIBUTO_ERROR_JWT, "La cuenta del usuario está desactivada");
                }
            }
        } catch (ExpiredJwtException e) {
            request.setAttribute(ATRIBUTO_ERROR_JWT,
                    "El token ha expirado. Use POST /api/auth/refresh con su refresh token para obtener uno nuevo");
        } catch (UsernameNotFoundException e) {
            request.setAttribute(ATRIBUTO_ERROR_JWT, "El usuario del token ya no existe");
        } catch (JwtException | IllegalArgumentException e) {
            request.setAttribute(ATRIBUTO_ERROR_JWT, "El token es inválido o fue alterado");
        }

        chain.doFilter(request, response);
    }
}
