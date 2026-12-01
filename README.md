# Café backend

API de Café para EP3 y EFT. Java 21, Spring Boot 4.1.1, Spring Data JPA, MySQL, Spring Security y OpenAPI. El ZIP contiene el código fuente y Maven Wrapper; no contiene la base de datos ni las claves.

## Arranque en Windows

1. En tu Windows 11 usa el JDK 21.0.8 y MySQL 8.4.13 ya instalados. Ejecuta el siguiente SQL una sola vez en una base de práctica nueva. Inicia el servicio MySQL. Abre una sesión SQL local como administrador (`mysql -u root -p` o MySQL Workbench). Sustituye el texto de ejemplo por una contraseña local elegida por ti; no lo copies a Git.

   ```sql
   CREATE DATABASE cafe CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
   CREATE USER 'cafe'@'localhost' IDENTIFIED BY '<contraseña-local>';
   GRANT ALL PRIVILEGES ON cafe.* TO 'cafe'@'localhost';
   ```

2. Extrae el ZIP. Abre PowerShell en la carpeta que contiene `pom.xml` y `mvnw.cmd`. Comprueba con `java -version` y `javac -version` que ambos son JDK 21. Si hay varias instalaciones, apunta `JAVA_HOME` al JDK (no a su subcarpeta bin) y agrégalo al PATH. En esa misma terminal:

   ```powershell
   $env:CAFE_DB_URL = 'jdbc:mysql://localhost:3306/cafe'
   $env:CAFE_DB_USER = 'cafe'
   $env:CAFE_DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Clave MySQL' -AsSecureString)).Password
   $env:CAFE_ADMIN_EMAIL = 'admin.demo.cafe@gmail.com'
   $env:CAFE_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Clave del administrador inicial' -AsSecureString)).Password
   $bytes = New-Object byte[] 32
   $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $rng.GetBytes($bytes); $rng.Dispose()
   $env:CAFE_JWT_SECRET = [Convert]::ToBase64String($bytes)
   Remove-Variable bytes,rng
   .\mvnw.cmd spring-boot:run
   ```

   Utiliza una clave de administrador de al menos 8 caracteres y hasta 72 bytes; en el formulario de mantenimiento académico las nuevas claves admiten 4 a 10 caracteres. Si ya existe un administrador, el inicializador conserva la cuenta incluso cuando cambia el correo configurado. Conserva esta terminal y su configuración para reiniciar sin invalidar los JWT existentes. Cambiar la variable de la clave inicial después de crear la cuenta no modifica la contraseña de la BD. `.env.example` lista variables; Spring no carga ese archivo automáticamente.

3. Abre http://localhost:8089/swagger-ui/index.html y prueba `GET /api/v1/productos`. Hibernate crea las tablas; el arranque inicial agrega el catálogo y el blog de Café, y crea la cuenta de administrador solo con las variables de inicialización. Reiniciar conserva usuarios, stock y pedidos. Ahora levanta React en otra terminal.

## Roles y Swagger

- Para un cliente de prueba, usa **Registrarse**. Usa datos ficticios y RUN válido distinto a los de las otras cuentas (por ejemplo `123456785`).
- Para un vendedor, entra como administrador y ve a **Administración > Usuarios > Crear usuario**; elige Vendedor y otro RUN ficticio válido (`222222222`).
- El catálogo de lectura es público. Vendedor puede listar y consultar productos y órdenes, y leer categorías como dato auxiliar; no puede escribir ni consultar usuarios, stock crítico, reportes o perfil. Cliente solo puede comprar y consultar/cambiar sus propios datos y comprobantes. Administrador tiene las mutaciones y vistas administrativas; también puede usar su cuenta en la tienda.
- En Swagger, ejecuta `POST /api/v1/auth/login` fuera de la proyección y pega solo el valor de `accessToken` en **Authorize**. No proyectes la respuesta del login, el diálogo abierto ni el cURL de operaciones autorizadas: pueden mostrar credenciales. Sin token, una ruta protegida da 401. Con rol insuficiente, 403.
- Ante precio o stock cambiado, confirmar responde 409, conserva el carrito y no registra la compra. La aplicación no cobra. Los precios se guardan en pesos enteros.

## Verificación

```powershell
.\mvnw.cmd verify
```

JUnit levanta Spring HTTP sobre H2 en memoria, sin necesitar MySQL. JaCoCo: `target/site/jacoco/index.html`. El perfil predeterminado de la aplicación usa MySQL; el perfil explícito `demo` usa H2 en un archivo y es una contingencia de presentación, no evidencia de MySQL:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Si falla la conexión a MySQL, verifica el servicio, esquema, cuenta y puerto. El origen CORS por defecto es `http://localhost:5173`; usa ese hostname en el navegador. Si cambias puertos, sincroniza `CAFE_FRONTEND_ORIGIN`, `CAFE_API_PORT` y `VITE_API_URL`. Al compartir fuera de un equipo de pruebas, requiere HTTPS y secretos administrados fuera del repositorio. El proyecto académico no incluye despliegue ni pagos reales.
