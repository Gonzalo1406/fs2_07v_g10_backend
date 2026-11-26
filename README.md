# Level-Up Gamer API

Backend Spring Boot separado para el frontend React de Level-Up Gamer. Implementa el contrato que usa el frontend para productos, categorías, registro, inicio de sesión JWT y administración de usuarios. Este proyecto es un nuevo paquete de código fuente; **no se despliega ni modifica la instancia o base de datos que ya están en AWS**.

## Compatibilidad del frontend

La API corre por defecto en `http://127.0.0.1:8080`, el destino configurado en el proxy de Vite del frontend.

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/v1/productos` y `/api/v1/productos/{id}` | Público |
| `POST`, `PUT`, `DELETE` | `/api/v1/productos` y `/api/v1/productos/{id}` | Administrador o vendedor |
| `GET` | `/api/v1/categorias` | Público |
| `POST`, `PUT`, `DELETE` | `/api/v1/categorias` y `/api/v1/categorias/{id}` | Administrador |
| `POST` | `/api/v1/usuarios/registro` | Público; crea rol `CLIENTE` |
| `POST` | `/api/v1/auth/login` | Público; entrega access y refresh JWT |
| `POST` | `/api/v1/auth/refresh` | Público con refresh token válido |
| `POST` | `/api/v1/boletas` | Público para el checkout actual; recalcula totales y verifica stock |
| `GET` | `/api/v1/boletas` y `/api/v1/boletas/{id}` | Administrador |
| `GET` | `/api/v1/usuarios` y `/api/v1/usuarios/{id}` | Administrador |
| `PATCH` | `/api/v1/usuarios/{id}/rol?rol=ADMINISTRADOR\|VENDEDOR\|CLIENTE` | Administrador |
| `DELETE` | `/api/v1/usuarios/{id}` | Administrador; desactiva la cuenta |

Los nombres de campos de producto (`idProducto`, `imagenUrl`, `categoria`) y usuario (`idUsuario`, `email`, `rol`) coinciden con los adaptadores del frontend. La autenticación usa contraseñas BCrypt, JWT firmado, vencimiento de access token y refresh token rotatorio. El frontend actual conserva el access token en `sessionStorage`; puede seguir funcionando aunque todavía no consuma `/auth/refresh`.

El checkout envía el formato de orden que ya usa el frontend. La API vuelve a buscar precios y nombres en la base, calcula el descuento Duoc y los totales, y descuenta stock solo en órdenes pagadas. El resultado de pago sigue siendo una simulación del frontend; no se procesa un cobro real.

Swagger queda en `http://127.0.0.1:8080/swagger-ui/index.html` y OpenAPI en `/v3/api-docs`.

## Requisitos para ejecutarlo

- Java 17 o posterior.
- Maven 3.6.3 o posterior.
- MariaDB disponible y una base vacía llamada `levelup_gamer` (o configura otra por `DB_URL`).

La aplicación crea/actualiza tablas con Hibernate y carga seis productos demo solo cuando las tablas de categorías/productos están vacías. La cuenta administradora inicial es opcional y solo se crea cuando se definen `APP_ADMIN_EMAIL` y `APP_ADMIN_PASSWORD` en el entorno.

### Prueba local aislada

El perfil `local-test` usa H2 en memoria, crea un esquema temporal y lo elimina al cerrar el proceso. Sirve para probar rutas y permisos sin conectar MariaDB ni AWS:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'local-test'
$env:SERVER_PORT = '8081'
$env:JWT_SECRET = (openssl rand -base64 32)
$env:APP_ADMIN_EMAIL = 'admin@local.test'
$env:APP_ADMIN_PASSWORD = 'define-una-clave-solo-para-esta-prueba'
mvn spring-boot:run
```

Usa el puerto 8081 para no interferir con el túnel que ocupa 8080. Swagger local queda en `http://127.0.0.1:8081/swagger-ui/index.html`.

## Inicio local en PowerShell

Primero define una clave aleatoria para JWT y las variables de conexión. No guardes valores reales en este ZIP ni en Git:

```powershell
$env:JWT_SECRET = (openssl rand -base64 32)
$env:DB_URL = 'jdbc:mariadb://127.0.0.1:3306/levelup_gamer'
$env:DB_USERNAME = 'tu_usuario_mariadb'
$env:DB_PASSWORD = 'tu_clave_mariadb'
$env:APP_ADMIN_EMAIL = 'tu_correo_administrador'
$env:APP_ADMIN_PASSWORD = 'una_clave_segura_de_administrador'
mvn spring-boot:run
```

Las variables viven solo en esa terminal. Para generar un JAR de entrega, ejecuta `mvn clean package` y luego `java -jar target/levelup-gamer-api-1.0.0.jar`.

## Importante para proteger el avance de AWS

Este ZIP contiene código nuevo y compatible con las rutas del frontend. No incluye datos ni credenciales de AWS y no contiene una copia de la base remota. **No lo despliegues sobre AWS ni lo conectes a la base existente** hasta comparar el esquema y respaldar la base. El backend que ya está funcionando en AWS y sus datos permanecen intactos.

El perfil `aws` queda preparado para exigir `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` y `FRONTEND_ORIGINS` desde el entorno, y usa `ddl-auto=validate` para que Hibernate compruebe el esquema sin crear ni alterar tablas. Antes de usar ese perfil contra la instancia real hay que comparar su esquema con el nuevo modelo; no se ejecutó ningún despliegue ni cambio remoto.

Para una futura prueba en una instancia separada, define `SPRING_PROFILES_ACTIVE=aws` y usa un puerto libre distinto del backend actual, por ejemplo `SERVER_PORT=8081`. Cambia el proxy del frontend solo después de verificar esta API en pruebas. No apuntes a la base real ni reemplaces el servicio actual sin un respaldo y una comparación del esquema.

## Tecnologías

- Spring Boot 3.5, Java 17, Maven.
- Spring Web, Validation, Spring Data JPA y Spring Security.
- MariaDB Connector/J.
- JJWT para access tokens y refresh tokens.
- springdoc-openapi/Swagger UI.
