# Documentación de APIs – Level-Up Gamer

Base: `http://localhost:8080/api/v1`. Formato JSON. Swagger UI: `/swagger-ui/index.html`, OpenAPI: `/v3/api-docs`. Usar `Authorization: Bearer <access-token>` cuando corresponda.

| Método | Recurso | Acceso / propósito |
|---|---|---|
| POST | /auth/login | Público; email, password; devuelve access y refresh JWT |
| POST | /auth/refresh | Público; refreshToken válido; emite tokens nuevos |
| GET, PUT | /auth/me | Usuario autenticado; perfil propio / actualizar nombre |
| POST | /usuarios/registro | Público; nombre, apellido opcional, email, password, fechaNacimiento, codigoReferido opcional |
| GET | /usuarios, /usuarios/{id} | Administrador; consulta usuarios |
| PUT | /usuarios/{id} | Administrador; actualiza nombre |
| PATCH | /usuarios/{id}/rol?rol=VENDEDOR | Administrador; modifica rol de otra cuenta |
| DELETE | /usuarios/{id} | Administrador; desactiva otra cuenta |
| GET | /productos, /productos/{id} | Público; catálogo |
| POST | /productos | Administrador; crear producto |
| PUT, DELETE | /productos/{id} | Administrador; actualizar o eliminar |
| GET | /categorias, /categorias/{id} | Público; categorías |
| POST | /categorias | Administrador; crear categoría |
| PUT, DELETE | /categorias/{id} | Administrador; actualizar o eliminar |
| POST | /ordenes | Compra simulada; datos de entrega e ítems con código y cantidad |
| GET | /ordenes | Administrador y vendedor; lista de órdenes |
| GET | /ordenes/mias | Autenticado; órdenes propias |

Ejemplo de cuerpo para un producto:

```json
{"codigo":"DEMO01","nombre":"Mouse demo","fabricante":"Demo","descripcion":"Producto de prueba","precio":19990,"stock":15,"categoria":{"nombre":"Accesorios"}}
```

Estados habituales: 200 consulta/actualización, 201 creación, 204 eliminación, 400 datos inválidos, 401 sesión no válida, 403 rol insuficiente, 404 inexistente y 409 conflicto.
