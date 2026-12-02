package cl.levelup.api.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record UsuarioUpdateRequest(@NotBlank @Size(max=80) String nombre) {}
