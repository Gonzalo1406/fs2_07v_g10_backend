package cl.levelup.api.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "boleta_detalles")
@Getter @Setter @NoArgsConstructor
public class BoletaItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idBoletaItem;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_boleta", nullable = false)
    private Boleta boleta;
    @Column(nullable = false, length = 20) private String codigo;
    @Column(nullable = false, length = 150) private String nombre;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal precio;
    @Column(nullable = false) private Integer cantidad;
}
