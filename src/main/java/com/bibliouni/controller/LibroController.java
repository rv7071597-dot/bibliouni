package com.bibliouni.controller;

import com.bibliouni.dto.LibroRequest;
import com.bibliouni.dto.LibroResponse;
import com.bibliouni.service.LibroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
 * Catálogo de libros. Consultar: ADMIN y USUARIO. Agregar, editar y eliminar: solo ADMIN.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@Tag(name = "2. Libros", description = "Consulta: ADMIN y USUARIO · Gestión: solo ADMIN")
@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @Operation(summary = "Consultar el catálogo", description = "Filtros opcionales por texto (título o autor), categoría y disponibilidad")
    @GetMapping
    public ResponseEntity<List<LibroResponse>> buscar(
            @Parameter(description = "Texto en título o autor") @RequestParam(required = false) String texto,
            @Parameter(description = "ID de categoría") @RequestParam(required = false) Long categoriaId,
            @Parameter(description = "Solo libros con ejemplares disponibles") @RequestParam(defaultValue = "false") boolean disponibles) {
        return ResponseEntity.ok(libroService.buscar(texto, categoriaId, disponibles));
    }

    @Operation(summary = "Buscar libro por ID")
    @GetMapping("/{id}")
    public ResponseEntity<LibroResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.obtener(id));
    }

    @Operation(summary = "Agregar libro (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<LibroResponse> crear(@Valid @RequestBody LibroRequest request) {
        LibroResponse creado = libroService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(creado.id()).toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @Operation(summary = "Actualizar libro (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<LibroResponse> actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest request) {
        return ResponseEntity.ok(libroService.actualizar(id, request));
    }

    @Operation(summary = "Eliminar libro sin préstamos (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
