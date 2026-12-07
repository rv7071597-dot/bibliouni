package com.bibliouni.service;

import com.bibliouni.dto.CategoriaRequest;
import com.bibliouni.dto.CategoriaResponse;
import com.bibliouni.exception.RecursoNoEncontradoException;
import com.bibliouni.exception.ReglaNegocioException;
import com.bibliouni.mapper.BibliotecaMapper;
import com.bibliouni.model.Categoria;
import com.bibliouni.repository.CategoriaRepository;
import com.bibliouni.repository.LibroRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final LibroRepository libroRepository;

    public CategoriaServiceImpl(CategoriaRepository categoriaRepository, LibroRepository libroRepository) {
        this.categoriaRepository = categoriaRepository;
        this.libroRepository = libroRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll(Sort.by("nombre")).stream().map(BibliotecaMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        if (categoriaRepository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new ReglaNegocioException("Ya existe la categoría " + request.nombre().trim());
        }
        return BibliotecaMapper.toResponse(
                categoriaRepository.save(new Categoria(request.nombre().trim(), request.descripcion())));
    }

    @Override
    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre().trim(), id)) {
            throw new ReglaNegocioException("Ya existe la categoría " + request.nombre().trim());
        }
        categoria.setNombre(request.nombre().trim());
        categoria.setDescripcion(request.descripcion());
        return BibliotecaMapper.toResponse(categoria);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Categoría", id);
        }
        long libros = libroRepository.countByCategoriaId(id);
        if (libros > 0) {
            throw new ReglaNegocioException("No se puede eliminar: la categoría tiene " + libros + " libro(s)");
        }
        categoriaRepository.deleteById(id);
    }
}
