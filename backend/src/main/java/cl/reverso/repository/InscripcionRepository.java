package cl.reverso.repository;

import cl.reverso.entity.Inscripcion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    boolean existsByEstudianteIdAndCursoId(Long estudianteId, Long cursoId);

    long countByCursoId(Long cursoId);

    /** ¿El estudiante está en algún curso activo de este docente? */
    @Query("""
            select count(i) > 0 from Inscripcion i
            where i.estudiante.id = :estudianteId and i.curso.docente.id = :docenteId and i.curso.eliminado = false
            """)
    boolean esEstudianteDelDocente(@Param("estudianteId") Long estudianteId, @Param("docenteId") Long docenteId);

    /** Docentes de los cursos activos del estudiante (para dejar el cambio en su historial). */
    @Query("""
            select distinct i.curso.docente.id from Inscripcion i
            where i.estudiante.id = :estudianteId and i.curso.eliminado = false
            """)
    List<Long> docentesDelEstudiante(@Param("estudianteId") Long estudianteId);

    @Query("""
            select count(i) > 0 from Inscripcion i
            where i.estudiante.id = :estudianteId and i.curso.eliminado = false
              and i.curso.docente.planIA = cl.reverso.entity.PlanIA.PREMIUM
            """)
    boolean tieneDocentePremium(@Param("estudianteId") Long estudianteId);

    /** Estudiantes del docente, con búsqueda por nombre y filtro por curso. */
    @Query(value = """
            select i from Inscripcion i join fetch i.estudiante e join fetch i.curso c
            where c.docente.id = :docenteId and c.eliminado = false
              and (:cursoId is null or c.id = :cursoId) and lower(e.nombre) like :patron
            """,
            countQuery = """
            select count(i) from Inscripcion i
            where i.curso.docente.id = :docenteId and i.curso.eliminado = false
              and (:cursoId is null or i.curso.id = :cursoId) and lower(i.estudiante.nombre) like :patron
            """)
    Page<Inscripcion> buscarDelDocente(@Param("docenteId") Long docenteId, @Param("cursoId") Long cursoId,
                                       @Param("patron") String patron, Pageable pageable);

    /** Estudiantes por curso para varios cursos a la vez (evita N+1 en el listado). */
    @Query("select i.curso.id as id, count(i) as total from Inscripcion i where i.curso.id in :ids group by i.curso.id")
    List<Conteo> contarPorCurso(@Param("ids") Collection<Long> ids);

    /** Par (id, total) usado por las consultas de conteo agrupado. */
    interface Conteo {
        Long getId();
        long getTotal();
    }
}
