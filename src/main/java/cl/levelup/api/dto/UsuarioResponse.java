package cl.levelup.api.dto;

import cl.levelup.api.domain.Rol;
import java.time.LocalDateTime;

public record UsuarioResponse(Long idUsuario, String nombre, String apellido, String email,
        Rol rol, boolean activo, LocalDateTime fechaRegistro) {}
