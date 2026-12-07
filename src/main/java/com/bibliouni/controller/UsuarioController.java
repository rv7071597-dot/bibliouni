package com.bibliouni.controller;

import com.bibliouni.dto.EstadoUsuarioRequest;
import com.bibliouni.dto.PrestamoResponse;
import com.bibliouni.dto.RolesRequest;
import com.bibliouni.dto.UsuarioAdminRequest;
import com.bibliouni.dto.UsuarioResponse;
import com.bibliouni.service.PrestamoService;
import com.bibliouni.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Gestión de cuentas de usuario. Perfil propio: cualquier usuario. Lo demás: solo ADMIN.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@Tag(name = "5. Usuarios", description = "Perfil propio: USUARIO · Gestión de cuentas y roles: solo ADMIN")
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final PrestamoService prestamoService;

    public UsuarioController(UsuarioService usuarioService, PrestamoService prestamoService) {
        this.usuarioService = usuarioService;
        this.prestamoService = prestamoService;
    }

    @Operation(summary = "Mi perfil (USUARIO o ADMIN)")
    @PreAuthorize("hasAnyRole('USUARIO', 'ADMIN')")
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> perfil(@AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(usuarioService.perfil(principal.getUsername()));
    }

    @Operation(summary = "Listar usuarios (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @Operation(summary = "Buscar usuario por ID (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.obtener(id));
    }

    @Operation(summary = "Crear usuario con roles (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioAdminRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(request));
    }

    @Operation(summary = "Cambiar roles de un usuario (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/roles")
    public ResponseEntity<UsuarioResponse> cambiarRoles(@PathVariable Long id, @Valid @RequestBody RolesRequest request,
                                                        @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(usuarioService.cambiarRoles(id, request.roles(), principal.getUsername()));
    }

    @Operation(summary = "Activar o desactivar un usuario (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioResponse> cambiarEstado(@PathVariable Long id,
                                                         @Valid @RequestBody EstadoUsuarioRequest request,
                                                         @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(usuarioService.cambiarEstado(id, request.activo(), principal.getUsername()));
    }

    @Operation(summary = "Historial de préstamos de un usuario (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/prestamos")
    public ResponseEntity<List<PrestamoResponse>> historial(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.historialDeUsuario(id));
    }
}
