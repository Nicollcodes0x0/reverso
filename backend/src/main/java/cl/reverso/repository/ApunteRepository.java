package cl.reverso.repository;

import cl.reverso.entity.Apunte;
import cl.reverso.entity.TipoApunte;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ApunteRepository extends JpaRepository<Apunte, Long> {

    @EntityGraph(attributePaths = {"estudiante", "asignatura"})
    Optional<Apunte> findWithDetalleById(Long id);

    boolean existsByEstudianteIdAndTituloIgnoreCaseAndEliminadoFalse(Long estudianteId, String titulo);

    boolean existsByEstudianteIdAndTituloIgnoreCaseAndEliminadoFalseAndIdNot(Long estudianteId, String titulo, Long id);

    /** Cuaderno de un estudiante, con búsqueda y filtro por tipo. */
    @EntityGraph(attributePaths = {"estudiante", "asignatura"})
    @Query("""
            select a from Apunte a
            where a.estudiante.id = :estudianteId and a.eliminado = false
              and (:tipo is null or a.tipo = :tipo)
              and (lower(a.titulo) like :patron or lower(a.contenido) like :patron)
            """)
    Page<Apunte> buscarDelEstudiante(@Param("estudianteId") Long estudianteId, @Param("patron") String patron,
                                     @Param("tipo") TipoApunte tipo, Pageable pageable);

    /** Apuntes de los estudiantes inscritos en algún curso activo del docente. */
    @EntityGraph(attributePaths = {"estudiante", "asignatura"})
    @Query("""
            select a from Apunte a
            where a.eliminado = :eliminado
              and (lower(a.titulo) like :patron or lower(a.estudiante.nombre) like :patron)
              and a.estudiante.id in (select i.estudiante.id from Inscripcion i
                    where i.curso.docente.id = :docenteId and i.curso.eliminado = false
                      and (:cursoId is null or i.curso.id = :cursoId))
            """)
    Page<Apunte> buscarDelDocente(@Param("docenteId") Long docenteId, @Param("cursoId") Long cursoId,
                                  @Param("patron") String patron, @Param("eliminado") boolean eliminado,
                                  Pageable pageable);
}
