package cl.levelup.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record BoletaRequest(
        @NotBlank String estado,
        @Size(max = 500) String motivo,
        @NotNull @Valid Cliente cliente,
        @NotNull @Valid Direccion direccion,
        @NotEmpty List<@Valid Item> items) {
    public record Cliente(@NotBlank @Size(max = 80) String nombre,
            @NotBlank @Size(max = 80) String apellidos,
            @NotBlank @Email @Size(max = 180) String correo) {}

    public record Direccion(@NotBlank @Size(max = 180) String calle,
            @Size(max = 50) String departamento,
            @NotBlank @Size(max = 100) String region,
            @NotBlank @Size(max = 100) String comuna,
            @Size(max = 500) String indicaciones) {}

    public record Item(@NotBlank String codigo,
            String nombre,
            BigDecimal precio,
            @NotNull @Positive Integer cantidad) {}
}
