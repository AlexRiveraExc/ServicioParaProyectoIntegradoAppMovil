package mx.edu.utez.agenda.repository.apunte;

import mx.edu.utez.agenda.model.apunte.Apunte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApunteRepository extends JpaRepository<Apunte, Long> {

    List<Apunte> findByUsuarioIdOrderByUpdatedAtDesc(Long usuarioId);

    List<Apunte> findByUsuarioIdAndMateriaIdOrderByUpdatedAtDesc(Long usuarioId, Long materiaId);

    List<Apunte> findByMateriaId(Long materiaId);

}
