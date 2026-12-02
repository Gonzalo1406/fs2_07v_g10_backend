package cl.levelup.api.dto;

import cl.levelup.api.domain.Rol;
import java.time.LocalDateTime;
import java.time.LocalDate;

public record UsuarioResponse(Long idUsuario, String nombre, String apellido, String email,
        Rol rol, boolean activo, LocalDateTime fechaRegistro, LocalDate fechaNacimiento, Integer puntos, String codigoPropio) {}
