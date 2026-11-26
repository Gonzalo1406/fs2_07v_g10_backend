package cl.levelup.api.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boletas")
@Getter @Setter @NoArgsConstructor
public class Boleta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idBoleta;
    @Column(nullable = false, unique = true, length = 20) private String numero;
    @Column(nullable = false, length = 16) private String estado;
    @Column(length = 500) private String motivo;
    @Column(nullable = false) private LocalDate fecha;
    @Column(nullable = false, length = 80) private String clienteNombre;
    @Column(nullable = false, length = 80) private String clienteApellidos;
    @Column(nullable = false, length = 180) private String clienteCorreo;
    @Column(nullable = false, length = 180) private String direccionCalle;
    @Column(length = 50) private String direccionDepartamento;
    @Column(nullable = false, length = 100) private String direccionRegion;
    @Column(nullable = false, length = 100) private String direccionComuna;
    @Column(length = 500) private String direccionIndicaciones;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal subtotal;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal descuento;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal total;
    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("idBoletaItem ASC")
    private List<BoletaItem> items = new ArrayList<>();

    public void agregarItem(BoletaItem item) {
        items.add(item);
        item.setBoleta(this);
    }
}
