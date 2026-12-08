package mx.edu.utez.agenda.service.sesion;

import mx.edu.utez.agenda.controller.materia.dto.RequestSesionDto;
import mx.edu.utez.agenda.exception.custom.CustomBadRequestException;
import mx.edu.utez.agenda.exception.custom.CustomNotFoundException;
import mx.edu.utez.agenda.model.materia.Materia;
import mx.edu.utez.agenda.model.sesion.SesionClase;
import mx.edu.utez.agenda.repository.materia.MateriaRepository;
import mx.edu.utez.agenda.repository.sesion.SesionClaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
public class SesionClaseService {

    // Inyeccion de dependencias
    private final SesionClaseRepository sesionRepository;
    private final MateriaRepository materiaRepository;

    public SesionClaseService(SesionClaseRepository sesionRepository, MateriaRepository materiaRepository) {
        this.sesionRepository = sesionRepository;
        this.materiaRepository = materiaRepository;
    }

    // Revisa que la hora este bien y que no se cruce con otra clase del mismo dia.
    // materiaIgnorar: al editar una materia no se compara contra sus propias sesiones
    // sesionIgnorar: al editar una sesion no se compara contra ella misma
    public void validarEmpalme(Long usuarioId, RequestSesionDto sesion, Long materiaIgnorar, Long sesionIgnorar) {
        if (!sesion.getHoraInicio().isBefore(sesion.getHoraFin())) {
            throw new CustomBadRequestException("El " + sesion.getDiaSemana()
                    + " la hora de inicio debe ser antes que la hora de fin");
        }

        List<SesionClase> existentes =
                sesionRepository.findByMateriaUsuarioIdAndDiaSemana(usuarioId, sesion.getDiaSemana());

        for (SesionClase e : existentes) {
            if (materiaIgnorar != null && e.getMateria().getId().equals(materiaIgnorar)) {
                continue;
            }
            if (sesionIgnorar != null && e.getId().equals(sesionIgnorar)) {
                continue;
            }
            if (seCruzan(sesion.getHoraInicio(), sesion.getHoraFin(), e.getHoraInicio(), e.getHoraFin())) {
                throw new CustomBadRequestException("El " + sesion.getDiaSemana() + " de "
                        + sesion.getHoraInicio() + " a " + sesion.getHoraFin()
                        + " se empalma con " + e.getMateria().getNombre()
                        + " (" + e.getHoraInicio() + " - " + e.getHoraFin() + ")");
            }
        }
    }

    // Dos horarios se cruzan si uno empieza antes de que el otro termine
    public boolean seCruzan(LocalTime inicio1, LocalTime fin1, LocalTime inicio2, LocalTime fin2) {
        return inicio1.isBefore(fin2) && inicio2.isBefore(fin1);
    }

    // Guarda una sesion ya validada
    public SesionClase guardar(Materia materia, RequestSesionDto payload) {
        SesionClase sesion = new SesionClase();
        sesion.setMateria(materia);
        sesion.setDiaSemana(payload.getDiaSemana());
        sesion.setHoraInicio(payload.getHoraInicio());
        sesion.setHoraFin(payload.getHoraFin());
        sesion.setDocenciaAula(payload.getDocenciaAula().trim());
        return sesionRepository.save(sesion);
    }

    // POST /sesion  (agrega un dia mas a una materia)
    @Transactional
    public SesionClase createSesion(RequestSesionDto payload) {
        if (payload.getMateriaId() == null) {
            throw new CustomBadRequestException("La materia es obligatoria");
        }
        Materia materia = materiaRepository.findById(payload.getMateriaId())
                .orElseThrow(() -> new CustomNotFoundException("La materia con id " + payload.getMateriaId() + " no existe"));

        validarEmpalme(materia.getUsuario().getId(), payload, null, null);
        return guardar(materia, payload);
    }

    // PUT /sesion/{id}
    @Transactional
    public SesionClase updateSesion(Long id, RequestSesionDto payload) {
        SesionClase sesion = findSesionOrThrow(id);

        validarEmpalme(sesion.getMateria().getUsuario().getId(), payload, null, id);

        sesion.setDiaSemana(payload.getDiaSemana());
        sesion.setHoraInicio(payload.getHoraInicio());
        sesion.setHoraFin(payload.getHoraFin());
        sesion.setDocenciaAula(payload.getDocenciaAula().trim());
        return sesionRepository.save(sesion);
    }

    // DELETE /sesion/{id}
    @Transactional
    public boolean deleteSesion(Long id) {
        SesionClase sesion = findSesionOrThrow(id);
        sesionRepository.delete(sesion);
        return true;
    }

    private SesionClase findSesionOrThrow(Long id) {
        return sesionRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La sesion con id " + id + " no existe"));
    }
}
