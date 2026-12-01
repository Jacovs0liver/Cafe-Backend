package cl.cafe.controller;

import cl.cafe.dto.Contratos.*;
import cl.cafe.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ordenes")
@SecurityRequirement(name = "bearerAuth")
public class OrdenController {
    private final BoletaService servicio;

    public OrdenController(BoletaService servicio) {
        this.servicio = servicio;
    }
    @GetMapping
    @Operation(summary = "Listar órdenes (Administrador y Vendedor)")
    public List<BoletaVista> listar() {
        return servicio.listar(null);
    }
    @GetMapping("/{id}")
    @Operation(summary = "Consultar orden (Administrador y Vendedor)")
    public BoletaVista detalle(@PathVariable Long id) {
        return servicio.consultar(id, null);
    }
}
