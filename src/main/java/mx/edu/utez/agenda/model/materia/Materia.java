package mx.edu.utez.agenda.model.materia;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.agenda.model.sesion.SesionClase;
import mx.edu.utez.agenda.model.usuario.Usuario;

import java.time.LocalDateTime;
import java.util.List;

@Entity
// Un usuario no puede tener dos materias con el mismo nombre
@Table(name = "materias",
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "nombre"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Materia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "color_hex", nullable = false)
    private String colorHex;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Relacion 1:N, las sesiones se mandan dentro de la materia
    @OneToMany(mappedBy = "materia")
    private List<SesionClase> sesiones;
}
