package cl.levelup.api.service;

import cl.levelup.api.domain.Rol;
import cl.levelup.api.domain.Usuario;
import cl.levelup.api.dto.RegistroRequest;
import cl.levelup.api.dto.UsuarioResponse;
import cl.levelup.api.repo.UsuarioRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Usuario registrar(RegistroRequest request) {
        String email = normalizar(request.email());
        if (usuarios.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado.");
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setRol(Rol.CLIENTE);
        usuario.setActivo(true);
        return usuarios.save(usuario);
    }

    public List<UsuarioResponse> listar() { return usuarios.findAll().stream().map(UsuarioService::respuesta).toList(); }
    public Usuario buscarPorCorreo(String email) {
        return usuarios.findByEmailIgnoreCase(normalizar(email)).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));
    }
    public Usuario buscar(Long id) { return usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.")); }

    @Transactional
    public UsuarioResponse cambiarRol(Long id, String rol) {
        Usuario usuario = buscar(id);
        try { usuario.setRol(Rol.valueOf(rol.trim().toUpperCase(Locale.ROOT))); }
        catch (RuntimeException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol inválido. Usa ADMINISTRADOR, VENDEDOR o CLIENTE."); }
        return respuesta(usuarios.save(usuario));
    }

    @Transactional
    public void desactivar(Long id) { Usuario usuario = buscar(id); usuario.setActivo(false); usuarios.save(usuario); }

    public static UsuarioResponse respuesta(Usuario usuario) {
        return new UsuarioResponse(usuario.getIdUsuario(), usuario.getNombre(), usuario.getApellido(),
                usuario.getEmail(), usuario.getRol(), usuario.isActivo(), usuario.getFechaRegistro());
    }
    private String normalizar(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
