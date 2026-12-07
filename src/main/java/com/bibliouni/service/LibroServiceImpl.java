package com.bibliouni.service;

import com.bibliouni.dto.LibroRequest;
import com.bibliouni.dto.LibroResponse;
import com.bibliouni.exception.RecursoNoEncontradoException;
import com.bibliouni.exception.ReglaNegocioException;
import com.bibliouni.mapper.BibliotecaMapper;
import com.bibliouni.model.Categoria;
import com.bibliouni.model.EstadoPrestamo;
import com.bibliouni.model.Libro;
import com.bibliouni.repository.CategoriaRepository;
import com.bibliouni.repository.LibroRepository;
import com.bibliouni.repository.PrestamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;

/**
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
@Service
public class LibroServiceImpl implements LibroService {

    private final LibroRepository libroRepository;
    private final CategoriaRepository categoriaRepository;
    private final PrestamoRepository prestamoRepository;

    public LibroServiceImpl(LibroRepository libroRepository, CategoriaRepository categoriaRepository,
                            PrestamoRepository prestamoRepository) {
        this.libroRepository = libroRepository;
        this.categoriaRepository = categoriaRepository;
        this.prestamoRepository = prestamoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LibroResponse> buscar(String texto, Long categoriaId, boolean soloDisponibles) {
        String filtro = (texto == null || texto.isBlank()) ? null : texto.trim();
        return libroRepository.buscar(filtro, categoriaId, soloDisponibles).stream()
                .map(BibliotecaMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LibroResponse obtener(Long id) {
        return BibliotecaMapper.toResponse(buscarLibro(id));
    }

    @Override
    @Transactional
    public LibroResponse crear(LibroRequest request) {
        if (libroRepository.existsByIsbn(request.isbn())) {
            throw new ReglaNegocioException("Ya existe un libro con el ISBN " + request.isbn());
        }
        validarAnio(request.anioPublicacion());
        Categoria categoria = buscarCategoria(request.categoriaId());
        Libro libro = new Libro(request.isbn(), request.titulo().trim(), request.autor().trim(), request.editorial(),
                request.anioPublicacion(), request.ejemplaresTotales(), categoria);
        return BibliotecaMapper.toResponse(libroRepository.save(libro));
    }

    @Override
    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest request) {
        Libro libro = buscarLibro(id);
        if (libroRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new ReglaNegocioException("Ya existe otro libro con el ISBN " + request.isbn());
        }
        validarAnio(request.anioPublicacion());
        if (request.ejemplaresTotales() < libro.getEjemplaresPrestados()) {
            throw new ReglaNegocioException("No puede haber menos de " + libro.getEjemplaresPrestados()
                    + " ejemplares: esa cantidad está prestada actualmente");
        }
        libro.setIsbn(request.isbn());
        libro.setTitulo(request.titulo().trim());
        libro.setAutor(request.autor().trim());
        libro.setEditorial(request.editorial());
        libro.setAnioPublicacion(request.anioPublicacion());
        libro.setEjemplaresTotales(request.ejemplaresTotales());
        libro.setCategoria(buscarCategoria(request.categoriaId()));
        return BibliotecaMapper.toResponse(libro);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Libro libro = buscarLibro(id);
        if (prestamoRepository.countByLibroIdAndEstado(id, EstadoPrestamo.ACTIVO) > 0) {
            throw new ReglaNegocioException("No se puede eliminar: el libro tiene préstamos activos");
        }
        if (prestamoRepository.countByLibroId(id) > 0) {
            throw new ReglaNegocioException("No se puede eliminar: el libro tiene historial de préstamos");
        }
        libroRepository.delete(libro);
    }

    private Libro buscarLibro(Long id) {
        return libroRepository.buscarConCategoria(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Libro", id));
    }

    private Categoria buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
    }

    private void validarAnio(Integer anio) {
        if (anio != null && anio > Year.now().getValue()) {
            throw new ReglaNegocioException("El año de publicación no puede ser posterior al año actual");
        }
    }
}
