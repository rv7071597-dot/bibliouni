package com.bibliouni.service;

import com.bibliouni.dto.PrestamoRequest;
import com.bibliouni.dto.PrestamoResponse;
import com.bibliouni.exception.RecursoNoEncontradoException;
import com.bibliouni.exception.ReglaNegocioException;
import com.bibliouni.model.Categoria;
import com.bibliouni.model.EstadoPrestamo;
import com.bibliouni.model.Libro;
import com.bibliouni.model.Prestamo;
import com.bibliouni.model.Usuario;
import com.bibliouni.repository.LibroRepository;
import com.bibliouni.repository.PrestamoRepository;
import com.bibliouni.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de las reglas de negocio de préstamos y devoluciones.
 *
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PrestamoServiceImplTest {

    @Mock
    private PrestamoRepository prestamoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private LibroRepository libroRepository;

    @InjectMocks
    private PrestamoServiceImpl service;

    private Usuario usuario;
    private Libro libro;

    @BeforeEach
    void setUp() {
        usuario = new Usuario("María López", "maria@test.pe", "hash", "U2026001");
        ReflectionTestUtils.setField(usuario, "id", 2L);
        libro = new Libro("9780132350884", "Clean Code", "Robert C. Martin", "Prentice Hall", 2008, 2,
                new Categoria("Programación", null));
        ReflectionTestUtils.setField(libro, "id", 1L);

        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario));
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void registrarDescuentaUnEjemplarYUsa14DiasPorDefecto() {
        PrestamoResponse respuesta = service.registrar(new PrestamoRequest(2L, 1L, null));

        assertEquals(1, libro.getEjemplaresDisponibles());
        assertEquals(EstadoPrestamo.ACTIVO, respuesta.estado());
        assertEquals(LocalDate.now().plusDays(14), respuesta.fechaLimite());
    }

    @Test
    void noPrestaSiNoHayEjemplares() {
        libro.prestarEjemplar();
        libro.prestarEjemplar();

        assertThrows(ReglaNegocioException.class, () -> service.registrar(new PrestamoRequest(2L, 1L, 7)));
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    void noPrestaSiAlcanzoElMaximoDeActivos() {
        when(prestamoRepository.countByUsuarioIdAndEstado(2L, EstadoPrestamo.ACTIVO))
                .thenReturn((long) PrestamoServiceImpl.MAXIMO_PRESTAMOS_ACTIVOS);

        assertThrows(ReglaNegocioException.class, () -> service.registrar(new PrestamoRequest(2L, 1L, 7)));
    }

    @Test
    void noPrestaSiTienePrestamosVencidos() {
        when(prestamoRepository.countByUsuarioIdAndEstadoAndFechaLimiteBefore(eq(2L), eq(EstadoPrestamo.ACTIVO), any()))
                .thenReturn(1L);

        assertThrows(ReglaNegocioException.class, () -> service.registrar(new PrestamoRequest(2L, 1L, 7)));
    }

    @Test
    void noPrestaAUnUsuarioDesactivado() {
        usuario.setActivo(false);

        assertThrows(ReglaNegocioException.class, () -> service.registrar(new PrestamoRequest(2L, 1L, 7)));
    }

    @Test
    void usuarioInexistenteDa404() {
        when(usuarioRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> service.registrar(new PrestamoRequest(99L, 1L, 7)));
    }

    @Test
    void devolverSumaElEjemplarYMarcaDevuelto() {
        libro.prestarEjemplar();
        Prestamo prestamo = new Prestamo(usuario, libro, LocalDate.now().minusDays(5), LocalDate.now().plusDays(9));
        when(prestamoRepository.buscarCompleto(10L)).thenReturn(Optional.of(prestamo));

        PrestamoResponse respuesta = service.devolver(10L);

        assertEquals(EstadoPrestamo.DEVUELTO, respuesta.estado());
        assertEquals(LocalDate.now(), respuesta.fechaDevolucion());
        assertEquals(2, libro.getEjemplaresDisponibles());
    }

    @Test
    void noSePuedeDevolverDosVeces() {
        Prestamo prestamo = new Prestamo(usuario, libro, LocalDate.now().minusDays(5), LocalDate.now().plusDays(9));
        prestamo.registrarDevolucion(LocalDate.now());
        when(prestamoRepository.buscarCompleto(10L)).thenReturn(Optional.of(prestamo));

        assertThrows(ReglaNegocioException.class, () -> service.devolver(10L));
    }
}
