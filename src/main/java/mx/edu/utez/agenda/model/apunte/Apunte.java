package mx.edu.utez.agenda.model.apunte;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.agenda.model.materia.Materia;
import mx.edu.utez.agenda.model.usuario.Usuario;

import java.time.LocalDateTime;

@Entity
@Table(name = "apuntes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Apunte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Puede ser null: entonces es una nota general
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "materia_id")
    private Materia materia;

    @Column(nullable = false)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String contenido;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Solo se manda el id de la materia en el JSON
    public Long getMateriaId() {
        if (materia == null) {
            return null;
        }
        return materia.getId();
    }
}
