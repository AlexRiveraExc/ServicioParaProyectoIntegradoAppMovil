package mx.edu.utez.agenda.repository.sesion;

import mx.edu.utez.agenda.model.sesion.SesionClase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SesionClaseRepository extends JpaRepository<SesionClase, Long> {

    List<SesionClase> findByMateriaId(Long materiaId);

    // Todas las sesiones de un usuario en un dia (para revisar empalmes)
    List<SesionClase> findByMateriaUsuarioIdAndDiaSemana(Long usuarioId, String diaSemana);

}
