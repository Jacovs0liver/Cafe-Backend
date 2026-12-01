package cl.cafe.security;

import cl.cafe.repository.SesionRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.Instant;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final SesionRepository sesiones;

    public JwtFilter(JwtService jwt, SesionRepository sesiones) {
        this.jwt = jwt;
        this.sesiones = sesiones;
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String ruta = request.getServletPath();
        return !ruta.startsWith("/api/v1/") || ruta.equals("/api/v1/auth/login")
                || ruta.equals("/api/v1/auth/registro") || ruta.equals("/api/v1/auth/renovar");
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String encabezado = request.getHeader("Authorization");
        if (encabezado != null) {
            try {
                if (!encabezado.startsWith("Bearer ")) throw new IllegalArgumentException();
                var claims = jwt.leerToken(encabezado.substring(7));
                if (claims.getId() == null || claims.getExpiration() == null) throw new IllegalArgumentException();
                var sesion = sesiones.findById(claims.getId()).orElseThrow(IllegalArgumentException::new);
                var usuario = sesion.getUsuario();
                if (!usuario.isActivo() || !sesion.getVence().isAfter(Instant.now())
                        || !usuario.getId().toString().equals(claims.getSubject())) throw new IllegalArgumentException();

                var principal = new Identidad(usuario.getId(), sesion.getId());
                var permisos = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(principal, null, permisos));
            } catch (JwtException | IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
                SecurityConfig.responder(response, 401, "Sesión inválida o expirada.");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    public record Identidad(Long usuarioId, String sesionId) {}
}
