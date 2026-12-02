package cl.levelup.api.dto;

import java.math.BigDecimal;

public record ProductoResponse(Long idProducto, String nombre, String descripcion,
        BigDecimal precio, Integer stock, String imagenUrl, CategoriaResponse categoria) {}
