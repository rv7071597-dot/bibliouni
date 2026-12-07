package com.bibliouni.service;

import com.bibliouni.dto.UsuarioAdminRequest;
import com.bibliouni.dto.UsuarioResponse;
import com.bibliouni.model.NombreRol;

import java.util.List;
import java.util.Set;

/**
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
public interface UsuarioService {

    List<UsuarioResponse> listar();

    UsuarioResponse obtener(Long id);

    UsuarioResponse perfil(String email);

    /** Alta de usuario por un ADMIN con los roles indicados. */
    UsuarioResponse crear(UsuarioAdminRequest request);

    /** Reemplaza los roles de un usuario (relación muchos a muchos). */
    UsuarioResponse cambiarRoles(Long id, Set<NombreRol> roles, String emailAdmin);

    UsuarioResponse cambiarEstado(Long id, boolean activo, String emailAdmin);
}
