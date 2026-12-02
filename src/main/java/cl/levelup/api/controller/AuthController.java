package cl.levelup.api.controller;

import cl.levelup.api.dto.AuthResponse;
import cl.levelup.api.dto.LoginRequest;
import cl.levelup.api.dto.RefreshRequest;
import cl.levelup.api.dto.RegistroRequest;
import cl.levelup.api.dto.UsuarioResponse;
import cl.levelup.api.dto.UsuarioUpdateRequest;
import org.springframework.security.core.Authentication;
import cl.levelup.api.service.AuthService;
import cl.levelup.api.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AuthController {
    private final AuthService authService;
    private final UsuarioService usuarioService;
    public AuthController(AuthService authService, UsuarioService usuarioService) { this.authService = authService; this.usuarioService = usuarioService; }

    @PostMapping("/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) { return authService.iniciar(request); }

    @PostMapping("/auth/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) { return authService.renovar(request); }

    @PostMapping("/usuarios/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return UsuarioService.respuesta(usuarioService.registrar(request));
    }
    @GetMapping("/auth/me") public UsuarioResponse perfil(Authentication auth) { return UsuarioService.respuesta(usuarioService.buscarPorCorreo(auth.getName())); }
    @PutMapping("/auth/me") public UsuarioResponse editarPerfil(@Valid @RequestBody UsuarioUpdateRequest request, Authentication auth) { return usuarioService.cambiarNombrePropio(auth.getName(),request.nombre()); }
}
