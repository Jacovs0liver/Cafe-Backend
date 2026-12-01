package cl.cafe.config;

import cl.cafe.model.*;
import cl.cafe.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Component
public class DataInitializer implements CommandLineRunner {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final ArticuloRepository articulos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(CategoriaRepository categorias, ProductoRepository productos,
                           ArticuloRepository articulos, UsuarioRepository usuarios, PasswordEncoder encoder,
                           @Value("${cafe.admin.email}") String adminEmail,
                           @Value("${cafe.admin.password}") String adminPassword) {
        this.categorias = categorias;
        this.productos = productos;
        this.articulos = articulos;
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.adminEmail = adminEmail.trim().toLowerCase(Locale.ROOT);
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (productos.count() == 0) {
            producto("CAF1", "Café Colombia 250 g", "Café", 8990, "Café colombiano de sabor suave y equilibrado.", "/img/cafe-colombia.jpg");
            producto("CAF2", "Café Brasil 250 g", "Café", 8490, "Café brasileño con notas dulces y buen cuerpo.", "/img/cafe-brasil.jpg");
            producto("CAF3", "Café Etiopía 250 g", "Café", 9990, "Café de origen etíope con notas florales y frutales.", "/img/cafe-etiopia.jpg");
            producto("CAF4", "Prensa Francesa", "Métodos", 14990, "Método práctico para preparar café con cuerpo y aroma.", "/img/prensa-francesa.jpg");
            producto("CAF5", "Moka", "Métodos", 16990, "Método clásico para preparar café estilo espresso.", "/img/moka.jpg");
            producto("CAF6", "V60", "Métodos", 12990, "Método de filtrado para preparar un café limpio y aromático.", "/img/v60.jpg");
            producto("CAF7", "Molinillo Manual", "Molinillos", 19990, "Molinillo manual para moler café justo antes de prepararlo.", "/img/molinillo.jpg");
            producto("CAF8", "Taza de Café", "Accesorios", 6990, "Taza ideal para disfrutar tu café diariamente.", "/img/taza.jpg");
            producto("CAF9", "Termo", "Accesorios", 15990, "Termo para mantener tu café caliente durante más tiempo.", "/img/termo.jpg");
        }
        if (articulos.count() == 0) {
            articulo(1, "prensa-francesa", "Cómo preparar café con prensa francesa", "/img/blog-prensa-francesa.jpg", "Conoce los pasos básicos para preparar un café con cuerpo y aroma utilizando una prensa francesa.", List.of(
                "La prensa francesa es uno de los métodos más sencillos para preparar café en casa y permite obtener una bebida con buen cuerpo y aroma.",
                "Prensa francesa",
                "Café recién molido",
                "Agua caliente",
                "Una taza",
                "Agrega el café molido dentro de la prensa francesa.",
                "Añade agua caliente de forma uniforme.",
                "Deja reposar el café durante algunos minutos.",
                "Presiona lentamente el émbolo.",
                "Sirve el café inmediatamente y disfruta.",
                "La prensa francesa no requiere equipamiento complejo y permite controlar fácilmente la cantidad de café y agua utilizada. Es una buena alternativa para quienes buscan preparar café de manera sencilla."));
            articulo(2, "grano-molido", "¿Grano o café molido?", "/img/blog-grano-molido.jpg", "Descubre las diferencias entre comprar café en grano y café molido y cuál puede ser mejor para tu forma de preparar café.", List.of(
                "Al momento de comprar café, una de las primeras decisiones es elegir entre café en grano o café ya molido. Ambas alternativas tienen ventajas dependiendo de cómo prepares tu café.",
                "El café en grano permite moler solamente la cantidad necesaria antes de preparar cada taza. Esto ayuda a conservar mejor sus aromas y características.",
                "Mayor control sobre el molido.",
                "Permite ajustar el café a distintos métodos.",
                "Ideal para quienes tienen un molinillo en casa.",
                "El café molido es una alternativa práctica para quienes buscan preparar su café sin tener que moler los granos antes de cada preparación.",
                "Es rápido y sencillo de utilizar.",
                "No requiere un molinillo.",
                "Es práctico para el uso diario.",
                "Si buscas mayor control y disfrutas preparar tu café paso a paso, el café en grano puede ser una buena alternativa. Si prefieres comodidad y rapidez, el café molido puede ser más conveniente."));
            articulo(3, "metodos", "Guía para elegir tu método de preparación", "/img/blog-metodos.jpg", "Prensa francesa, moka o V60: conoce algunas características de cada método.", List.of(
                "Existen diferentes formas de preparar café en casa. Cada método tiene características distintas y puede entregar una experiencia diferente en cada taza.",
                "La prensa francesa es sencilla de utilizar y permite preparar un café con buen cuerpo. Es una alternativa práctica para comenzar a preparar café en casa.",
                "La moka utiliza presión generada por el agua caliente para preparar un café intenso. Es un método clásico para quienes buscan una preparación con mayor intensidad.",
                "El V60 es un método de filtrado que permite controlar distintos aspectos de la preparación. Es una buena alternativa para quienes disfrutan experimentar con el café y sus diferentes perfiles.",
                "En este video puedes ver una preparación con V60, uno de los métodos disponibles en la tienda.",
                "La elección depende principalmente del tipo de café que prefieras y de cuánto quieras participar en el proceso de preparación."));
        }
        if (usuarios.existsByRol(Rol.ADMINISTRADOR) || (adminEmail.isBlank() && adminPassword.isBlank())) return;
        if (adminEmail.isBlank() || !adminEmail.matches("[^@\\s]+@(duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)")
                || adminPassword.length() < 8 || adminPassword.isBlank()
                || adminPassword.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalStateException("Configura correo permitido y clave de 8 a 72 bytes para el administrador inicial.");
        if (!usuarios.existsByEmailIgnoreCase(adminEmail)) {
            if (usuarios.existsByRol(Rol.ADMINISTRADOR))
                throw new IllegalStateException("Ya existe un administrador; crea cuentas adicionales desde su panel.");
            Usuario admin = new Usuario();
            admin.setRun("111111111");
            admin.setNombre("Administración");
            admin.setApellidos("Café");
            admin.setEmail(adminEmail);
            admin.setClaveHash(encoder.encode(adminPassword));
            admin.setRol(Rol.ADMINISTRADOR);
            admin.setRegion("Región de Coquimbo");
            admin.setComuna("La Serena");
            admin.setDireccion("Tienda Café");
            usuarios.save(admin);
        }
    }

    private void producto(String codigo, String nombre, String categoriaNombre, int precio, String descripcion, String imagen) {
        Categoria categoria = categorias.findByNombreIgnoreCase(categoriaNombre).orElseGet(() -> {
            Categoria nueva = new Categoria();
            nueva.setNombre(categoriaNombre);
            return categorias.save(nueva);
        });
        Producto producto = new Producto();
        producto.setCodigo(codigo);
        producto.setNombre(nombre);
        producto.setCategoria(categoria);
        producto.setPrecio(precio);
        producto.setDescripcion(descripcion);
        producto.setImagen(imagen);
        producto.setStock(20);
        producto.setStockCritico(3);
        productos.save(producto);
    }

    private void articulo(int orden, String id, String titulo, String imagen, String resumen, List<String> parrafos) {
        Articulo articulo = new Articulo();
        articulo.setId(id);
        articulo.setOrden(orden);
        articulo.setTitulo(titulo);
        articulo.setImagen(imagen);
        articulo.setResumen(resumen);
        articulo.setIntroduccion(parrafos.getFirst());
        articulo.setParrafos(parrafos);
        articulos.save(articulo);
    }
}
