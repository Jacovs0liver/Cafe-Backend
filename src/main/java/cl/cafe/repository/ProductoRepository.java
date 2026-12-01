package cl.cafe.repository;

import cl.cafe.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByActivoTrueOrderByIdAsc();
    Optional<Producto> findByIdAndActivoTrue(Long id);
    boolean existsByCategoriaId(Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id and p.activo = true")
    Optional<Producto> bloquear(@Param("id") Long id);
    @Query("select p from Producto p where p.activo = true and p.stockCritico is not null and p.stock <= p.stockCritico order by p.id")
    List<Producto> criticos();
}
