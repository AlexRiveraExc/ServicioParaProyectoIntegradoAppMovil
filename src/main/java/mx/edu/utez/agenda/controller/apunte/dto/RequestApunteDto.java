package mx.edu.utez.agenda.controller.apunte.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestApunteDto {

    @NotNull(message = "El usuario es obligatorio")
    private Long usuarioId;

    // Si viene null es una nota general
    private Long materiaId;

    @NotBlank(message = "El titulo es obligatorio")
    @Size(max = 100, message = "El titulo debe tener maximo 100 caracteres")
    private String titulo;

    private String contenido;
}
