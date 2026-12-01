package cl.cafe.repository;

import cl.cafe.model.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import java.time.Instant;
import java.util.Optional;

public interface SesionRepository extends JpaRepository<Sesion, String> {
    @EntityGraph(attributePaths = "usuario")
    Optional<Sesion> findById(String id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Sesion s where s.hashRenovacion = :hash")
    Optional<Sesion> bloquearRenovacion(@Param("hash") String hash);
    long deleteByUsuarioId(Long id);
    long deleteByVenceBefore(Instant momento);
}
