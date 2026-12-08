package mx.edu.utez.agenda.controller.materia.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestSesionDto {

    // Solo se usa en /sesion (en /materia se ignora)
    private Long materiaId;

    @NotBlank(message = "El dia es obligatorio")
    @Pattern(
            regexp = "^(Lunes|Martes|Miercoles|Jueves|Viernes|Sabado)$",
            message = "El dia debe ser de Lunes a Sabado"
    )
    private String diaSemana;

    @NotNull(message = "La hora de inicio es obligatoria")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin es obligatoria")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime horaFin;

    @NotBlank(message = "La docencia / aula es obligatoria")
    private String docenciaAula;
}
