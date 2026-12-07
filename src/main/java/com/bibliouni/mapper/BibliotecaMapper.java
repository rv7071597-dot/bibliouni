package com.bibliouni.mapper;

import com.bibliouni.dto.CategoriaResponse;
import com.bibliouni.dto.LibroResponse;
import com.bibliouni.dto.PrestamoResponse;
import com.bibliouni.dto.UsuarioResponse;
import com.bibliouni.model.Categoria;
import com.bibliouni.model.Libro;
import com.bibliouni.model.Prestamo;
import com.bibliouni.model.Usuario;

import java.time.LocalDate;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Convierte entidades JPA en DTOs de respuesta, para que la API nunca exponga las entidades
 * (ni datos sensibles como la contraseña).
 *
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
public final class BibliotecaMapper {

    private BibliotecaMapper() {
    }

    public static CategoriaResponse toResponse(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion());
    }

    public static LibroResponse toResponse(Libro l) {
        return new LibroResponse(l.getId(), l.getIsbn(), l.getTitulo(), l.getAutor(), l.getEditorial(),
                l.getAnioPublicacion(), l.getEjemplaresTotales(), l.getEjemplaresDisponibles(),
                l.getEjemplaresDisponibles() > 0, toResponse(l.getCategoria()));
    }

    public static UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getCodigoUniversitario(),
                u.isActivo(),
                u.getRoles().stream().map(r -> r.getNombre().name()).collect(Collectors.toCollection(TreeSet::new)),
                u.getFechaRegistro());
    }

    public static PrestamoResponse toResponse(Prestamo p) {
        return new PrestamoResponse(p.getId(), p.getUsuario().getId(), p.getUsuario().getNombre(),
                p.getLibro().getId(), p.getLibro().getTitulo(), p.getFechaPrestamo(), p.getFechaLimite(),
                p.getFechaDevolucion(), p.getEstado(), p.estaVencido(LocalDate.now()));
    }
}
