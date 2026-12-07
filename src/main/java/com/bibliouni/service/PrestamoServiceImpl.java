package com.bibliouni.service;

import com.bibliouni.dto.PrestamoRequest;
import com.bibliouni.dto.PrestamoResponse;
import com.bibliouni.exception.RecursoNoEncontradoException;
import com.bibliouni.exception.ReglaNegocioException;
import com.bibliouni.mapper.BibliotecaMapper;
import com.bibliouni.model.EstadoPrestamo;
import com.bibliouni.model.Libro;
import com.bibliouni.model.Prestamo;
import com.bibliouni.model.Usuario;
import com.bibliouni.repository.LibroRepository;
import com.bibliouni.repository.PrestamoRepository;
import com.bibliouni.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Reglas del préstamo:
 * <ul>
 *     <li>El usuario debe existir y estar activo.</li>
 *     <li>El libro debe tener ejemplares disponibles.</li>
 *     <li>Máximo {@value #MAXIMO_PRESTAMOS_ACTIVOS} préstamos activos por usuario.</li>
 *     <li>No se presta si el usuario tiene préstamos vencidos.</li>
 *     <li>No se presta dos veces el mismo libro al mismo usuario.</li>
 * </ul>
 * Prestar y devolver modifican el stock del libro en la misma transacción.
 *
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
@Service
public class PrestamoServiceImpl implements PrestamoService {

    public static final int MAXIMO_PRESTAMOS_ACTIVOS = 3;
    public static final int DIAS_POR_DEFECTO = 14;

    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LibroRepository libroRepository;

    public PrestamoServiceImpl(PrestamoRepository prestamoRepository, UsuarioRepository usuarioRepository,
                               LibroRepository libroRepository) {
        this.prestamoRepository = prestamoRepository;
        this.usuarioRepository = usuarioRepository;
        this.libroRepository = libroRepository;
    }

    @Override
    @Transactional
    public PrestamoResponse registrar(PrestamoRequest request) {
        LocalDate hoy = LocalDate.now();
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", request.usuarioId()));
        Libro libro = libroRepository.findById(request.libroId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Libro", request.libroId()));

        if (!usuario.isActivo()) {
            throw new ReglaNegocioException("El usuario está desactivado y no puede recibir préstamos");
        }
        if (libro.getEjemplaresDisponibles() <= 0) {
            throw new ReglaNegocioException("No hay ejemplares disponibles de «" + libro.getTitulo() + "»");
        }
        if (prestamoRepository.existsByUsuarioIdAndLibroIdAndEstado(usuario.getId(), libro.getId(), EstadoPrestamo.ACTIVO)) {
            throw new ReglaNegocioException("El usuario ya tiene prestado este libro");
        }
        if (prestamoRepository.countByUsuarioIdAndEstadoAndFechaLimiteBefore(usuario.getId(), EstadoPrestamo.ACTIVO, hoy) > 0) {
            throw new ReglaNegocioException("El usuario tiene préstamos vencidos; debe devolverlos antes de un nuevo préstamo");
        }
        if (prestamoRepository.countByUsuarioIdAndEstado(usuario.getId(), EstadoPrestamo.ACTIVO) >= MAXIMO_PRESTAMOS_ACTIVOS) {
            throw new ReglaNegocioException("El usuario alcanzó el máximo de " + MAXIMO_PRESTAMOS_ACTIVOS + " préstamos activos");
        }

        int dias = request.diasPrestamo() != null ? request.diasPrestamo() : DIAS_POR_DEFECTO;
        libro.prestarEjemplar();
        Prestamo prestamo = prestamoRepository.save(new Prestamo(usuario, libro, hoy, hoy.plusDays(dias)));
        return BibliotecaMapper.toResponse(prestamo);
    }

    @Override
    @Transactional
    public PrestamoResponse devolver(Long prestamoId) {
        Prestamo prestamo = buscar(prestamoId);
        if (prestamo.getEstado() == EstadoPrestamo.DEVUELTO) {
            throw new ReglaNegocioException("El préstamo ya fue devuelto el " + prestamo.getFechaDevolucion());
        }
        prestamo.registrarDevolucion(LocalDate.now());
        prestamo.getLibro().devolverEjemplar();
        return BibliotecaMapper.toResponse(prestamo);
    }

    @Override
    @Transactional(readOnly = true)
    public PrestamoResponse obtener(Long id) {
        return BibliotecaMapper.toResponse(buscar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoResponse> listar(EstadoPrestamo estado) {
        return prestamoRepository.listar(estado).stream().map(BibliotecaMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoResponse> vencidos() {
        return prestamoRepository.vencidos(LocalDate.now()).stream().map(BibliotecaMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoResponse> historialDeUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new RecursoNoEncontradoException("Usuario", usuarioId);
        }
        return prestamoRepository.historialDeUsuario(usuarioId).stream().map(BibliotecaMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrestamoResponse> misPrestamos(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con el correo " + email));
        return prestamoRepository.historialDeUsuario(usuario.getId()).stream().map(BibliotecaMapper::toResponse).toList();
    }

    private Prestamo buscar(Long id) {
        return prestamoRepository.buscarCompleto(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Préstamo", id));
    }
}
