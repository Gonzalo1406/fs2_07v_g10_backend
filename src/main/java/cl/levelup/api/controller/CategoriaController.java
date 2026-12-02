package cl.levelup.api.controller;

import cl.levelup.api.dto.CategoriaRequest;
import cl.levelup.api.dto.CategoriaResponse;
import cl.levelup.api.service.CatalogoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {
    private final CatalogoService catalogo;
    public CategoriaController(CatalogoService catalogo) { this.catalogo = catalogo; }
    @GetMapping public List<CategoriaResponse> listar() { return catalogo.listarCategorias(); }
    @GetMapping("/{id}") public CategoriaResponse obtener(@PathVariable Long id) { return catalogo.obtenerCategoria(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMINISTRADOR')") @SecurityRequirement(name = "bearerAuth")
    public CategoriaResponse crear(@Valid @RequestBody CategoriaRequest request) { return catalogo.crearCategoria(request); }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMINISTRADOR')") @SecurityRequirement(name = "bearerAuth")
    public CategoriaResponse actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest request) { return catalogo.actualizarCategoria(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMINISTRADOR')") @SecurityRequirement(name = "bearerAuth")
    public void eliminar(@PathVariable Long id) { catalogo.eliminarCategoria(id); }
}
