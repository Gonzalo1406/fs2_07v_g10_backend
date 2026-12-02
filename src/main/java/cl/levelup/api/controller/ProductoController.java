package cl.levelup.api.controller;

import cl.levelup.api.dto.ProductoRequest;
import cl.levelup.api.dto.ProductoResponse;
import cl.levelup.api.service.CatalogoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {
    private final CatalogoService catalogo;
    public ProductoController(CatalogoService catalogo) { this.catalogo = catalogo; }
    @GetMapping public List<ProductoResponse> listar() { return catalogo.listarProductos(); }
    @GetMapping("/{id}") public ProductoResponse obtener(@PathVariable Long id) { return catalogo.obtenerProducto(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')") @SecurityRequirement(name = "bearerAuth")
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest request) { return catalogo.crearProducto(request); }
    @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')") @SecurityRequirement(name = "bearerAuth")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) { return catalogo.actualizarProducto(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAnyRole('ADMINISTRADOR','VENDEDOR')") @SecurityRequirement(name = "bearerAuth")
    public void eliminar(@PathVariable Long id) { catalogo.eliminarProducto(id); }
}
