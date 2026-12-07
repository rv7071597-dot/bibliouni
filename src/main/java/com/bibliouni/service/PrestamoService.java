package com.bibliouni.service;

import com.bibliouni.dto.PrestamoRequest;
import com.bibliouni.dto.PrestamoResponse;
import com.bibliouni.model.EstadoPrestamo;

import java.util.List;

/**
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
public interface PrestamoService {

    /** Registra un préstamo y descuenta un ejemplar (solo ADMIN). */
    PrestamoResponse registrar(PrestamoRequest request);

    /** Registra la devolución y devuelve el ejemplar al stock (solo ADMIN). */
    PrestamoResponse devolver(Long prestamoId);

    PrestamoResponse obtener(Long id);

    List<PrestamoResponse> listar(EstadoPrestamo estado);

    List<PrestamoResponse> vencidos();

    List<PrestamoResponse> historialDeUsuario(Long usuarioId);

    /** Historial del usuario autenticado. */
    List<PrestamoResponse> misPrestamos(String email);
}
