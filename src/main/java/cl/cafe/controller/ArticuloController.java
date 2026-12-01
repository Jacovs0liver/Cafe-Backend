package cl.cafe.controller;

import cl.cafe.dto.Contratos.*;
import cl.cafe.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/articulos")
public class ArticuloController {
    private final CatalogoService servicio;

    public ArticuloController(CatalogoService servicio) {
        this.servicio = servicio;
    }
    @GetMapping
    @Operation(summary = "Listar artículos del blog")
    public List<ArticuloVista> listar() {
        return servicio.listarArticulos();
    }
    @GetMapping("/{id}")
    @Operation(summary = "Consultar artículo")
    public ArticuloVista detalle(@PathVariable String id) {
        return servicio.articulo(id);
    }
}
