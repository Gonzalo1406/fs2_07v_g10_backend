package cl.levelup.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductoRequest(Long idProducto,
        @NotBlank @Size(max = 150) String nombre,
        @Size(max = 2000) String descripcion,
        @NotNull @DecimalMin("0.00") BigDecimal precio,
        @NotNull @PositiveOrZero Integer stock,
        @Size(max = 1000) String imagenUrl,
        @NotNull @Valid CategoriaRef categoria) {
    public record CategoriaRef(Long idCategoria, @NotBlank String nombre, String descripcion) {}
}
