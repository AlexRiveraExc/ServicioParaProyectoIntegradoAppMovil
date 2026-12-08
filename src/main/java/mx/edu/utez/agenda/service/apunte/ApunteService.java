package mx.edu.utez.agenda.service.apunte;

import mx.edu.utez.agenda.controller.apunte.dto.RequestApunteDto;
import mx.edu.utez.agenda.exception.custom.CustomBadRequestException;
import mx.edu.utez.agenda.exception.custom.CustomNotFoundException;
import mx.edu.utez.agenda.model.apunte.Apunte;
import mx.edu.utez.agenda.model.materia.Materia;
import mx.edu.utez.agenda.model.usuario.Usuario;
import mx.edu.utez.agenda.repository.apunte.ApunteRepository;
import mx.edu.utez.agenda.service.materia.MateriaService;
import mx.edu.utez.agenda.service.usuario.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApunteService {

    // Inyeccion de dependencias
    private final ApunteRepository apunteRepository;
    private final UsuarioService usuarioService;
    private final MateriaService materiaService;

    public ApunteService(ApunteRepository apunteRepository, UsuarioService usuarioService,
                         MateriaService materiaService) {
        this.apunteRepository = apunteRepository;
        this.usuarioService = usuarioService;
        this.materiaService = materiaService;
    }

    // Si materiaId es null regresa todos los apuntes del usuario
    public List<Apunte> getApuntes(Long usuarioId, Long materiaId) {
        usuarioService.findUserOrThrow(usuarioId);
        if (materiaId == null) {
            return apunteRepository.findByUsuarioIdOrderByUpdatedAtDesc(usuarioId);
        }
        return apunteRepository.findByUsuarioIdAndMateriaIdOrderByUpdatedAtDesc(usuarioId, materiaId);
    }

    @Transactional
    public Apunte createApunte(RequestApunteDto payload) {
        Usuario usuario = usuarioService.findUserOrThrow(payload.getUsuarioId());

        Apunte apunte = new Apunte();
        apunte.setUsuario(usuario);
        apunte.setMateria(buscarMateria(usuario.getId(), payload.getMateriaId()));
        apunte.setTitulo(payload.getTitulo().trim());
        apunte.setContenido(payload.getContenido());
        apunte.setCreatedAt(LocalDateTime.now());
        apunte.setUpdatedAt(LocalDateTime.now());

        return apunteRepository.save(apunte);
    }

    @Transactional
    public Apunte updateApunte(Long id, RequestApunteDto payload) {
        Apunte apunte = findApunteOrThrow(id);

        apunte.setMateria(buscarMateria(apunte.getUsuario().getId(), payload.getMateriaId()));
        apunte.setTitulo(payload.getTitulo().trim());
        apunte.setContenido(payload.getContenido());
        apunte.setUpdatedAt(LocalDateTime.now());

        return apunteRepository.save(apunte);
    }

    @Transactional
    public boolean deleteApunte(Long id) {
        Apunte apunte = findApunteOrThrow(id);
        apunteRepository.delete(apunte);
        return true;
    }

    // La materia es opcional, pero si viene debe ser del mismo usuario
    private Materia buscarMateria(Long usuarioId, Long materiaId) {
        if (materiaId == null) {
            return null;
        }
        Materia materia = materiaService.findMateriaOrThrow(materiaId);
        if (!materia.getUsuario().getId().equals(usuarioId)) {
            throw new CustomBadRequestException("La materia no pertenece al usuario");
        }
        return materia;
    }

    private Apunte findApunteOrThrow(Long id) {
        return apunteRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El apunte con id " + id + " no existe"));
    }
}
