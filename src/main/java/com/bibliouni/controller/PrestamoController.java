package com.bibliouni.controller;

import com.bibliouni.dto.PrestamoRequest;
import com.bibliouni.dto.PrestamoResponse;
import com.bibliouni.model.EstadoPrestamo;
import com.bibliouni.service.PrestamoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Préstamos y devoluciones. Registrar y devolver: solo ADMIN. Historial propio: cualquier usuario.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@Tag(name = "4. Préstamos", description = "Registro y devolución: solo ADMIN · Historial propio: USUARIO")
@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @Operation(summary = "Mi historial de préstamos (USUARIO o ADMIN)")
    @PreAuthorize("hasAnyRole('USUARIO', 'ADMIN')")
    @GetMapping("/mis-prestamos")
    public ResponseEntity<List<PrestamoResponse>> misPrestamos(@AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(prestamoService.misPrestamos(principal.getUsername()));
    }

    @Operation(summary = "Registrar préstamo (ADMIN)", description = "Descuenta un ejemplar del libro")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<PrestamoResponse> registrar(@Valid @RequestBody PrestamoRequest request) {
        PrestamoResponse creado = prestamoService.registrar(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @Operation(summary = "Registrar devolución (ADMIN)", description = "Devuelve el ejemplar al stock")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/devolucion")
    public ResponseEntity<PrestamoResponse> devolver(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.devolver(id));
    }

    @Operation(summary = "Listar préstamos (ADMIN)", description = "Filtro opcional por estado: ACTIVO o DEVUELTO")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<PrestamoResponse>> listar(@RequestParam(required = false) EstadoPrestamo estado) {
        return ResponseEntity.ok(prestamoService.listar(estado));
    }

    @Operation(summary = "Préstamos vencidos (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/vencidos")
    public ResponseEntity<List<PrestamoResponse>> vencidos() {
        return ResponseEntity.ok(prestamoService.vencidos());
    }

    @Operation(summary = "Buscar préstamo por ID (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<PrestamoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(prestamoService.obtener(id));
    }
}
