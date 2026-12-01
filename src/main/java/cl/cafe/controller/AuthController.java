package cl.cafe.controller;

import cl.cafe.dto.Contratos.*;
import cl.cafe.security.JwtFilter.Identidad;
import cl.cafe.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final SesionService sesiones;
    private final UsuarioService usuarios;

    public AuthController(SesionService sesiones, UsuarioService usuarios) {
        this.sesiones = sesiones;
        this.usuarios = usuarios;
    }
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar Cliente (el servidor determina el rol)")
    public UsuarioVista registrar(@Valid @RequestBody UsuarioEntrada entrada) {
        return usuarios.registrar(entrada);
    }
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener JWT y credencial de renovación")
    public Tokens login(@Valid @RequestBody Login entrada) {
        return sesiones.login(entrada.email(), entrada.password());
    }
    @PostMapping("/renovar")
    @Operation(summary = "Rotar una credencial de renovación válida")
    public Tokens renovar(@Valid @RequestBody Renovacion entrada) {
        return sesiones.renovar(entrada.refreshToken());
    }
    @GetMapping("/yo")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Consultar la identidad y el rol de la sesión")
    public UsuarioVista yo(@AuthenticationPrincipal Identidad identidad) {
        return usuarios.ver(identidad.usuarioId());
    }
    @PostMapping("/salir")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cerrar y revocar esta sesión")
    public void salir(@AuthenticationPrincipal Identidad identidad) {
        sesiones.salir(identidad.sesionId());
    }
}
