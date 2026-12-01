package cl.cafe.service;

import cl.cafe.dto.Contratos.Tokens;
import cl.cafe.model.Sesion;
import cl.cafe.repository.SesionRepository;
import cl.cafe.security.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class SesionService {
    private final long duracion;
    private final SesionRepository sesiones;
    private final JwtService jwt;
    private final CustomUserDetailsService usuarios;
    private final PasswordEncoder encoder;
    private final SecureRandom random = new SecureRandom();
    private final String hashAuxiliar;

    public SesionService(SesionRepository sesiones, JwtService jwt, CustomUserDetailsService usuarios,
            PasswordEncoder encoder, @Value("${cafe.jwt.refresh-seconds}") long duracion) {
        if (duracion < jwt.duracion() || duracion > 604800) throw new IllegalArgumentException("Duración de renovación inválida.");
        this.duracion = duracion;
        this.sesiones = sesiones;
        this.jwt = jwt;
        this.usuarios = usuarios;
        this.encoder = encoder;
        hashAuxiliar = encoder.encode(UUID.randomUUID().toString());
    }
    @Transactional
    public Tokens login(String email, String password) {
        cl.cafe.model.Usuario usuario;
        try {
            usuario = usuarios.buscarPorCorreo(email);
        } catch (UsernameNotFoundException e) {
            encoder.matches(password, hashAuxiliar);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
        }
        if (!encoder.matches(password, usuario.getClaveHash())) throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
        Instant ahora = Instant.now();
        sesiones.deleteByVenceBefore(ahora);
        Sesion sesion = new Sesion();
        sesion.setId(UUID.randomUUID().toString());
        sesion.setUsuario(usuario);
        sesion.setVence(ahora.plusSeconds(duracion));
        return rotar(sesion, ahora);
    }
    @Transactional
    public Tokens renovar(String refreshToken) {
        Instant ahora = Instant.now();
        var sesion = sesiones.bloquearRenovacion(hash(refreshToken)).filter(s -> s.getVence().isAfter(ahora)
                && s.getUsuario().isActivo()).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Renovación no válida. Inicia sesión."));
        return rotar(sesion, ahora);
    }
    @Transactional
    public void salir(String id) {
        sesiones.deleteById(id);
    }
    private Tokens rotar(Sesion sesion, Instant ahora) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sesion.setHashRenovacion(hash(refresh));
        sesiones.save(sesion);
        return new Tokens(jwt.generarToken(sesion.getUsuario().getId(), sesion.getId(), ahora),
                refresh, jwt.duracion(), UsuarioService.vista(sesion.getUsuario()));
    }
    private static String hash(String valor) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible.", e);
        }
    }
}
