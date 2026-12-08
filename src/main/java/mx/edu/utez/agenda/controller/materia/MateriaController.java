package mx.edu.utez.agenda.controller.materia;

import jakarta.validation.Valid;
import mx.edu.utez.agenda.controller.materia.dto.RequestMateriaDto;
import mx.edu.utez.agenda.model.materia.Materia;
import mx.edu.utez.agenda.service.materia.MateriaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/materia")
public class MateriaController {
    // Inyeccion de dependencias
    private final MateriaService materiaService;

    public MateriaController(MateriaService materiaService) {
        this.materiaService = materiaService;
    }

    // GET /materia/usuario/{usuarioId}  (materias con sus sesiones)
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Materia>> getMaterias(@PathVariable Long usuarioId) {
        return ResponseEntity.status(200).body(materiaService.getMateriasByUsuario(usuarioId));
    }

    // GET /materia/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Materia> getMateria(@PathVariable Long id) {
        return ResponseEntity.status(200).body(materiaService.getMateriaById(id));
    }

    // POST /materia
    @PostMapping
    public ResponseEntity<Materia> createMateria(@RequestBody @Valid RequestMateriaDto payload) {
        return ResponseEntity.status(201).body(materiaService.createMateria(payload));
    }

    // PUT /materia/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Materia> updateMateria
            (@PathVariable Long id, @RequestBody @Valid RequestMateriaDto payload) {
        return ResponseEntity.status(200).body(materiaService.updateMateria(id, payload));
    }

    // DELETE /materia/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteMateria(@PathVariable Long id) {
        return ResponseEntity.status(200).body(materiaService.deleteMateria(id));
    }
}
