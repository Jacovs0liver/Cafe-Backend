package cl.cafe;

import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:pruebasCafe;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
    "cafe.jwt.secret=YWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXowMTIzNDU2Nzg=",
    "cafe.jwt.access-seconds=3", "cafe.jwt.refresh-seconds=180",
    "cafe.admin.email=admin.pruebas@gmail.com", "cafe.admin.password=PruebaAdmin88"
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiIntegracionTest {
    private static final String ADMIN = "admin.pruebas@gmail.com";
    private static final String CLAVE_ADMIN = "PruebaAdmin88";
    private static final String CLIENTE = "cliente.pruebas@gmail.com";
    private static final String VENDEDOR = "vendedor.pruebas@gmail.com";
    private static final String CLAVE = "Prueba123";
    private static final JsonMapper JSON = new JsonMapper();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    @LocalServerPort int puerto;

    @Test @Order(1)
    void catalogoInicialYSwaggerExponenCrudVersionado() throws Exception {
        assertEquals(9, get("/productos", null, 200).size());
        assertEquals(4, get("/categorias", null, 200).size());
        assertEquals(3, get("/articulos", null, 200).size());
        assertEquals("Café Colombia 250 g", get("/productos/1", null, 200).get("nombre").asString());
        assertEquals(404, enviar("GET", "/productos/9999", null, null).statusCode());
        var swagger = HTTP.send(HttpRequest.newBuilder(url("/v3/api-docs")).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, swagger.statusCode(), swagger.body());
        var doc = JSON.readTree(swagger.body());
        assertTrue(doc.path("components").path("securitySchemes").has("bearerAuth"));
        var coleccion = doc.path("paths").path("/api/v1/productos");
        var detalle = doc.path("paths").path("/api/v1/productos/{id}");
        assertTrue(coleccion.has("get") && coleccion.has("post") && detalle.has("put") && detalle.has("delete"));
    }

    @Test @Order(2)
    void registroNoElevaRolYErroresDeAutenticacion() throws Exception {
        var usuario = json("POST", "/auth/registro", null, perfil("123456785", CLIENTE, "ADMINISTRADOR"), 201);
        assertEquals("CLIENTE", usuario.get("rol").asString());
        assertFalse(usuario.has("claveHash") || usuario.has("password"));
        assertEquals(409, enviar("POST", "/auth/registro", null, perfil("123456785", CLIENTE, "CLIENTE")).statusCode());
        assertEquals(401, enviar("POST", "/auth/login", null, Map.of("email", CLIENTE, "password", "Erronea")).statusCode());
        assertEquals(401, enviar("GET", "/usuarios", null, null).statusCode());
        assertEquals(401, enviar("GET", "/usuarios", "malformado", null).statusCode());
        assertEquals(403, enviar("GET", "/usuarios", token(CLIENTE, CLAVE), null).statusCode());
    }

    @Test @Order(3)
    void administradorHaceCrudYVendedorSoloLeePanel() throws Exception {
        String admin = token(ADMIN, CLAVE_ADMIN);
        get("/perfil/ordenes", admin, 200);
        var vendedor = json("POST", "/usuarios", admin, perfil("222222222", VENDEDOR, "VENDEDOR"), 201);
        assertEquals("VENDEDOR", vendedor.get("rol").asString());
        String acceso = token(VENDEDOR, CLAVE);
        get("/productos", acceso, 200);
        get("/productos/1", acceso, 200);
        get("/ordenes", acceso, 200);
        get("/categorias", acceso, 200);
        for (String recurso : new String[]{"/usuarios", "/productos/criticos", "/reportes", "/perfil/ordenes", "/articulos"})
            assertEquals(403, enviar("GET", recurso, acceso, null).statusCode(), recurso);
        var prod = producto("TESTCRUD", 4, 1234);
        assertEquals(403, enviar("POST", "/productos", acceso, prod).statusCode());
        assertEquals(403, enviar("PUT", "/productos/1", acceso, prod).statusCode());
        assertEquals(403, enviar("DELETE", "/productos/1", acceso, null).statusCode());
        assertEquals(403, enviar("POST", "/productos", token(CLIENTE, CLAVE), prod).statusCode());

        var sinOferta = new java.util.HashMap<>(prod);
        sinOferta.remove("oferta");
        var nuevo = json("POST", "/productos", token(ADMIN, CLAVE_ADMIN), sinOferta, 201);
        assertFalse(nuevo.get("oferta").asBoolean());
        long id = nuevo.get("id").asLong();
        assertEquals(409, enviar("POST", "/productos", token(ADMIN, CLAVE_ADMIN), prod).statusCode());
        assertEquals(400, enviar("POST", "/productos", token(ADMIN, CLAVE_ADMIN), producto("BAD", -1, 100)).statusCode());
        assertEquals(1234, get("/productos/" + id, null, 200).get("precio").asInt());
        var editado = json("PUT", "/productos/" + id, token(ADMIN, CLAVE_ADMIN), producto("TESTCRUD", 2, 1350), 200);
        assertEquals(2, editado.get("stock").asInt());
        assertEquals(204, enviar("DELETE", "/productos/" + id, token(ADMIN, CLAVE_ADMIN), null).statusCode());
        assertEquals(404, enviar("GET", "/productos/" + id, null, null).statusCode());
    }

    @Test @Order(4)
    void compraEsAtomicaConHistoricoYAccesoPorPropietario() throws Exception {
        var producto = json("POST", "/productos", token(ADMIN, CLAVE_ADMIN), producto("TESTCAFE", 2, 1990), 201);
        long id = producto.get("id").asLong();
        var otro = json("POST", "/productos", token(ADMIN, CLAVE_ADMIN), producto("TEST2CAFE", 2, 2990), 201);
        long segundoId = otro.get("id").asLong();
        String cliente = token(CLIENTE, CLAVE);
        var imposible = compra(linea(id, 1, 1990), linea(segundoId, 1, 1));
        assertEquals(409, enviar("POST", "/perfil/ordenes", cliente, imposible).statusCode());
        assertEquals(2, get("/productos/" + id, null, 200).get("stock").asInt());
        assertEquals(0, get("/perfil/ordenes", cliente, 200).size());
        assertEquals(400, enviar("POST", "/perfil/ordenes", cliente, compra(linea(id, 0, 1990))).statusCode());

        var pedido = json("POST", "/perfil/ordenes", cliente, compra(linea(id, 2, 1990)), 201);
        long orden = pedido.get("id").asLong();
        assertEquals(3980, pedido.get("total").asLong());
        assertEquals(2, pedido.path("productos").get(0).get("cantidad").asInt());
        assertEquals(0, get("/productos/" + id, null, 200).get("stock").asInt());
        assertEquals(3980, get("/ordenes/" + orden, token(VENDEDOR, CLAVE), 200).get("total").asLong());
        assertEquals(3980, get("/perfil/ordenes/" + orden, cliente, 200).get("total").asLong());
        assertEquals(1, get("/perfil/ordenes", cliente, 200).size());
        json("POST", "/auth/registro", null, perfil("333333333", "otra.pruebas@gmail.com", "CLIENTE"), 201);
        assertEquals(404, enviar("GET", "/perfil/ordenes/" + orden, token("otra.pruebas@gmail.com", CLAVE), null).statusCode());
        var admin = token(ADMIN, CLAVE_ADMIN);
        assertTrue(get("/productos/criticos", admin, 200).toString().contains("TESTCAFE"));
        assertEquals(3980, get("/reportes", admin, 200).get("ventas").asLong());
        json("PUT", "/productos/" + id, admin, producto("TESTCAFE", 0, 5000), 200);
        assertEquals(3980, get("/perfil/ordenes/" + orden, token(CLIENTE, CLAVE), 200).get("total").asLong());
    }

    @Test @Order(5)
    void dosComprasSobreLaUltimaUnidadNoSobrevenden() throws Exception {
        long id = json("POST", "/productos", token(ADMIN, CLAVE_ADMIN), producto("ULTIMA", 1, 1990), 201).get("id").asLong();
        var cuerpo = compra(linea(id, 1, 1990));
        String cliente = token(CLIENTE, CLAVE);
        String otro = token("otra.pruebas@gmail.com", CLAVE);
        var a = HTTP.sendAsync(peticion("POST", "/perfil/ordenes", cliente, cuerpo), HttpResponse.BodyHandlers.ofString());
        var b = HTTP.sendAsync(peticion("POST", "/perfil/ordenes", otro, cuerpo), HttpResponse.BodyHandlers.ofString());
        CompletableFuture.allOf(a, b).join();
        int aStatus = a.join().statusCode(), bStatus = b.join().statusCode();
        assertTrue(aStatus == 201 && bStatus == 409 || aStatus == 409 && bStatus == 201, aStatus + "/" + bStatus);
        assertEquals(0, get("/productos/" + id, null, 200).get("stock").asInt());
    }

    @Test @Order(6)
    void expiracionRenovacionRotadaYCierreReal() throws Exception {
        var tokens = login(CLIENTE, CLAVE);
        String acceso = tokens.get("accessToken").asString();
        String refresh = tokens.get("refreshToken").asString();
        get("/auth/yo", acceso, 200);
        Thread.sleep(3600);
        assertEquals(401, enviar("GET", "/auth/yo", acceso, null).statusCode());
        var nuevo = json("POST", "/auth/renovar", null, Map.of("refreshToken", refresh), 200);
        assertNotEquals(refresh, nuevo.get("refreshToken").asString());
        assertEquals(401, enviar("POST", "/auth/renovar", null, Map.of("refreshToken", refresh)).statusCode());
        String a = nuevo.get("accessToken").asString();
        assertEquals(204, enviar("POST", "/auth/salir", a, null).statusCode());
        assertEquals(401, enviar("GET", "/auth/yo", a, null).statusCode());
        assertEquals(401, enviar("POST", "/auth/renovar", null, Map.of("refreshToken", nuevo.get("refreshToken").asString())).statusCode());
    }

    @Test @Order(7)
    void rolVigenteYContrasenaModificadaRevocanPermisos() throws Exception {
        String vendedor = token(VENDEDOR, CLAVE);
        long id = get("/auth/yo", vendedor, 200).get("id").asLong();
        var datos = new java.util.HashMap<>(perfil("222222222", VENDEDOR, "CLIENTE"));
        datos.remove("password");
        json("PUT", "/usuarios/" + id, token(ADMIN, CLAVE_ADMIN), datos, 200);
        assertEquals(403, enviar("GET", "/ordenes", vendedor, null).statusCode());
        datos.put("password", "Cambio456");
        json("PUT", "/perfil", vendedor, datos, 200);
        assertEquals(401, enviar("GET", "/auth/yo", vendedor, null).statusCode());
        assertEquals(401, enviar("POST", "/auth/login", null, Map.of("email", VENDEDOR, "password", CLAVE)).statusCode());
        assertNotNull(token(VENDEDOR, "Cambio456"));
    }

    private URI url(String ruta) { return URI.create("http://localhost:" + puerto + ruta); }
    private HttpRequest peticion(String metodo, String ruta, String token, Object cuerpo) throws Exception {
        var req = HttpRequest.newBuilder(url("/api/v1" + ruta)).timeout(Duration.ofSeconds(7));
        if (token != null) req.header("Authorization", "Bearer " + token);
        if (cuerpo == null) return req.method(metodo, HttpRequest.BodyPublishers.noBody()).build();
        return req.header("Content-Type", "application/json")
                .method(metodo, HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(cuerpo))).build();
    }
    private HttpResponse<String> enviar(String metodo, String ruta, String token, Object cuerpo) throws Exception {
        return HTTP.send(peticion(metodo, ruta, token, cuerpo), HttpResponse.BodyHandlers.ofString());
    }
    private JsonNode json(String metodo, String ruta, String token, Object cuerpo, int esperado) throws Exception {
        var res = enviar(metodo, ruta, token, cuerpo);
        assertEquals(esperado, res.statusCode(), metodo + " " + ruta +
            (res.statusCode() >= 400 ? " " + res.body() : ""));
        return JSON.readTree(res.body());
    }
    private JsonNode get(String ruta, String token, int esperado) throws Exception { return json("GET", ruta, token, null, esperado); }
    private JsonNode login(String email, String clave) throws Exception {
        return json("POST", "/auth/login", null, Map.of("email", email, "password", clave), 200);
    }
    private String token(String email, String clave) throws Exception { return login(email, clave).get("accessToken").asString(); }
    private static Map<String, String> perfil(String run, String email, String rol) {
        return Map.of("run", run, "email", email, "nombre", "Prueba", "apellidos", "Café", "rol", rol,
            "region", "Región de Coquimbo", "comuna", "La Serena", "direccion", "Calle prueba 250", "password", CLAVE);
    }
    private static Map<String, Object> producto(String codigo, int stock, int precio) {
        return Map.of("codigo", codigo, "nombre", "Café de prueba", "descripcion", "Sólo prueba", "imagen", "/img/taza.jpg",
            "stock", stock, "stockCritico", 1, "precio", precio, "categoriaId", 1, "oferta", false);
    }
    private static Map<String, Object> linea(long id, int cantidad, int precio) {
        return Map.of("productoId", id, "cantidad", cantidad, "precio", precio);
    }
    @SafeVarargs
    private static Map<String, Object> compra(Map<String, Object>... lineas) {
        return Map.of("nombre", "Cliente", "email", CLIENTE, "entrega", "Retiro en tienda",
            "medioPago", "Transferencia", "items", java.util.List.of(lineas));
    }
}
