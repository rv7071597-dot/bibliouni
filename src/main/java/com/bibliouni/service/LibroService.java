package com.bibliouni.service;

import com.bibliouni.dto.LibroRequest;
import com.bibliouni.dto.LibroResponse;

import java.util.List;

/**
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
public interface LibroService {

    /** Catálogo con filtros opcionales: texto (título o autor), categoría y solo disponibles. */
    List<LibroResponse> buscar(String texto, Long categoriaId, boolean soloDisponibles);

    LibroResponse obtener(Long id);

    LibroResponse crear(LibroRequest request);

    LibroResponse actualizar(Long id, LibroRequest request);

    void eliminar(Long id);
}
