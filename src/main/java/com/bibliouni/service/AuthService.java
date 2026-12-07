package com.bibliouni.service;

import com.bibliouni.dto.AuthResponse;
import com.bibliouni.dto.LoginRequest;
import com.bibliouni.dto.RefreshTokenRequest;
import com.bibliouni.dto.RegistroRequest;
import com.bibliouni.dto.UsuarioResponse;

/**
 * Registro, inicio de sesión, renovación de tokens y cierre de sesión.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
public interface AuthService {

    UsuarioResponse registrar(RegistroRequest request);

    AuthResponse login(LoginRequest request);

    /** Rota el refresh token: invalida el recibido y entrega uno nuevo junto con un access token nuevo. */
    AuthResponse refrescar(RefreshTokenRequest request);

    /** Revoca todos los refresh tokens del usuario. */
    void cerrarSesion(String email);
}
