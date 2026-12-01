package cl.cafe.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name = "sesion")
@Getter
@Setter
public class Sesion {
    @Id
    @Column(length = 36)
    private String id;
    @Column(nullable = false, length = 64, unique = true)
    private String hashRenovacion;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @Column(nullable = false)
    private Instant vence;
}
