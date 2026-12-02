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
        if (request.fechaNacimiento().isAfter(java.time.LocalDate.now().minusYears(18))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Debes tener al menos 18 años.");
        String email = normalizar(request.email());
        if (usuarios.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado.");
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setApellido(request.apellido() == null ? "" : request.apellido().trim());
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setRol(Rol.CLIENTE);
        usuario.setActivo(true);
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setCodigoPropio("LVL" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0,10).toUpperCase(Locale.ROOT));
        if (request.codigoReferido() != null && !request.codigoReferido().isBlank()) {
            Usuario referido = usuarios.findByCodigoPropioIgnoreCase(request.codigoReferido().trim()).filter(Usuario::isActivo).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"Código de referido no encontrado."));
            referido.setPuntos((referido.getPuntos()==null?0:referido.getPuntos())+100);
        }
        return usuarios.save(usuario);
    }

    public List<UsuarioResponse> listar() { return usuarios.findAll().stream().map(UsuarioService::respuesta).toList(); }
    public Usuario buscarPorCorreo(String email) {
        return usuarios.findByEmailIgnoreCase(normalizar(email)).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos."));
    }
    public Usuario buscar(Long id) { return usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado.")); }

    @Transactional public UsuarioResponse cambiarNombre(Long id, String nombre) {
        Usuario usuario = buscar(id); usuario.setNombre(nombre.trim()); usuario.setApellido(""); return respuesta(usuarios.save(usuario));
    }
    @Transactional public UsuarioResponse cambiarNombrePropio(String email, String nombre) { return cambiarNombre(buscarPorCorreo(email).getIdUsuario(), nombre); }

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
                usuario.getEmail(), usuario.getRol(), usuario.isActivo(), usuario.getFechaRegistro(), usuario.getFechaNacimiento(), usuario.getPuntos(), usuario.getCodigoPropio());
    }
    private String normalizar(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
