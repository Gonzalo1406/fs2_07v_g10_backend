package cl.levelup.api.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "categorias")
@Getter @Setter @NoArgsConstructor
public class Categoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCategoria;
    @Column(nullable = false, unique = true, length = 100) private String nombre;
    @Column(length = 500) private String descripcion;
}
