package mx.edu.utez.agenda.service.horario;

import mx.edu.utez.agenda.controller.horario.dto.RequestImportarDto;
import mx.edu.utez.agenda.controller.materia.dto.RequestSesionDto;
import mx.edu.utez.agenda.exception.custom.CustomBadRequestException;
import mx.edu.utez.agenda.exception.custom.CustomNotFoundException;
import mx.edu.utez.agenda.model.horario.HorarioCompartido;
import mx.edu.utez.agenda.model.materia.Materia;
import mx.edu.utez.agenda.model.sesion.SesionClase;
import mx.edu.utez.agenda.model.usuario.Usuario;
import mx.edu.utez.agenda.repository.horario.HorarioCompartidoRepository;
import mx.edu.utez.agenda.repository.materia.MateriaRepository;
import mx.edu.utez.agenda.service.materia.MateriaService;
import mx.edu.utez.agenda.service.sesion.SesionClaseService;
import mx.edu.utez.agenda.service.usuario.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class HorarioCompartidoService {

    // Inyeccion de dependencias
    private final HorarioCompartidoRepository horarioRepository;
    private final MateriaRepository materiaRepository;
    private final UsuarioService usuarioService;
    private final MateriaService materiaService;
    private final SesionClaseService sesionService;

    public HorarioCompartidoService(HorarioCompartidoRepository horarioRepository, MateriaRepository materiaRepository,
                                    UsuarioService usuarioService, MateriaService materiaService,
                                    SesionClaseService sesionService) {
        this.horarioRepository = horarioRepository;
        this.materiaRepository = materiaRepository;
        this.usuarioService = usuarioService;
        this.materiaService = materiaService;
        this.sesionService = sesionService;
    }

    // Genera un codigo tipo HOR-8492 para compartir el horario
    @Transactional
    public HorarioCompartido compartir(Long usuarioId) {
        Usuario usuario = usuarioService.findUserOrThrow(usuarioId);

        if (materiaRepository.findByUsuarioIdOrderByNombre(usuarioId).isEmpty()) {
            throw new CustomBadRequestException("No tienes materias para compartir");
        }

        Random random = new Random();
        String codigo = "HOR-" + (1000 + random.nextInt(9000));
        while (horarioRepository.existsByCodigoUnico(codigo)) {
            codigo = "HOR-" + (1000 + random.nextInt(9000));
        }

        HorarioCompartido horario = new HorarioCompartido();
        horario.setCodigoUnico(codigo);
        horario.setUsuarioOrigen(usuario);
        horario.setCreatedAt(LocalDateTime.now());

        return horarioRepository.save(horario);
    }

    // Copia las materias y sesiones del dueno del codigo al usuario que lo importa
    @Transactional
    public List<Materia> importar(RequestImportarDto payload) {
        Usuario destino = usuarioService.findUserOrThrow(payload.getUsuarioId());
        String codigo = payload.getCodigo().trim().toUpperCase();

        HorarioCompartido horario = horarioRepository.findByCodigoUnico(codigo)
                .orElseThrow(() -> new CustomNotFoundException("El codigo " + codigo + " no existe"));

        if (horario.getUsuarioOrigen().getId().equals(destino.getId())) {
            throw new CustomBadRequestException("No puedes importar tu propio horario");
        }

        List<Materia> materiasOrigen =
                materiaRepository.findByUsuarioIdOrderByNombre(horario.getUsuarioOrigen().getId());

        // Primero se valida todo y despues se guarda
        for (Materia m : materiasOrigen) {
            materiaService.validarDuplicado(destino.getId(), m.getNombre(), null);
            for (SesionClase s : m.getSesiones()) {
                sesionService.validarEmpalme(destino.getId(), convertir(s), null, null);
            }
        }

        for (Materia m : materiasOrigen) {
            Materia nueva = new Materia();
            nueva.setUsuario(destino);
            nueva.setNombre(m.getNombre());
            nueva.setColorHex(m.getColorHex());
            nueva.setCreatedAt(LocalDateTime.now());
            materiaRepository.save(nueva);

            List<SesionClase> sesiones = new ArrayList<>();
            for (SesionClase s : m.getSesiones()) {
                sesiones.add(sesionService.guardar(nueva, convertir(s)));
            }
            nueva.setSesiones(sesiones);
        }

        return materiaRepository.findByUsuarioIdOrderByNombre(destino.getId());
    }

    private RequestSesionDto convertir(SesionClase s) {
        RequestSesionDto dto = new RequestSesionDto();
        dto.setDiaSemana(s.getDiaSemana());
        dto.setHoraInicio(s.getHoraInicio());
        dto.setHoraFin(s.getHoraFin());
        dto.setDocenciaAula(s.getDocenciaAula());
        return dto;
    }
}
