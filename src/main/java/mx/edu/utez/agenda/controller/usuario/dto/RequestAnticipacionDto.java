package mx.edu.utez.agenda.controller.usuario.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestAnticipacionDto {

    @Min(value = 5, message = "El minimo es de 5 minutos")
    @Max(value = 60, message = "El maximo es de 60 minutos")
    private int minutos;
}
