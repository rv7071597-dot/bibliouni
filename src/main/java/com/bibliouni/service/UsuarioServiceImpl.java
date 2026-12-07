package com.bibliouni.service;

import com.bibliouni.dto.UsuarioAdminRequest;
import com.bibliouni.dto.UsuarioResponse;
import com.bibliouni.exception.RecursoNoEncontradoException;
import com.bibliouni.exception.ReglaNegocioException;
import com.bibliouni.mapper.BibliotecaMapper;
import com.bibliouni.model.NombreRol;
import com.bibliouni.model.Rol;
import com.bibliouni.model.Usuario;
import com.bibliouni.repository.RolRepository;
import com.bibliouni.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author Rodrigo Pichilingue Valverde – Persistencia y lógica de negocio
 */
@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                              PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll(Sort.by("id")).stream().map(BibliotecaMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return BibliotecaMapper.toResponse(buscar(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse perfil(String email) {
        return BibliotecaMapper.toResponse(usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un usuario con el correo " + email)));
    }

    @Override
    @Transactional
    public UsuarioResponse crear(UsuarioAdminRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + email);
        }
        if (request.codigoUniversitario() != null
                && usuarioRepository.existsByCodigoUniversitario(request.codigoUniversitario())) {
            throw new ReglaNegocioException("El código universitario " + request.codigoUniversitario() + " ya está registrado");
        }
        Usuario usuario = new Usuario(request.nombre().trim(), email,
                passwordEncoder.encode(request.password()), request.codigoUniversitario());
        usuario.setRoles(buscarRoles(request.roles()));
        return BibliotecaMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarRoles(Long id, Set<NombreRol> roles, String emailAdmin) {
        Usuario usuario = buscar(id);
        if (usuario.getEmail().equals(emailAdmin) && !roles.contains(NombreRol.ADMIN)) {
            throw new ReglaNegocioException("No puede quitarse a sí mismo el rol ADMIN");
        }
        usuario.setRoles(buscarRoles(roles));
        return BibliotecaMapper.toResponse(usuario);
    }

    @Override
    @Transactional
    public UsuarioResponse cambiarEstado(Long id, boolean activo, String emailAdmin) {
        Usuario usuario = buscar(id);
        if (usuario.getEmail().equals(emailAdmin) && !activo) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta");
        }
        usuario.setActivo(activo);
        return BibliotecaMapper.toResponse(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    private Set<Rol> buscarRoles(Set<NombreRol> nombres) {
        Set<Rol> roles = new HashSet<>();
        for (NombreRol nombre : nombres) {
            roles.add(rolRepository.findByNombre(nombre)
                    .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol " + nombre)));
        }
        return roles;
    }
}
