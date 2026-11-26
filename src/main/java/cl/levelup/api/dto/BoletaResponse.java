package cl.levelup.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BoletaResponse(Long idBoleta, String numero, String estado, String motivo,
        LocalDate fecha, Cliente cliente, Direccion direccion, List<Item> items,
        BigDecimal subtotal, BigDecimal descuento, BigDecimal total) {
    public record Cliente(String nombre, String apellidos, String correo) {}
    public record Direccion(String calle, String departamento, String region, String comuna, String indicaciones) {}
    public record Item(String codigo, String nombre, BigDecimal precio, Integer cantidad) {}
}
