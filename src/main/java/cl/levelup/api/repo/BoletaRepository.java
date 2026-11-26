package cl.levelup.api.repo;

import cl.levelup.api.domain.Boleta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findAllByOrderByFechaDescNumeroDesc();
    Optional<Boleta> findByNumero(String numero);
    long countByNumeroStartingWith(String prefijo);
}
