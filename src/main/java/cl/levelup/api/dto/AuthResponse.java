package cl.levelup.api.dto;

import cl.levelup.api.domain.Rol;

public record AuthResponse(String token, String refreshToken, String tipo, Long idUsuario,
        String nombre, String apellido, String email, Rol rol) {}
