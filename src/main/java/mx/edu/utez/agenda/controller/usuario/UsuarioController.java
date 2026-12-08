package mx.edu.utez.agenda.controller.usuario;

import jakarta.validation.Valid;
import mx.edu.utez.agenda.controller.usuario.dto.RequestAnticipacionDto;
import mx.edu.utez.agenda.controller.usuario.dto.RequestLoginDto;
import mx.edu.utez.agenda.controller.usuario.dto.RequestRegistroDto;
import mx.edu.utez.agenda.model.usuario.Usuario;
import mx.edu.utez.agenda.service.usuario.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin("*")
@RequestMapping("/usuario")
public class UsuarioController {
    // Inyeccion de dependencias
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // POST /usuario/registro
    @PostMapping("/registro")
    public ResponseEntity<Usuario> registrar(@RequestBody @Valid RequestRegistroDto payload) {
        return ResponseEntity.status(201).body(usuarioService.registrar(payload));
    }

    // POST /usuario/login
    @PostMapping("/login")
    public ResponseEntity<Usuario> login(@RequestBody @Valid RequestLoginDto payload) {
        return ResponseEntity.status(200).body(usuarioService.login(payload));
    }

    // GET /usuario/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> getUserById(@PathVariable Long id) {
        return ResponseEntity.status(200).body(usuarioService.getUserById(id));
    }

    // PATCH /usuario/{id}/anticipacion
    @PatchMapping("/{id}/anticipacion")
    public ResponseEntity<Usuario> updateAnticipacion
            (@PathVariable Long id, @RequestBody @Valid RequestAnticipacionDto payload) {
        return ResponseEntity.status(200).body(usuarioService.updateAnticipacion(id, payload));
    }
}
