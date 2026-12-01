package cl.cafe.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "usuario")
@Getter
@Setter
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 12)
    private String run;
    @Column(nullable = false, unique = true, length = 100)
    private String email;
    @Column(nullable = false, length = 60)
    private String claveHash;
    @Column(nullable = false, length = 50)
    private String nombre;
    @Column(nullable = false, length = 100)
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String region;
    private String comuna;
    @Column(length = 300)
    private String direccion;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;
    private boolean activo = true;
}
