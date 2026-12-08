package mx.edu.utez.agenda.repository.horario;

import mx.edu.utez.agenda.model.horario.HorarioCompartido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HorarioCompartidoRepository extends JpaRepository<HorarioCompartido, Long> {

    Optional<HorarioCompartido> findByCodigoUnico(String codigoUnico);

    boolean existsByCodigoUnico(String codigoUnico);

}
