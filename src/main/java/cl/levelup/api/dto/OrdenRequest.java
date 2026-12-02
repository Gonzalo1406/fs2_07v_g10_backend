package cl.levelup.api.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public record OrdenRequest(@NotBlank String nombre, @NotBlank String apellidos, @NotBlank @Email String correo,
    @NotBlank String calle, String departamento, @NotBlank String region, @NotBlank String comuna, String indicaciones,
    @NotEmpty @Size(max=100) List<@Valid Item> items) {
    public record Item(@NotBlank String codigo, @Positive @Max(1000) int cantidad) {}
}
