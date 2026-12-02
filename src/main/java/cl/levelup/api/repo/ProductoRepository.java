package cl.levelup.api.repo;

import cl.levelup.api.domain.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    boolean existsByCategoria_IdCategoria(Long idCategoria);
}
