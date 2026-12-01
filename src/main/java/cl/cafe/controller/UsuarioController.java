package cl.cafe.controller;

import cl.cafe.dto.Contratos.*;
import cl.cafe.service.UsuarioService;
import cl.cafe.security.JwtFilter.Identidad;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {
    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }
    @GetMapping
    @Operation(summary = "Listar usuarios (Administrador)")
    public List<UsuarioVista> listar() {
        return servicio.listar();
    }
    @GetMapping("/{id}")
    @Operation(summary = "Consultar usuario (Administrador)")
    public UsuarioVista detalle(@PathVariable Long id) {
        return servicio.ver(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear usuario (Administrador)")
    public UsuarioVista crear(@Valid @RequestBody UsuarioEntrada entrada, @AuthenticationPrincipal Identidad yo) {
        return servicio.guardarAdmin(null, entrada, yo.usuarioId());
    }
    @PutMapping("/{id}")
    @Operation(summary = "Editar usuario (Administrador)")
    public UsuarioVista actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioEntrada entrada, @AuthenticationPrincipal Identidad yo) {
        return servicio.guardarAdmin(id, entrada, yo.usuarioId());
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar usuario (Administrador)")
    public void eliminar(@PathVariable Long id, @AuthenticationPrincipal Identidad yo) {
        servicio.eliminar(id, yo.usuarioId());
    }
}
