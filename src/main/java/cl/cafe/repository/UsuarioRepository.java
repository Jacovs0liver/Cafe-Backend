package cl.cafe.repository;

import cl.cafe.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailIgnoreCaseAndActivoTrue(String email);
    List<Usuario> findByActivoTrueOrderByIdAsc();
    Optional<Usuario> findByIdAndActivoTrue(Long id);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByRol(cl.cafe.model.Rol rol);
}
