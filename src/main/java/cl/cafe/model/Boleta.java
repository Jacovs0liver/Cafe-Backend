package cl.cafe.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boleta")
@Getter
@Setter
public class Boleta {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    private Instant fecha;
    private String nombre;
    private String email;
    private String entrega;
    @Column(length = 300)
    private String direccion;
    private String comuna;
    private String medioPago;
    private long total;
    @OneToMany(mappedBy = "boleta", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<DetalleBoleta> detalles = new ArrayList<>();
    public void agregarDetalle(DetalleBoleta detalle) {
        detalle.setBoleta(this);
        detalles.add(detalle);
    }
}
