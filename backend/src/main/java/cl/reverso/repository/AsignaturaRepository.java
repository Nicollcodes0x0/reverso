package cl.reverso.repository;

import cl.reverso.entity.Asignatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AsignaturaRepository extends JpaRepository<Asignatura, Long> {

    List<Asignatura> findAllByOrderByNombreAsc();

    Optional<Asignatura> findByCodigo(String codigo);
}
