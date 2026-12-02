package cl.levelup.api.dto;

import java.math.BigDecimal;

public record ProductoResponse(Long idProducto, String codigo, String fabricante, String nombre, String descripcion,
        BigDecimal precio, Integer stock, String imagenUrl, CategoriaResponse categoria) {}
