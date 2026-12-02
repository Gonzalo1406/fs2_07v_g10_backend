# Level-Up Gamer API

## Demo local para el examen

Ejecutar `mvn clean package` (o Maven desde IntelliJ), luego `java -jar target/levelup-gamer-api-1.0.0.jar --demo`. Elegir una contraseña de administrador de 8 a 72 caracteres. El perfil `demo` usa H2 en archivo local, carga el catálogo original y permite restablecer la contraseña del administrador al iniciar exclusivamente en ese perfil. La base se conserva en `data/`. No requiere AWS ni MariaDB. No utilizar este perfil en producción.

Backend Spring Boot separado para el frontend React de Level-Up Gamer. Implementa el contrato que usa el frontend para productos, categorías, registro, inicio de sesión JWT y administración de usuarios. Este proyecto es un nuevo paquete de código fuente; **no se despliega ni modifica la instancia o base de datos que ya están en AWS**.

## Compatibilidad del frontend

La API corre por defecto en `http://127.0.0.1:8080`, el destino configurado en el proxy de Vite del frontend.

| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/v1/productos` y `/api/v1/productos/{id}` | Público |
| `POST`, `PUT`, `DELETE` | `/api/v1/productos` y `/api/v1/productos/{id}` | Administrador |
| `GET` | `/api/v1/categorias` | Público |
| `POST`, `PUT`, `DELETE` | `/api/v1/categorias` y `/api/v1/categorias/{id}` | Administrador |
| `POST` | `/api/v1/usuarios/registro` | Público; crea rol `CLIENTE` |
| `POST` | `/api/v1/auth/login` | Público; entrega access y refresh JWT |
| `POST` | `/api/v1/auth/refresh` | Público con refresh token válido |
| `GET` | `/api/v1/usuarios` y `/api/v1/usuarios/{id}` | Administrador |
| `PATCH` | `/api/v1/usuarios/{id}/rol?rol=ADMINISTRADOR\|VENDEDOR\|CLIENTE` | Administrador |
| `DELETE` | `/api/v1/usuarios/{id}` | Administrador; desactiva la cuenta |

Los campos de producto (`idProducto`, `codigo`, `stock`, `imagenUrl`, `categoria`) y usuario (`idUsuario`, `email`, `rol`) coinciden con los adaptadores del frontend. BCrypt protege las contraseñas y el JWT firmado mantiene sesión mediante access y refresh token en `sessionStorage`. El frontend consume `/auth/refresh` cuando expira el access token. Las rutas de órdenes y perfil están detalladas en `docs/Documentacion_APIs.md`.

Swagger queda en `http://127.0.0.1:8080/swagger-ui/index.html` y OpenAPI en `/v3/api-docs`.

## Requisitos para ejecutarlo

- Java 17 o posterior.
- Maven 3.6.3 o posterior.
- MariaDB disponible y una base vacía llamada `levelup_gamer` (o configura otra por `DB_URL`).

La aplicación crea/actualiza tablas con Hibernate y carga los once productos originales cuando las tablas de categorías/productos están vacías. Fuera del modo demo, la cuenta administradora inicial solo se crea cuando se definen `APP_ADMIN_EMAIL` y `APP_ADMIN_PASSWORD` en el entorno.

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

## Tecnologías

- Spring Boot 3.5, Java 17, Maven.
- Spring Web, Validation, Spring Data JPA y Spring Security.
- MariaDB Connector/J.
- JJWT para access tokens y refresh tokens.
- springdoc-openapi/Swagger UI.
Para la demo portátil, ejecutar primero `npm ci` y `npm run build` en el directorio hermano `frontend`, luego `mvn clean package` en `backend`. Maven incorpora los archivos generados en el JAR y la tienda se abre en http://localhost:8080. El JAR ya generado solo requiere Java 17+; ejecutar `java -jar levelup-gamer-api-1.0.0.jar --demo`.
