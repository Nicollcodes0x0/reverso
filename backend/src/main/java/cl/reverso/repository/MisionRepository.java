package cl.reverso.repository;

import cl.reverso.entity.EstadoMision;
import cl.reverso.entity.Mision;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MisionRepository extends JpaRepository<Mision, Long> {

    /**
     * Listado del docente con búsqueda por texto y filtro opcional por estado.
     * {@code patron} llega ya en minúsculas y con comodines (por ejemplo «%mochila%»).
     * JOIN FETCH del curso para no hacer una consulta extra por fila (N+1);
     * el countQuery separado permite paginar sin traer las entidades.
     */
    @Query(value = """
            select m from Mision m join fetch m.curso c
            where m.docente.id = :docenteId
              and m.eliminada = false
              and (:estado is null or m.estado = :estado)
              and (lower(m.titulo) like :patron or lower(m.objetivo) like :patron)
            """,
            countQuery = """
            select count(m) from Mision m
            where m.docente.id = :docenteId
              and m.eliminada = false
              and (:estado is null or m.estado = :estado)
              and (lower(m.titulo) like :patron or lower(m.objetivo) like :patron)
            """)
    Page<Mision> buscarDelDocente(@Param("docenteId") Long docenteId,
                                  @Param("patron") String patron,
                                  @Param("estado") EstadoMision estado,
                                  Pageable pageable);

    /** Detalle completo: carga curso, desafíos, patrones y recursos en una consulta. */
    @EntityGraph(attributePaths = {"curso", "desafios", "patrones", "recursos"})
    Optional<Mision> findWithDetalleByIdAndEliminadaFalse(Long id);

    /** Papelera del docente (misiones eliminadas lógicamente). */
    @EntityGraph(attributePaths = {"curso"})
    Page<Mision> findByDocenteIdAndEliminadaTrue(Long docenteId, Pageable pageable);

    Optional<Mision> findByIdAndEliminadaTrue(Long id);

    boolean existsByCursoIdAndEstadoAndEliminadaFalse(Long cursoId, EstadoMision estado);

    boolean existsByDocenteIdAndTituloIgnoreCaseAndEliminadaFalse(Long docenteId, String titulo);

    boolean existsByDocenteIdAndTituloIgnoreCaseAndEliminadaFalseAndIdNot(Long docenteId, String titulo, Long id);

    /** Misiones que ve un estudiante: solo PUBLICADAS, no eliminadas y de sus cursos. */
    @Query(value = """
            select m from Mision m join fetch m.curso c
            where m.estado = cl.reverso.entity.EstadoMision.PUBLICADA
              and m.eliminada = false
              and c.id in (select i.curso.id from Inscripcion i where i.estudiante.id = :estudianteId)
            """,
            countQuery = """
            select count(m) from Mision m
            where m.estado = cl.reverso.entity.EstadoMision.PUBLICADA
              and m.eliminada = false
              and m.curso.id in (select i.curso.id from Inscripcion i where i.estudiante.id = :estudianteId)
            """)
    Page<Mision> publicadasParaEstudiante(@Param("estudianteId") Long estudianteId, Pageable pageable);

    /** ¿Puede este estudiante ver esta misión? (publicada y de uno de sus cursos). */
    @Query("""
            select count(m) > 0 from Mision m
            where m.id = :misionId
              and m.estado = cl.reverso.entity.EstadoMision.PUBLICADA
              and m.eliminada = false
              and m.curso.id in (select i.curso.id from Inscripcion i where i.estudiante.id = :estudianteId)
            """)
    boolean esVisibleParaEstudiante(@Param("misionId") Long misionId, @Param("estudianteId") Long estudianteId);

    /** Cantidad de misiones del docente por estado, para el panel. */
    @Query("""
            select m.estado as estado, count(m) as total from Mision m
            where m.docente.id = :docenteId and m.eliminada = false
            group by m.estado
            """)
    List<ConteoPorEstado> contarPorEstado(@Param("docenteId") Long docenteId);

    /**
     * «Cupos» de las misiones publicadas: suma, por cada misión publicada, de los estudiantes de su curso.
     * Es el denominador del avance promedio del panel.
     */
    @Query("""
            select count(i) from Mision m, Inscripcion i
            where i.curso = m.curso and m.docente.id = :docenteId and m.eliminada = false
              and m.estado = cl.reverso.entity.EstadoMision.PUBLICADA
            """)
    long contarCuposPublicados(@Param("docenteId") Long docenteId);

    /** Enseñanzas completadas en las misiones publicadas del docente. */
    @Query("""
            select count(e) from Ensenanza e
            where e.mision.docente.id = :docenteId and e.mision.eliminada = false
              and e.mision.estado = cl.reverso.entity.EstadoMision.PUBLICADA
              and e.estado = cl.reverso.entity.EstadoEnsenanza.COMPLETADA
            """)
    long contarCompletadasPublicadas(@Param("docenteId") Long docenteId);

    interface ConteoPorEstado {
        EstadoMision getEstado();
        long getTotal();
    }
}
