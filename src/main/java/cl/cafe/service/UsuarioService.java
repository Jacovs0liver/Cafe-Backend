package cl.cafe.service;

import cl.cafe.dto.Contratos.*;
import cl.cafe.model.Rol;
import cl.cafe.model.Usuario;
import cl.cafe.repository.SesionRepository;
import cl.cafe.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final SesionRepository sesiones;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, SesionRepository sesiones, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.sesiones = sesiones;
        this.encoder = encoder;
    }
    public List<UsuarioVista> listar() {
        return usuarios.findByActivoTrueOrderByIdAsc().stream().map(UsuarioService::vista).toList();
    }
    public UsuarioVista ver(Long id) {
        return vista(buscar(id));
    }
    @Transactional
    public UsuarioVista registrar(UsuarioEntrada entrada) {
        return guardar(null, entrada, Rol.CLIENTE);
    }
    @Transactional
    public UsuarioVista guardarAdmin(Long id, UsuarioEntrada entrada, Long adminId) {
        if (entrada.rol() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un rol.");
        if (adminId.equals(id) && entrada.rol() != Rol.ADMINISTRADOR)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes cambiar tu propio rol de administración.");
        return guardar(id, entrada, entrada.rol());
    }
    @Transactional
    public UsuarioVista actualizarPerfil(Long id, UsuarioEntrada entrada) {
        return guardar(id, entrada, buscar(id).getRol());
    }
    private UsuarioVista guardar(Long id, UsuarioEntrada entrada, Rol rol) {
        Usuario usuario = id == null ? new Usuario() : buscar(id);
        String run = entrada.run().trim().replace(".", "").replace("-", "").toUpperCase(Locale.ROOT);
        if (!runValido(run)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "RUN inválido.");
        String email = entrada.email().trim().toLowerCase(Locale.ROOT);
        if (!email.matches("[^@]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dominio de correo no permitido.");
        if (id == null || entrada.password() != null && !entrada.password().isEmpty()) {
            if (entrada.password() == null || entrada.password().length() < 4 || entrada.password().isBlank())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa una contraseña de 4 a 10 caracteres.");
            usuario.setClaveHash(encoder.encode(entrada.password()));
            if (id != null) sesiones.deleteByUsuarioId(id);
        }
        usuario.setRun(run);
        usuario.setEmail(email);
        usuario.setNombre(entrada.nombre().trim());
        usuario.setApellidos(entrada.apellidos().trim());
        usuario.setFechaNacimiento(entrada.fechaNacimiento());
        usuario.setRegion(entrada.region().trim());
        usuario.setComuna(entrada.comuna().trim());
        usuario.setDireccion(entrada.direccion().trim());
        usuario.setRol(rol);
        return vista(usuarios.save(usuario));
    }
    @Transactional
    public void eliminar(Long id, Long adminId) {
        if (id.equals(adminId)) throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes eliminar tu propia cuenta.");
        buscar(id).setActivo(false);
        sesiones.deleteByUsuarioId(id);
    }
    private Usuario buscar(Long id) {
        return usuarios.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
    }
    public static UsuarioVista vista(Usuario u) {
        return new UsuarioVista(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getEmail(),
                u.getFechaNacimiento(), u.getRegion(), u.getComuna(), u.getDireccion(), u.getRol());
    }
    static boolean runValido(String run) {
        if (!run.matches("[1-9][0-9]{5,7}[0-9K]")) return false;
        int suma = 0;
        for (int i = run.length() - 2, factor = 2; i >= 0; i--, factor = factor == 7 ? 2 : factor + 1)
            suma += (run.charAt(i) - '0') * factor;
        int digito = 11 - suma % 11;
        return run.charAt(run.length() - 1) == (digito == 11 ? '0' : digito == 10 ? 'K' : (char) ('0' + digito));
    }
}
