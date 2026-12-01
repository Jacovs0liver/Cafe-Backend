package cl.cafe.repository;

import cl.cafe.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findAllByOrderByIdDesc();
    List<Boleta> findByUsuarioIdOrderByIdDesc(Long usuarioId);
    Optional<Boleta> findByIdAndUsuarioId(Long id, Long usuarioId);
}
