package cl.levelup.api.controller;

import cl.levelup.api.dto.UsuarioResponse;
import cl.levelup.api.service.UsuarioService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/usuarios")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {
    private final UsuarioService usuarios;
    public UsuarioController(UsuarioService usuarios) { this.usuarios = usuarios; }
    @GetMapping public List<UsuarioResponse> listar() { return usuarios.listar(); }
    @GetMapping("/{id}") public UsuarioResponse obtener(@PathVariable Long id) { return UsuarioService.respuesta(usuarios.buscar(id)); }
    @PatchMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @RequestParam String rol) { return usuarios.cambiarRol(id, rol); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Long id) { usuarios.desactivar(id); }
}
