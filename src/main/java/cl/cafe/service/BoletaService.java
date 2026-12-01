package cl.cafe.service;

import cl.cafe.dto.Contratos.*;
import cl.cafe.model.*;
import cl.cafe.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

@Service
@Transactional(readOnly = true)
public class BoletaService {
    private final BoletaRepository boletas;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public BoletaService(BoletaRepository boletas, ProductoRepository productos, UsuarioRepository usuarios) {
        this.boletas = boletas;
        this.productos = productos;
        this.usuarios = usuarios;
    }
    @Transactional
    public BoletaVista comprar(Long usuarioId, CompraEntrada entrada) {
        if (!Set.of("Domicilio", "Retiro en tienda").contains(entrada.entrega())
                || !Set.of("Débito", "Crédito", "Transferencia").contains(entrada.medioPago()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Entrega o medio de pago inválido.");
        if ("Domicilio".equals(entrada.entrega()) && (vacio(entrada.direccion()) || vacio(entrada.comuna())))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingresa la dirección y comuna de entrega.");

        var items = new TreeMap<Long, LineaEntrada>();
        for (LineaEntrada item : entrada.items()) {
            if (items.putIfAbsent(item.productoId(), item) != null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El producto está repetido en el pedido.");
        }

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuarios.findByIdAndActivoTrue(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no válida.")));
        boleta.setFecha(Instant.now());
        boleta.setNombre(entrada.nombre().trim());
        boleta.setEmail(entrada.email().trim());
        boleta.setEntrega(entrada.entrega());
        boleta.setDireccion("Domicilio".equals(entrada.entrega()) ? entrada.direccion().trim() : "");
        boleta.setComuna("Domicilio".equals(entrada.entrega()) ? entrada.comuna().trim() : "");
        boleta.setMedioPago(entrada.medioPago());
        long total = 0;
        for (LineaEntrada item : items.values()) {
            Producto producto = productos.bloquear(item.productoId()).orElseThrow(BoletaService::conflicto);
            if (producto.getPrecio() != item.precio() || producto.getStock() < item.cantidad()) throw conflicto();
            producto.setStock(producto.getStock() - item.cantidad());
            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setNombre(producto.getNombre());
            detalle.setCantidad(item.cantidad());
            detalle.setPrecio(producto.getPrecio());
            total += (long) producto.getPrecio() * item.cantidad();
            boleta.agregarDetalle(detalle);
        }
        boleta.setTotal(total);
        return vista(boletas.save(boleta));
    }
    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }
    private static ResponseStatusException conflicto() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Cambió el precio o el stock disponible. Revisa tu carrito.");
    }
    private static ResponseStatusException noEncontrada() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden no encontrada.");
    }
    public List<BoletaVista> listar(Long usuarioId) {
        return (usuarioId == null ? boletas.findAllByOrderByIdDesc() : boletas.findByUsuarioIdOrderByIdDesc(usuarioId))
                .stream().map(BoletaService::vista).toList();
    }
    public BoletaVista consultar(Long id, Long usuarioId) {
        return (usuarioId == null ? boletas.findById(id) : boletas.findByIdAndUsuarioId(id, usuarioId))
                .map(BoletaService::vista).orElseThrow(BoletaService::noEncontrada);
    }
    public Reporte reporte() {
        var lista = boletas.findAll();
        long unidades = lista.stream().flatMap(b -> b.getDetalles().stream()).mapToLong(DetalleBoleta::getCantidad).sum();
        return new Reporte(lista.size(), unidades, lista.stream().mapToLong(Boleta::getTotal).sum());
    }
    private static BoletaVista vista(Boleta b) {
        return new BoletaVista(b.getId(), b.getFecha(), b.getUsuario().getId(),
                new Comprador(b.getNombre(), b.getEmail(), b.getEntrega(), b.getDireccion(), b.getComuna()),
                b.getMedioPago(), b.getDetalles().stream().map(d -> new LineaVista(d.getProducto().getId(),
                        d.getNombre(), d.getCantidad(), d.getPrecio())).toList(), b.getTotal());
    }
}
