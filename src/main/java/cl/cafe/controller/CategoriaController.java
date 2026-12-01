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
@RequestMapping("/api/v1/categorias")
public class CategoriaController {
    private final CatalogoService servicio;

    public CategoriaController(CatalogoService servicio) {
        this.servicio = servicio;
    }
    @GetMapping
    @Operation(summary = "Listar categorías del catálogo")
    public List<CategoriaVista> listar() {
        return servicio.listarCategorias();
    }
    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear categoría (Administrador)")
    public CategoriaVista crear(@Valid @RequestBody CategoriaEntrada entrada) {
        return servicio.guardarCategoria(null, entrada);
    }
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Editar categoría (Administrador)")
    public CategoriaVista actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaEntrada entrada) {
        return servicio.guardarCategoria(id, entrada);
    }
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar categoría (Administrador)")
    public void eliminar(@PathVariable Long id) {
        servicio.eliminarCategoria(id);
    }
}
