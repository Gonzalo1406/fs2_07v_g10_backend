package cl.levelup.api.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity @Getter @Setter
public class Orden {
    @Id private String numero;
    private LocalDate fecha;
    private String estado;
    private String motivo;
    private String titular;
    @Embedded private Cliente cliente;
    @Embedded private Direccion direccion;
    @ElementCollection private List<Item> items = new ArrayList<>();
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal total;
    @Embeddable public record Cliente(String nombre, String apellidos, String correo) {}
    @Embeddable public record Direccion(String calle, String departamento, String region, String comuna, String indicaciones) {}
    @Embeddable public record Item(String codigo, String nombre, BigDecimal precio, Integer cantidad) {}
}
