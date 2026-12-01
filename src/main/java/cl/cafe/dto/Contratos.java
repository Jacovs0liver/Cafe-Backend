package cl.cafe.dto;

import cl.cafe.model.Rol;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class Contratos {
    private Contratos() {}

    public record CategoriaEntrada(@NotBlank @Size(max = 50) String nombre) {}
    public record CategoriaVista(Long id, String nombre) {}
    public record ProductoEntrada(
            @NotBlank @Size(min = 3, max = 60) String codigo,
            @NotBlank @Size(max = 100) String nombre,
            @Size(max = 500) String descripcion,
            @NotNull @Min(0) @Max(100000000) Integer precio,
            @NotNull @Min(0) @Max(1000000) Integer stock,
            @Min(0) @Max(1000000) Integer stockCritico,
            @NotNull @Positive Long categoriaId,
            @NotBlank @Pattern(regexp = "/img/[a-z0-9-]+\\.(jpg|jpeg|png|webp)") @Size(max = 120) String imagen,
            Boolean oferta) {}
    public record ProductoVista(Long id, String codigo, String nombre, String descripcion, int precio,
            int stock, Integer stockCritico, Long categoriaId, String categoria, String imagen, boolean oferta) {}

    public record UsuarioEntrada(
            @NotBlank @Size(max = 12) String run,
            @NotBlank @Size(max = 50) String nombre,
            @NotBlank @Size(max = 100) String apellidos,
            @NotBlank @Email @Size(max = 100) String email,
            @PastOrPresent LocalDate fechaNacimiento,
            @NotBlank @Size(max = 150) String region,
            @NotBlank @Size(max = 150) String comuna,
            @NotBlank @Size(max = 300) String direccion,
            @Size(max = 10) String password, Rol rol) {}
    public record UsuarioVista(Long id, String run, String nombre, String apellidos, String email,
            LocalDate fechaNacimiento, String region, String comuna, String direccion, Rol rol) {}
    public record Login(@NotBlank @Email @Size(max = 100) String email, @NotBlank @Size(max = 72) String password) {}
    public record Renovacion(@NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{43}") String refreshToken) {}
    public record Tokens(String accessToken, String refreshToken, long expiresIn, UsuarioVista usuario) {}

    public record LineaEntrada(@NotNull @Positive Long productoId, @NotNull @Min(1) @Max(1000) Integer cantidad,
            @NotNull @Min(0) @Max(100000000) Integer precio) {}
    public record CompraEntrada(
            @NotBlank @Size(max = 100) String nombre, @NotBlank @Email @Size(max = 100) String email,
            @NotBlank String entrega, @Size(max = 300) String direccion, @Size(max = 150) String comuna,
            @NotBlank String medioPago, @NotEmpty @Size(max = 100) List<@NotNull @Valid LineaEntrada> items) {}
    public record LineaVista(Long id, String nombre, int cantidad, int precio) {}
    public record BoletaVista(Long id, Instant fecha, Long usuarioId, Comprador cliente,
            String medioPago, List<LineaVista> productos, long total) {}
    public record Comprador(String nombre, String email, String entrega, String direccion, String comuna) {}
    public record Reporte(long pedidos, long unidades, long ventas) {}
    public record ArticuloVista(String id, String titulo, String imagen, String resumen,
            String introduccion, List<String> parrafos) {}
    public record ErrorVista(String mensaje) {}
}
