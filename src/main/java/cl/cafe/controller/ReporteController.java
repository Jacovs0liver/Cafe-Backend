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
@RequestMapping("/api/v1/reportes")
@SecurityRequirement(name = "bearerAuth")
public class ReporteController {
    private final BoletaService servicio;

    public ReporteController(BoletaService servicio) {
        this.servicio = servicio;
    }
    @GetMapping
    @Operation(summary = "Resumen de ventas (Administrador)")
    public Reporte resumen() {
        return servicio.reporte();
    }
}
