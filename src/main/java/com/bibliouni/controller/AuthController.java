package com.bibliouni.controller;

import com.bibliouni.dto.AuthResponse;
import com.bibliouni.dto.LoginRequest;
import com.bibliouni.dto.RefreshTokenRequest;
import com.bibliouni.dto.RegistroRequest;
import com.bibliouni.dto.UsuarioResponse;
import com.bibliouni.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Autenticación: registro, login con JWT, renovación del token y cierre de sesión.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@Tag(name = "1. Autenticación", description = "Registro, login JWT, refresh token y logout")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Registrarse como USUARIO (público)")
    @SecurityRequirements
    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @Operation(summary = "Iniciar sesión (público)", description = "Devuelve el access token JWT y el refresh token")
    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Renovar el access token (público)", description = "El refresh token usado queda revocado y se entrega uno nuevo")
    @SecurityRequirements
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refrescar(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refrescar(request));
    }

    @Operation(summary = "Cerrar sesión", description = "Revoca todos los refresh tokens del usuario autenticado")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@AuthenticationPrincipal UserDetails principal) {
        authService.cerrarSesion(principal.getUsername());
        return ResponseEntity.noContent().build();
    }
}
