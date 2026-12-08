package mx.edu.utez.agenda.controller.sesion;

import jakarta.validation.Valid;
import mx.edu.utez.agenda.controller.materia.dto.RequestSesionDto;
import mx.edu.utez.agenda.model.sesion.SesionClase;
import mx.edu.utez.agenda.service.sesion.SesionClaseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin("*")
@RequestMapping("/sesion")
public class SesionClaseController {
    // Inyeccion de dependencias
    private final SesionClaseService sesionService;

    public SesionClaseController(SesionClaseService sesionService) {
        this.sesionService = sesionService;
    }

    // POST /sesion  (valida empalmes)
    @PostMapping
    public ResponseEntity<SesionClase> createSesion(@RequestBody @Valid RequestSesionDto payload) {
        return ResponseEntity.status(201).body(sesionService.createSesion(payload));
    }

    // PUT /sesion/{id}  (valida empalmes)
    @PutMapping("/{id}")
    public ResponseEntity<SesionClase> updateSesion
            (@PathVariable Long id, @RequestBody @Valid RequestSesionDto payload) {
        return ResponseEntity.status(200).body(sesionService.updateSesion(id, payload));
    }

    // DELETE /sesion/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteSesion(@PathVariable Long id) {
        return ResponseEntity.status(200).body(sesionService.deleteSesion(id));
    }
}
