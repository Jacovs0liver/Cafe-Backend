package cl.cafe.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "articulo")
@Getter
@Setter
public class Articulo {
    @Id
    @Column(length = 60)
    private String id;
    private String titulo;
    private int orden;
    private String imagen;
    @Column(length = 600)
    private String introduccion;
    @Column(length = 600)
    private String resumen;
    @ElementCollection(fetch = FetchType.LAZY)
    @OrderColumn(name = "posicion")
    @Column(length = 2000)
    private List<String> parrafos = new ArrayList<>();
}
