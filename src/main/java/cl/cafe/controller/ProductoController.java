package cl.cafe.controller;

import cl.cafe.dto.Contratos.*;
import cl.cafe.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {
    private final CatalogoService servicio;

    public ProductoController(CatalogoService servicio) {
        this.servicio = servicio;
    }
    @GetMapping
    @Operation(summary = "Listar productos activos")
    public List<ProductoVista> listar() {
        return servicio.listarProductos();
    }
    @GetMapping("/{id}")
    @Operation(summary = "Consultar producto por ID")
    @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    public ProductoVista detalle(@PathVariable Long id) {
        return servicio.producto(id);
    }
    @GetMapping("/criticos")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Consultar stock crítico (Administrador)")
    @ApiResponse(responseCode = "401", description = "Falta una sesión válida", content = @Content)
    @ApiResponse(responseCode = "403", description = "Requiere Administrador", content = @Content)
    public List<ProductoVista> criticos() {
        return servicio.criticos();
    }
    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear producto (Administrador)")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Falta una sesión válida", content = @Content)
    @ApiResponse(responseCode = "403", description = "Requiere Administrador", content = @Content)
    @ApiResponse(responseCode = "404", description = "Categoría no encontrada", content = @Content)
    @ApiResponse(responseCode = "409", description = "Código duplicado", content = @Content)
    public ProductoVista crear(@Valid @RequestBody ProductoEntrada entrada) {
        return servicio.guardarProducto(null, entrada);
    }
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Editar producto (Administrador)")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "401", description = "Falta una sesión válida", content = @Content)
    @ApiResponse(responseCode = "403", description = "Requiere Administrador", content = @Content)
    @ApiResponse(responseCode = "404", description = "Producto o categoría no encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "Código duplicado", content = @Content)
    public ProductoVista actualizar(@PathVariable Long id, @Valid @RequestBody ProductoEntrada entrada) {
        return servicio.guardarProducto(id, entrada);
    }
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar producto (Administrador)")
    @ApiResponse(responseCode = "401", description = "Falta una sesión válida", content = @Content)
    @ApiResponse(responseCode = "403", description = "Requiere Administrador", content = @Content)
    @ApiResponse(responseCode = "404", description = "Producto no encontrado", content = @Content)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminarProducto(id);
    }
}
