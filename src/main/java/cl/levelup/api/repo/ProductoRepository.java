package cl.levelup.api.repo;

import cl.levelup.api.domain.Producto;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    boolean existsByCategoria_IdCategoria(Long idCategoria);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p join fetch p.categoria where p.idProducto = :id")
    Optional<Producto> buscarParaVenta(@Param("id") Long id);
}
