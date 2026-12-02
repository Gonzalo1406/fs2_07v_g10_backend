package cl.levelup.api.repo;
import cl.levelup.api.domain.Orden;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface OrdenRepository extends JpaRepository<Orden, String> {
    List<Orden> findByTitularIgnoreCaseOrderByFechaDesc(String titular);
}
