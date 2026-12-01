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
import java.util.List;

@RestController
@RequestMapping("/api/v1/perfil")
@SecurityRequirement(name = "bearerAuth")
public class PerfilController {
    private final UsuarioService usuarios;
    private final BoletaService boletas;

    public PerfilController(UsuarioService usuarios, BoletaService boletas) {
        this.usuarios = usuarios;
        this.boletas = boletas;
    }
    @PutMapping
    @Operation(summary = "Editar el perfil propio (Cliente o Administrador)")
    public UsuarioVista actualizar(@Valid @RequestBody UsuarioEntrada entrada, @AuthenticationPrincipal Identidad yo) {
        return usuarios.actualizarPerfil(yo.usuarioId(), entrada);
    }
    @GetMapping("/ordenes")
    @Operation(summary = "Listar compras propias (Cliente o Administrador)")
    public List<BoletaVista> listar(@AuthenticationPrincipal Identidad yo) {
        return boletas.listar(yo.usuarioId());
    }
    @GetMapping("/ordenes/{id}")
    @Operation(summary = "Consultar comprobante propio (Cliente o Administrador)")
    public BoletaVista detalle(@PathVariable Long id, @AuthenticationPrincipal Identidad yo) {
        return boletas.consultar(id, yo.usuarioId());
    }
    @PostMapping("/ordenes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Confirmar compra y descontar stock (Cliente o Administrador)")
    public BoletaVista comprar(@Valid @RequestBody CompraEntrada entrada, @AuthenticationPrincipal Identidad yo) {
        return boletas.comprar(yo.usuarioId(), entrada);
    }
}
