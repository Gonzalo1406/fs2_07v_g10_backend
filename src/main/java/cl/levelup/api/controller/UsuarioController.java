package cl.levelup.api.controller;

import cl.levelup.api.dto.UsuarioResponse;
import cl.levelup.api.dto.UsuarioUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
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
    @PutMapping("/{id}") public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioUpdateRequest request) { return usuarios.cambiarNombre(id, request.nombre()); }
    @PatchMapping("/{id}/rol")
    public UsuarioResponse cambiarRol(@PathVariable Long id, @RequestParam String rol, Authentication auth) { verificarOtraCuenta(id,auth); return usuarios.cambiarRol(id, rol); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desactivar(@PathVariable Long id, Authentication auth) { verificarOtraCuenta(id,auth); usuarios.desactivar(id); }
    private void verificarOtraCuenta(Long id, Authentication auth) { if (usuarios.buscar(id).getEmail().equalsIgnoreCase(auth.getName())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"No puedes cambiar tu propio rol ni desactivar tu cuenta."); }
}
