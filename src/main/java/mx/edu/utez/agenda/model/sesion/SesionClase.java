package mx.edu.utez.agenda.model.sesion;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.agenda.model.materia.Materia;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalTime;

@Entity
@Table(name = "sesiones_clase")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SesionClase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Si se borra la materia se borran sus sesiones (ON DELETE CASCADE)
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "materia_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Materia materia;

    @Column(name = "dia_semana", nullable = false)
    private String diaSemana;

    @JsonFormat(pattern = "HH:mm")
    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @JsonFormat(pattern = "HH:mm")
    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(name = "docencia_aula")
    private String docenciaAula;
}
