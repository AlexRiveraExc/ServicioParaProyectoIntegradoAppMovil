package mx.edu.utez.agenda.repository.materia;

import mx.edu.utez.agenda.model.materia.Materia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MateriaRepository extends JpaRepository<Materia, Long> {

    List<Materia> findByUsuarioIdOrderByNombre(Long usuarioId);

    // Para validar duplicados sin importar mayusculas
    Optional<Materia> findByUsuarioIdAndNombreIgnoreCase(Long usuarioId, String nombre);

}
