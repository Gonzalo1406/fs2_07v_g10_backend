package cl.levelup.api.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(name = "usuarios")
@Getter @Setter @NoArgsConstructor
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUsuario;
    @Column(nullable = false, length = 80) private String nombre;
    @Column(nullable = false, length = 80) private String apellido;
    @Column(nullable = false, unique = true, length = 180) private String email;
    @Column(nullable = false, name = "password_hash", length = 100) private String passwordHash;
    @Column(name = "refresh_token_id", length = 36) private String refreshTokenId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Rol rol = Rol.CLIENTE;
    @Column(nullable = false) private boolean activo = true;
    @Column(nullable = false) private LocalDateTime fechaRegistro = LocalDateTime.now();
    private LocalDate fechaNacimiento;
    private Integer puntos = 0;
    @Column(unique = true, length = 40) private String codigoPropio;
}
