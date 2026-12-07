package com.bibliouni.repository;

import com.bibliouni.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
public interface LibroRepository extends JpaRepository<Libro, Long> {

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    long countByCategoriaId(Long categoriaId);

    /** Libro con su categoría cargada en una sola consulta. */
    @Query("SELECT l FROM Libro l JOIN FETCH l.categoria WHERE l.id = :id")
    Optional<Libro> buscarConCategoria(@Param("id") Long id);

    /**
     * Búsqueda del catálogo con filtros opcionales (consulta JPQL personalizada).
     *
     * @param texto        busca en título o autor (null = sin filtro)
     * @param categoriaId  filtra por categoría (null = todas)
     * @param soloDisponibles true = solo libros con ejemplares disponibles
     */
    @Query("""
            SELECT l FROM Libro l JOIN FETCH l.categoria c
            WHERE (:texto IS NULL
                   OR LOWER(l.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
                   OR LOWER(l.autor)  LIKE LOWER(CONCAT('%', :texto, '%')))
              AND (:categoriaId IS NULL OR c.id = :categoriaId)
              AND (:soloDisponibles = false OR l.ejemplaresDisponibles > 0)
            ORDER BY l.titulo
            """)
    List<Libro> buscar(@Param("texto") String texto,
                       @Param("categoriaId") Long categoriaId,
                       @Param("soloDisponibles") boolean soloDisponibles);
}
