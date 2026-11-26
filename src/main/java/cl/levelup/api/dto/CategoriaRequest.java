package cl.levelup.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(Long idCategoria,
        @NotBlank @Size(max = 100) String nombre,
        @Size(max = 500) String descripcion) {}
