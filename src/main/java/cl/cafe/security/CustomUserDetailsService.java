package cl.cafe.security;

import cl.cafe.model.Usuario;
import cl.cafe.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UsuarioRepository usuarios;

    public CustomUserDetailsService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }
    public Usuario buscarPorCorreo(String email) {
        return usuarios.findByEmailIgnoreCaseAndActivoTrue(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales incorrectas."));
    }
    @Override
    public UserDetails loadUserByUsername(String email) {
        Usuario usuario = buscarPorCorreo(email);
        return User.withUsername(usuario.getEmail()).password(usuario.getClaveHash()).roles(usuario.getRol().name()).build();
    }
}
