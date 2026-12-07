package com.bibliouni.service;

import com.bibliouni.dto.AuthResponse;
import com.bibliouni.dto.LoginRequest;
import com.bibliouni.dto.RefreshTokenRequest;
import com.bibliouni.dto.RegistroRequest;
import com.bibliouni.dto.UsuarioResponse;
import com.bibliouni.exception.RecursoNoEncontradoException;
import com.bibliouni.exception.ReglaNegocioException;
import com.bibliouni.exception.TokenInvalidoException;
import com.bibliouni.mapper.BibliotecaMapper;
import com.bibliouni.model.NombreRol;
import com.bibliouni.model.RefreshToken;
import com.bibliouni.model.Rol;
import com.bibliouni.model.Usuario;
import com.bibliouni.repository.RefreshTokenRepository;
import com.bibliouni.repository.RolRepository;
import com.bibliouni.repository.UsuarioRepository;
import com.bibliouni.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

/**
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final long diasRefreshToken;

    public AuthServiceImpl(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                           RefreshTokenRepository refreshTokenRepository, PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager, JwtService jwtService,
                           @Value("${jwt.refresh-token-expiration-days}") long diasRefreshToken) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.diasRefreshToken = diasRefreshToken;
    }

    @Override
    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + email);
        }
        if (request.codigoUniversitario() != null
                && usuarioRepository.existsByCodigoUniversitario(request.codigoUniversitario())) {
            throw new ReglaNegocioException("El código universitario " + request.codigoUniversitario() + " ya está registrado");
        }
        Rol rolUsuario = rolRepository.findByNombre(NombreRol.USUARIO)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol USUARIO"));

        Usuario usuario = new Usuario(request.nombre().trim(), email,
                passwordEncoder.encode(request.password()), request.codigoUniversitario());
        Set<Rol> roles = new HashSet<>();
        roles.add(rolUsuario);
        usuario.setRoles(roles);
        return BibliotecaMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        // Lanza BadCredentialsException o DisabledException si falla (se responde 401).
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con el correo " + email));
        return emitirTokens(usuario);
    }

    @Override
    @Transactional
    public AuthResponse refrescar(RefreshTokenRequest request) {
        RefreshToken actual = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new TokenInvalidoException("El refresh token no es válido"));
        if (!actual.estaVigente(Instant.now())) {
            throw new TokenInvalidoException("El refresh token expiró o fue revocado; inicie sesión nuevamente");
        }
        Usuario usuario = actual.getUsuario();
        if (!usuario.isActivo()) {
            throw new TokenInvalidoException("La cuenta del usuario está desactivada");
        }
        actual.revocar(); // rotación: cada refresh token sirve una sola vez
        return emitirTokens(usuario);
    }

    @Override
    @Transactional
    public void cerrarSesion(String email) {
        usuarioRepository.findByEmail(email)
                .ifPresent(u -> refreshTokenRepository.revocarTodosDelUsuario(u.getId()));
    }

    private AuthResponse emitirTokens(Usuario usuario) {
        String accessToken = jwtService.generarAccessToken(usuario);
        RefreshToken refreshToken = refreshTokenRepository.save(new RefreshToken(
                generarTokenAleatorio(), usuario, Instant.now().plus(Duration.ofDays(diasRefreshToken))));
        return new AuthResponse(accessToken, refreshToken.getToken(), "Bearer",
                jwtService.getExpiracionSegundos(), BibliotecaMapper.toResponse(usuario));
    }

    /** 48 bytes aleatorios en Base64 URL = 64 caracteres. */
    private static String generarTokenAleatorio() {
        byte[] bytes = new byte[48];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
