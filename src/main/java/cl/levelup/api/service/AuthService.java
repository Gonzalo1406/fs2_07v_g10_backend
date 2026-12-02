package cl.levelup.api.service;

import cl.levelup.api.domain.Usuario;
import cl.levelup.api.dto.AuthResponse;
import cl.levelup.api.dto.LoginRequest;
import cl.levelup.api.dto.RefreshRequest;
import cl.levelup.api.repo.UsuarioRepository;
import cl.levelup.api.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioService usuarioService, UsuarioRepository usuarios,
            PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioService = usuarioService; this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder; this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse iniciar(LoginRequest request) {
        Usuario usuario = usuarioService.buscarPorCorreo(request.email());
        if (!usuario.isActivo() || !passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
        }
        return guardarTokens(usuario);
    }

    @Transactional
    public AuthResponse renovar(RefreshRequest request) {
        try {
            Claims claims = jwtService.leer(request.refreshToken());
            if (!"refresh".equals(claims.get("tipoToken"))) throw new IllegalArgumentException("Tipo de token inválido");
            Usuario usuario = usuarios.findByEmailIgnoreCase(claims.getSubject())
                    .filter(Usuario::isActivo)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario inactivo o inexistente"));
            if (claims.getId() == null || !claims.getId().equals(usuario.getRefreshTokenId())) {
                throw new IllegalArgumentException("Refresh token ya utilizado o revocado");
            }
            return guardarTokens(usuario);
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "El token de renovación no es válido o venció.");
        }
    }

    private AuthResponse guardarTokens(Usuario usuario) {
        String refreshToken = jwtService.crearRefreshToken(usuario);
        usuario.setRefreshTokenId(jwtService.leer(refreshToken).getId());
        usuarios.save(usuario);
        return new AuthResponse(jwtService.crearAccessToken(usuario), refreshToken,
                "Bearer", usuario.getIdUsuario(), usuario.getNombre(), usuario.getApellido(), usuario.getEmail(), usuario.getRol());
    }
}
