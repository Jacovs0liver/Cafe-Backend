package cl.cafe.service;

import cl.cafe.dto.Contratos.*;
import cl.cafe.model.*;
import cl.cafe.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class CatalogoService {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    private final ArticuloRepository articulos;

    public CatalogoService(ProductoRepository productos, CategoriaRepository categorias, ArticuloRepository articulos) {
        this.productos = productos;
        this.categorias = categorias;
        this.articulos = articulos;
    }
    public List<ProductoVista> listarProductos() {
        return productos.findByActivoTrueOrderByIdAsc().stream().map(CatalogoService::vista).toList();
    }
    public ProductoVista producto(Long id) {
        return productos.findByIdAndActivoTrue(id).map(CatalogoService::vista)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado."));
    }
    public List<ProductoVista> criticos() {
        return productos.criticos().stream().map(CatalogoService::vista).toList();
    }
    @Transactional
    public ProductoVista guardarProducto(Long id, ProductoEntrada entrada) {
        Producto producto = id == null ? new Producto() : bloquearProducto(id);
        producto.setCategoria(buscarCategoria(entrada.categoriaId()));
        producto.setCodigo(entrada.codigo().trim().toUpperCase(Locale.ROOT));
        if (producto.getCodigo().length() < 3) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código demasiado corto.");
        producto.setNombre(entrada.nombre().trim());
        producto.setDescripcion(entrada.descripcion() == null ? "" : entrada.descripcion().trim());
        producto.setPrecio(entrada.precio());
        producto.setStock(entrada.stock());
        producto.setStockCritico(entrada.stockCritico());
        producto.setImagen(entrada.imagen());
        producto.setOferta(Boolean.TRUE.equals(entrada.oferta()));
        return vista(productos.save(producto));
    }
    @Transactional
    public void eliminarProducto(Long id) {
        bloquearProducto(id).setActivo(false);
    }
    private Producto bloquearProducto(Long id) {
        return productos.bloquear(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado."));
    }
    public List<CategoriaVista> listarCategorias() {
        return categorias.findAllByOrderByIdAsc().stream().map(c -> new CategoriaVista(c.getId(), c.getNombre())).toList();
    }
    @Transactional
    public CategoriaVista guardarCategoria(Long id, CategoriaEntrada entrada) {
        Categoria categoria = id == null ? new Categoria() : buscarCategoria(id);
        String nombre = entrada.nombre().trim();
        if (categorias.findByNombreIgnoreCase(nombre).filter(c -> !c.getId().equals(id)).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría ya existe.");
        categoria.setNombre(nombre);
        Categoria guardada = categorias.save(categoria);
        return new CategoriaVista(guardada.getId(), guardada.getNombre());
    }
    @Transactional
    public void eliminarCategoria(Long id) {
        Categoria categoria = buscarCategoria(id);
        if (productos.existsByCategoriaId(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría está asociada a productos.");
        categorias.delete(categoria);
    }
    private Categoria buscarCategoria(Long id) {
        return categorias.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada."));
    }
    public List<ArticuloVista> listarArticulos() {
        return articulos.findAllByOrderByOrdenAsc().stream().map(CatalogoService::vistaArticulo).toList();
    }
    public ArticuloVista articulo(String id) {
        return articulos.findById(id).map(CatalogoService::vistaArticulo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Artículo no encontrado."));
    }
    private static ArticuloVista vistaArticulo(Articulo a) {
        return new ArticuloVista(a.getId(), a.getTitulo(), a.getImagen(), a.getResumen(), a.getIntroduccion(), List.copyOf(a.getParrafos()));
    }
    private static ProductoVista vista(Producto p) {
        return new ProductoVista(p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                p.getStock(), p.getStockCritico(), p.getCategoria().getId(), p.getCategoria().getNombre(), p.getImagen(), p.isOferta());
    }
}
