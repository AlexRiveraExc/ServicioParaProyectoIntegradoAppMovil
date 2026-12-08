package mx.edu.utez.agenda.service.materia;

import mx.edu.utez.agenda.controller.materia.dto.RequestMateriaDto;
import mx.edu.utez.agenda.controller.materia.dto.RequestSesionDto;
import mx.edu.utez.agenda.exception.custom.CustomBadRequestException;
import mx.edu.utez.agenda.exception.custom.CustomNotFoundException;
import mx.edu.utez.agenda.model.apunte.Apunte;
import mx.edu.utez.agenda.model.materia.Materia;
import mx.edu.utez.agenda.model.sesion.SesionClase;
import mx.edu.utez.agenda.model.usuario.Usuario;
import mx.edu.utez.agenda.repository.apunte.ApunteRepository;
import mx.edu.utez.agenda.repository.materia.MateriaRepository;
import mx.edu.utez.agenda.repository.sesion.SesionClaseRepository;
import mx.edu.utez.agenda.service.sesion.SesionClaseService;
import mx.edu.utez.agenda.service.usuario.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MateriaService {

    // Inyeccion de dependencias
    private final MateriaRepository materiaRepository;
    private final SesionClaseRepository sesionRepository;
    private final ApunteRepository apunteRepository;
    private final UsuarioService usuarioService;
    private final SesionClaseService sesionService;

    public MateriaService(MateriaRepository materiaRepository, SesionClaseRepository sesionRepository,
                          ApunteRepository apunteRepository, UsuarioService usuarioService,
                          SesionClaseService sesionService) {
        this.materiaRepository = materiaRepository;
        this.sesionRepository = sesionRepository;
        this.apunteRepository = apunteRepository;
        this.usuarioService = usuarioService;
        this.sesionService = sesionService;
    }

    // Servicios
    public List<Materia> getMateriasByUsuario(Long usuarioId) {
        usuarioService.findUserOrThrow(usuarioId);
        return materiaRepository.findByUsuarioIdOrderByNombre(usuarioId);
    }

    public Materia getMateriaById(Long id) {
        return findMateriaOrThrow(id);
    }

    @Transactional
    public Materia createMateria(RequestMateriaDto payload) {
        Usuario usuario = usuarioService.findUserOrThrow(payload.getUsuarioId());
        String nombre = normalizar(payload.getNombre());

        validarDuplicado(usuario.getId(), nombre, null);
        validarSesiones(usuario.getId(), payload.getSesiones(), null);

        Materia materia = new Materia();
        materia.setUsuario(usuario);
        materia.setNombre(nombre);
        materia.setColorHex(payload.getColorHex().toUpperCase());
        materia.setCreatedAt(LocalDateTime.now());
        materiaRepository.save(materia);

        List<SesionClase> sesiones = new ArrayList<>();
        for (RequestSesionDto s : payload.getSesiones()) {
            sesiones.add(sesionService.guardar(materia, s));
        }
        materia.setSesiones(sesiones);

        return materia;
    }

    // Actualiza nombre, color y reemplaza todos sus dias
    @Transactional
    public Materia updateMateria(Long id, RequestMateriaDto payload) {
        Materia materia = findMateriaOrThrow(id);
        Long usuarioId = materia.getUsuario().getId();
        String nombre = normalizar(payload.getNombre());

        validarDuplicado(usuarioId, nombre, id);
        validarSesiones(usuarioId, payload.getSesiones(), id);

        materia.setNombre(nombre);
        materia.setColorHex(payload.getColorHex().toUpperCase());
        materiaRepository.save(materia);

        sesionRepository.deleteAll(sesionRepository.findByMateriaId(id));

        List<SesionClase> sesiones = new ArrayList<>();
        for (RequestSesionDto s : payload.getSesiones()) {
            sesiones.add(sesionService.guardar(materia, s));
        }
        materia.setSesiones(sesiones);

        return materia;
    }

    @Transactional
    public boolean deleteMateria(Long id) {
        Materia materia = findMateriaOrThrow(id);

        // Los apuntes de la materia se quedan como notas generales
        List<Apunte> apuntes = apunteRepository.findByMateriaId(id);
        for (Apunte a : apuntes) {
            a.setMateria(null);
            apunteRepository.save(a);
        }

        sesionRepository.deleteAll(sesionRepository.findByMateriaId(id));
        materiaRepository.delete(materia);
        return true;
    }

    // Quita espacios de mas: "  Bases   de datos " -> "Bases de datos"
    public String normalizar(String nombre) {
        return nombre.trim().replaceAll("\\s+", " ");
    }

    // No se permiten dos materias con el mismo nombre (sin importar mayusculas)
    public void validarDuplicado(Long usuarioId, String nombre, Long materiaIgnorar) {
        Optional<Materia> existe = materiaRepository.findByUsuarioIdAndNombreIgnoreCase(usuarioId, nombre);
        if (existe.isPresent() && !existe.get().getId().equals(materiaIgnorar)) {
            throw new CustomBadRequestException("Ya tienes la materia \"" + existe.get().getNombre()
                    + "\", mejor editala");
        }
    }

    // Revisa los dias que vienen en la peticion contra la base de datos y entre ellos
    public void validarSesiones(Long usuarioId, List<RequestSesionDto> sesiones, Long materiaIgnorar) {
        for (int i = 0; i < sesiones.size(); i++) {
            RequestSesionDto s = sesiones.get(i);
            sesionService.validarEmpalme(usuarioId, s, materiaIgnorar, null);

            for (int j = i + 1; j < sesiones.size(); j++) {
                RequestSesionDto otra = sesiones.get(j);
                if (s.getDiaSemana().equals(otra.getDiaSemana())
                        && sesionService.seCruzan(s.getHoraInicio(), s.getHoraFin(), otra.getHoraInicio(), otra.getHoraFin())) {
                    throw new CustomBadRequestException("Tienes dos horarios que se cruzan el " + s.getDiaSemana());
                }
            }
        }
    }

    public Materia findMateriaOrThrow(Long id) {
        return materiaRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La materia con id " + id + " no existe"));
    }
}
