package com.bibliouni.config;

import com.bibliouni.model.Categoria;
import com.bibliouni.model.Libro;
import com.bibliouni.model.NombreRol;
import com.bibliouni.model.Prestamo;
import com.bibliouni.model.Rol;
import com.bibliouni.model.Usuario;
import com.bibliouni.repository.CategoriaRepository;
import com.bibliouni.repository.LibroRepository;
import com.bibliouni.repository.PrestamoRepository;
import com.bibliouni.repository.RolRepository;
import com.bibliouni.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

/**
 * Carga datos iniciales la primera vez que arranca la aplicación (si las tablas están vacías):
 * roles, 3 usuarios, 5 categorías, 10 libros y algunos préstamos de ejemplo.
 * Como los datos se guardan en MySQL, no se duplican en los siguientes arranques.
 *
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RolRepository rolRepository, UsuarioRepository usuarioRepository,
                           CategoriaRepository categoriaRepository, LibroRepository libroRepository,
                           PrestamoRepository prestamoRepository, PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Rol admin = rolRepository.findByNombre(NombreRol.ADMIN).orElseGet(() -> rolRepository.save(new Rol(NombreRol.ADMIN)));
        Rol usuario = rolRepository.findByNombre(NombreRol.USUARIO).orElseGet(() -> rolRepository.save(new Rol(NombreRol.USUARIO)));

        if (usuarioRepository.count() > 0) {
            return;
        }
        LOG.info("Cargando datos iniciales de BiblioUni...");

        Usuario administrador = crearUsuario("Administrador Biblioteca", "admin@bibliouni.edu.pe", "Admin2026*", "A000001", Set.of(admin));
        Usuario maria = crearUsuario("María López", "maria.lopez@bibliouni.edu.pe", "Maria2026*", "U2026001", Set.of(usuario));
        Usuario jorge = crearUsuario("Jorge Salas", "jorge.salas@bibliouni.edu.pe", "Jorge2026*", "U2026002", Set.of(usuario));

        Categoria programacion = categoriaRepository.save(new Categoria("Programación", "Lenguajes y buenas prácticas de código"));
        Categoria basesDatos = categoriaRepository.save(new Categoria("Bases de datos", "Modelado, SQL y sistemas de datos"));
        Categoria redes = categoriaRepository.save(new Categoria("Redes", "Redes de computadoras y protocolos"));
        Categoria matematica = categoriaRepository.save(new Categoria("Matemática", "Matemática discreta y algoritmos"));
        Categoria ingenieria = categoriaRepository.save(new Categoria("Ingeniería de software", "Diseño, arquitectura y patrones"));

        Libro cleanCode = libroRepository.save(new Libro("9780132350884", "Clean Code", "Robert C. Martin", "Prentice Hall", 2008, 4, programacion));
        Libro effectiveJava = libroRepository.save(new Libro("9780134685991", "Effective Java", "Joshua Bloch", "Addison-Wesley", 2018, 3, programacion));
        libroRepository.save(new Libro("9780135957059", "The Pragmatic Programmer", "David Thomas y Andrew Hunt", "Addison-Wesley", 2019, 2, programacion));
        libroRepository.save(new Libro("9781449373320", "Designing Data-Intensive Applications", "Martin Kleppmann", "O'Reilly", 2017, 2, basesDatos));
        libroRepository.save(new Libro("9780078022159", "Database System Concepts", "Abraham Silberschatz", "McGraw-Hill", 2019, 3, basesDatos));
        libroRepository.save(new Libro("9780135928615", "Computer Networking: A Top-Down Approach", "James Kurose y Keith Ross", "Pearson", 2021, 2, redes));
        Libro algoritmos = libroRepository.save(new Libro("9780262033848", "Introduction to Algorithms", "Thomas H. Cormen", "MIT Press", 2009, 1, matematica));
        libroRepository.save(new Libro("9780073383095", "Discrete Mathematics and Its Applications", "Kenneth H. Rosen", "McGraw-Hill", 2011, 2, matematica));
        libroRepository.save(new Libro("9780134757599", "Refactoring", "Martin Fowler", "Addison-Wesley", 2018, 2, ingenieria));
        libroRepository.save(new Libro("9780596007126", "Head First Design Patterns", "Eric Freeman y Elisabeth Robson", "O'Reilly", 2004, 3, ingenieria));

        LocalDate hoy = LocalDate.now();
        // María: un préstamo activo y uno ya devuelto (historial).
        prestar(maria, cleanCode, hoy.minusDays(3), hoy.plusDays(11));
        Prestamo devuelto = prestar(maria, effectiveJava, hoy.minusDays(30), hoy.minusDays(16));
        devuelto.registrarDevolucion(hoy.minusDays(18));
        effectiveJava.devolverEjemplar();
        // Jorge: préstamo vencido del único ejemplar de "Introduction to Algorithms".
        prestar(jorge, algoritmos, hoy.minusDays(20), hoy.minusDays(6));

        LOG.info("Datos iniciales listos: admin={}, usuarios de prueba={}, {}",
                administrador.getEmail(), maria.getEmail(), jorge.getEmail());
    }

    private Usuario crearUsuario(String nombre, String email, String clave, String codigo, Set<Rol> roles) {
        Usuario u = new Usuario(nombre, email, passwordEncoder.encode(clave), codigo);
        u.setRoles(new java.util.HashSet<>(roles));
        return usuarioRepository.save(u);
    }

    private Prestamo prestar(Usuario usuario, Libro libro, LocalDate desde, LocalDate hasta) {
        libro.prestarEjemplar();
        return prestamoRepository.save(new Prestamo(usuario, libro, desde, hasta));
    }
}
