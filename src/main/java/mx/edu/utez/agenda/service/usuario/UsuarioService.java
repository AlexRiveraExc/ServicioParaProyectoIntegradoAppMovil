package mx.edu.utez.agenda.service.usuario;

import mx.edu.utez.agenda.controller.usuario.dto.RequestAnticipacionDto;
import mx.edu.utez.agenda.controller.usuario.dto.RequestLoginDto;
import mx.edu.utez.agenda.controller.usuario.dto.RequestRegistroDto;
import mx.edu.utez.agenda.exception.custom.CustomBadRequestException;
import mx.edu.utez.agenda.exception.custom.CustomNotFoundException;
import mx.edu.utez.agenda.model.usuario.Usuario;
import mx.edu.utez.agenda.repository.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UsuarioService {

    // Inyeccion de dependencias
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Servicios
    @Transactional
    public Usuario registrar(RequestRegistroDto payload) {
        String correo = payload.getCorreo().trim().toLowerCase();

        // Buscar si el correo ya esta registrado
        Optional<Usuario> usuarioExist = usuarioRepository.findByCorreo(correo);
        if (usuarioExist.isPresent()) {
            throw new CustomBadRequestException("El correo ya esta registrado");
        }

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setNombre(payload.getNombre().trim());
        nuevoUsuario.setCorreo(correo);
        nuevoUsuario.setPasswordHash(hashear(payload.getPassword()));
        nuevoUsuario.setMinutosAnticipacionNotificacion(10);
        nuevoUsuario.setCreatedAt(LocalDateTime.now());

        return usuarioRepository.save(nuevoUsuario);
    }

    public Usuario login(RequestLoginDto payload) {
        String correo = payload.getCorreo().trim().toLowerCase();

        Optional<Usuario> usuario = usuarioRepository.findByCorreo(correo);
        if (usuario.isEmpty() || !usuario.get().getPasswordHash().equals(hashear(payload.getPassword()))) {
            throw new CustomBadRequestException("Correo o contrasena incorrectos");
        }
        return usuario.get();
    }

    public Usuario getUserById(Long id) {
        return findUserOrThrow(id);
    }

    // Cambiar los minutos de anticipacion de las notificaciones
    @Transactional
    public Usuario updateAnticipacion(Long id, RequestAnticipacionDto payload) {
        Usuario usuario = findUserOrThrow(id);
        usuario.setMinutosAnticipacionNotificacion(payload.getMinutos());
        return usuarioRepository.save(usuario);
    }

    // Validacion de existencia reutilizable
    public Usuario findUserOrThrow(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El usuario con id " + id + " no existe"));
    }

    // La contrasena se guarda como hash SHA-256, nunca en texto plano
    private String hashear(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("No se pudo cifrar la contrasena");
        }
    }
}
