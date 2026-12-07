package com.bibliouni.repository;

import com.bibliouni.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByCodigoUniversitario(String codigoUniversitario);
}
