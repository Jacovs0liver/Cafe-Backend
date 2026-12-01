package cl.cafe.repository;

import cl.cafe.model.Articulo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ArticuloRepository extends JpaRepository<Articulo, String> {
    List<Articulo> findAllByOrderByOrdenAsc();
}
