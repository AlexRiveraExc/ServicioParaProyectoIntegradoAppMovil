package mx.edu.utez.agenda.controller.apunte;

import jakarta.validation.Valid;
import mx.edu.utez.agenda.controller.apunte.dto.RequestApunteDto;
import mx.edu.utez.agenda.model.apunte.Apunte;
import mx.edu.utez.agenda.service.apunte.ApunteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/apunte")
public class ApunteController {
    // Inyeccion de dependencias
    private final ApunteService apunteService;

    public ApunteController(ApunteService apunteService) {
        this.apunteService = apunteService;
    }

    // GET /apunte/usuario/{usuarioId}?materiaId=3  (materiaId es opcional)
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Apunte>> getApuntes
            (@PathVariable Long usuarioId, @RequestParam(required = false) Long materiaId) {
        return ResponseEntity.status(200).body(apunteService.getApuntes(usuarioId, materiaId));
    }

    // POST /apunte
    @PostMapping
    public ResponseEntity<Apunte> createApunte(@RequestBody @Valid RequestApunteDto payload) {
        return ResponseEntity.status(201).body(apunteService.createApunte(payload));
    }

    // PUT /apunte/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Apunte> updateApunte
            (@PathVariable Long id, @RequestBody @Valid RequestApunteDto payload) {
        return ResponseEntity.status(200).body(apunteService.updateApunte(id, payload));
    }

    // DELETE /apunte/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteApunte(@PathVariable Long id) {
        return ResponseEntity.status(200).body(apunteService.deleteApunte(id));
    }
}
