# APIs e integración – Level-Up Gamer

**Gonzalo Hernández · DSY1104 EFT**

## Modelo relacional

- `usuarios`: identificador, datos personales, rol, hash de contraseña, estado, fecha de registro y referencia a refresh token; puntos y código propio.
- `categoria`: identificador, nombre, descripción.
- `productos`: identificador, código único, fabricante, nombre, precio, stock, descripción, imagen y FK de categoría.
- `orden`: número, fecha, estado, cliente, dirección, subtotal, descuento y total; tabla dependiente de ítems con nombre, código, precio y cantidad.

## Comunicación REST

`src/utils/api.js` concentra HTTP/JSON, adaptación de DTO a las vistas originales y manejo de token. `App.jsx` obtiene el catálogo y las categorías al montar. Los formularios administrativos realizan POST/PUT/DELETE y se vuelve a consultar el catálogo. El backend calcula importes de órdenes y modifica stock dentro de una transacción, con bloqueo de los registros de producto durante la compra.

## Seguridad

Spring Security autentica solicitudes mediante JWT. La API valida el rol actual del usuario desde base de datos. El access token se guarda en sessionStorage para mantener la sesión tras recargar la misma pestaña, y se renueva usando refresh token al recibir HTTP 401. BCrypt protege contraseñas. En modo demo, la cuenta administradora se inicializa con contraseña elegida por el operador, sin publicarla en Git. La clave JWT se genera al iniciar. El modo demo no debe exponerse públicamente.

## Ejecución y verificación

- Frontend React + Bootstrap + Vite. Backend Spring Boot + JPA + H2 o MariaDB. No es necesario desplegar en AWS para evaluación local.
- En desarrollo: backend `localhost:8080`, frontend `localhost:5173` y proxy Vite `/api`. En demo portátil: un JAR con la web compilada en `/static`, servido desde el mismo origen.
- Swagger permite visualizar los contratos REST. El test MockMvc ejecuta solicitudes en proceso para validar login y actualización del inventario sin sockets.
- Para AWS usar configuración externa de MariaDB, JWT y credenciales iniciales; respaldar y comparar primero el esquema existente, configurar HTTPS, y no utilizar el perfil `demo`.
