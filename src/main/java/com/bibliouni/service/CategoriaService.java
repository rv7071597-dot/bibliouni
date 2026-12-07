package com.bibliouni.service;

import com.bibliouni.dto.CategoriaRequest;
import com.bibliouni.dto.CategoriaResponse;

import java.util.List;

/**
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
public interface CategoriaService {

    List<CategoriaResponse> listar();

    CategoriaResponse crear(CategoriaRequest request);

    CategoriaResponse actualizar(Long id, CategoriaRequest request);

    void eliminar(Long id);
}
