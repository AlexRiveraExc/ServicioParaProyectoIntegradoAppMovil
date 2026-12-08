package mx.edu.utez.agenda.model.horario;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.agenda.model.usuario.Usuario;

import java.time.LocalDateTime;

@Entity
@Table(name = "horarios_compartidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HorarioCompartido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Ejemplo: HOR-8492
    @Column(name = "codigo_unico", nullable = false, unique = true)
    private String codigoUnico;

    // Al importar se copian las materias actuales de este usuario
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "usuario_origen_id", nullable = false)
    private Usuario usuarioOrigen;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
