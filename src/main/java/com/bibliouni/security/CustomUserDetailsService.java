package com.bibliouni.security;

import com.bibliouni.model.Usuario;
import com.bibliouni.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga el usuario desde la base de datos para Spring Security.
 * Los roles se convierten en autoridades ROLE_ADMIN / ROLE_USUARIO.
 *
 * @author Aracely Porras León – Seguridad JWT y API REST
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("No existe un usuario con el correo " + email));
        return User.withUsername(usuario.getEmail())
                .password(usuario.getPassword())
                .disabled(!usuario.isActivo())
                .roles(usuario.getRoles().stream().map(r -> r.getNombre().name()).toArray(String[]::new))
                .build();
    }
}
