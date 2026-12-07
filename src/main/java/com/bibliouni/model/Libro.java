package com.bibliouni.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.ArrayList;
import java.util.List;

/**
 * Libro del catálogo. Pertenece a una {@link Categoria} (N:1) y puede tener muchos {@link Prestamo} (1:N).
 * Controla sus ejemplares totales y disponibles.
 *
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 13)
    private String isbn;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 100)
    private String autor;

    @Column(length = 100)
    private String editorial;

    @Column(name = "anio_publicacion")
    private Integer anioPublicacion;

    @Column(name = "ejemplares_totales", nullable = false)
    private int ejemplaresTotales;

    @Column(name = "ejemplares_disponibles", nullable = false)
    private int ejemplaresDisponibles;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @OneToMany(mappedBy = "libro")
    private List<Prestamo> prestamos = new ArrayList<>();

    /** Bloqueo optimista: evita que dos préstamos simultáneos dejen el stock inconsistente. */
    @Version
    private Long version;

    protected Libro() {
    }

    public Libro(String isbn, String titulo, String autor, String editorial, Integer anioPublicacion,
                 int ejemplaresTotales, Categoria categoria) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anioPublicacion = anioPublicacion;
        this.ejemplaresTotales = ejemplaresTotales;
        this.ejemplaresDisponibles = ejemplaresTotales;
        this.categoria = categoria;
    }

    /** Resta un ejemplar al prestarse. La validación de stock la hace el servicio. */
    public void prestarEjemplar() {
        this.ejemplaresDisponibles--;
    }

    /** Suma un ejemplar al devolverse. */
    public void devolverEjemplar() {
        this.ejemplaresDisponibles++;
    }

    public int getEjemplaresPrestados() {
        return ejemplaresTotales - ejemplaresDisponibles;
    }

    public Long getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public Integer getAnioPublicacion() {
        return anioPublicacion;
    }

    public void setAnioPublicacion(Integer anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public int getEjemplaresTotales() {
        return ejemplaresTotales;
    }

    /** Cambia el total y recalcula los disponibles manteniendo los ejemplares prestados. */
    public void setEjemplaresTotales(int nuevosTotales) {
        int prestados = getEjemplaresPrestados();
        this.ejemplaresTotales = nuevosTotales;
        this.ejemplaresDisponibles = nuevosTotales - prestados;
    }

    public int getEjemplaresDisponibles() {
        return ejemplaresDisponibles;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public List<Prestamo> getPrestamos() {
        return prestamos;
    }
}
