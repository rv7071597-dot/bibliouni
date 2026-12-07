package com.bibliouni.repository;

import com.bibliouni.model.EstadoPrestamo;
import com.bibliouni.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    /** Cantidad de préstamos de un usuario en un estado (para el límite de préstamos activos). */
    long countByUsuarioIdAndEstado(Long usuarioId, EstadoPrestamo estado);

    /** Evita prestar dos veces el mismo libro al mismo usuario. */
    boolean existsByUsuarioIdAndLibroIdAndEstado(Long usuarioId, Long libroId, EstadoPrestamo estado);

    /** Préstamos activos de un usuario con fecha límite anterior a la indicada (vencidos). */
    long countByUsuarioIdAndEstadoAndFechaLimiteBefore(Long usuarioId, EstadoPrestamo estado, LocalDate fecha);

    long countByLibroId(Long libroId);

    long countByLibroIdAndEstado(Long libroId, EstadoPrestamo estado);

    /** Préstamo con usuario y libro cargados. */
    @Query("SELECT p FROM Prestamo p JOIN FETCH p.usuario JOIN FETCH p.libro WHERE p.id = :id")
    Optional<Prestamo> buscarCompleto(@Param("id") Long id);

    /** Historial de un usuario, del más reciente al más antiguo. */
    @Query("""
            SELECT p FROM Prestamo p JOIN FETCH p.libro JOIN FETCH p.usuario
            WHERE p.usuario.id = :usuarioId
            ORDER BY p.fechaPrestamo DESC, p.id DESC
            """)
    List<Prestamo> historialDeUsuario(@Param("usuarioId") Long usuarioId);

    /** Todos los préstamos, con filtro opcional por estado. */
    @Query("""
            SELECT p FROM Prestamo p JOIN FETCH p.libro JOIN FETCH p.usuario
            WHERE (:estado IS NULL OR p.estado = :estado)
            ORDER BY p.fechaPrestamo DESC, p.id DESC
            """)
    List<Prestamo> listar(@Param("estado") EstadoPrestamo estado);

    /** Préstamos activos cuya fecha límite ya pasó. */
    @Query("""
            SELECT p FROM Prestamo p JOIN FETCH p.libro JOIN FETCH p.usuario
            WHERE p.estado = com.bibliouni.model.EstadoPrestamo.ACTIVO AND p.fechaLimite < :hoy
            ORDER BY p.fechaLimite
            """)
    List<Prestamo> vencidos(@Param("hoy") LocalDate hoy);
}
