package mx.edu.utez.agenda.controller.horario;

import jakarta.validation.Valid;
import mx.edu.utez.agenda.controller.horario.dto.RequestImportarDto;
import mx.edu.utez.agenda.model.horario.HorarioCompartido;
import mx.edu.utez.agenda.model.materia.Materia;
import mx.edu.utez.agenda.service.horario.HorarioCompartidoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/horario")
public class HorarioCompartidoController {
    // Inyeccion de dependencias
    private final HorarioCompartidoService horarioService;

    public HorarioCompartidoController(HorarioCompartidoService horarioService) {
        this.horarioService = horarioService;
    }

    // POST /horario/compartir/{usuarioId}  -> regresa el codigo HOR-XXXX
    @PostMapping("/compartir/{usuarioId}")
    public ResponseEntity<HorarioCompartido> compartir(@PathVariable Long usuarioId) {
        return ResponseEntity.status(201).body(horarioService.compartir(usuarioId));
    }

    // POST /horario/importar  -> copia las materias del codigo
    @PostMapping("/importar")
    public ResponseEntity<List<Materia>> importar(@RequestBody @Valid RequestImportarDto payload) {
        return ResponseEntity.status(200).body(horarioService.importar(payload));
    }
}
