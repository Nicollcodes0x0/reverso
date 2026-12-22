package cl.reverso.repository;

import cl.reverso.entity.EstadoEnsenanza;
import cl.reverso.entity.Ensenanza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EnsenanzaRepository extends JpaRepository<Ensenanza, Long> {

    Optional<Ensenanza> findByEstudianteIdAndMisionId(Long estudianteId, Long misionId);

    boolean existsByMisionId(Long misionId);

    /** Estado de las enseñanzas de un estudiante para un grupo de misiones (una sola consulta). */
    @Query("""
            select e.mision.id as misionId, e.estado as estado from Ensenanza e
            where e.estudiante.id = :estudianteId and e.mision.id in :misionIds
            """)
    List<EstadoPorMision> estadosDelEstudiante(@Param("estudianteId") Long estudianteId,
                                               @Param("misionIds") Collection<Long> misionIds);

    /** Evidencia por estudiante para el resumen docente; trae al estudiante en el mismo SELECT. */
    @Query("""
            select e from Ensenanza e join fetch e.estudiante
            where e.mision.id = :misionId
            order by e.estudiante.nombre
            """)
    List<Ensenanza> findByMisionConEstudiante(@Param("misionId") Long misionId);

    /** Indicadores agregados de las misiones de un docente (panel). */
    @Query("""
            select count(e) as total,
                   sum(case when e.estado = cl.reverso.entity.EstadoEnsenanza.COMPLETADA then 1 else 0 end) as completadas,
                   sum(case when e.inicialCorrecta = true then 1 else 0 end) as inicialesCorrectas,
                   sum(case when e.transferenciaCorrecta = true then 1 else 0 end) as transferenciasCorrectas
            from Ensenanza e
            where e.mision.docente.id = :docenteId and e.mision.eliminada = false
            """)
    Indicadores indicadoresDelDocente(@Param("docenteId") Long docenteId);

    long countByMisionIdAndEstado(Long misionId, EstadoEnsenanza estado);

    /** Enseñanzas completadas por misión, para varias misiones a la vez (listado del docente). */
    @Query("""
            select e.mision.id as id, count(e) as total from Ensenanza e
            where e.mision.id in :ids and e.estado = cl.reverso.entity.EstadoEnsenanza.COMPLETADA
            group by e.mision.id
            """)
    List<InscripcionRepository.Conteo> completadasPorMision(@Param("ids") Collection<Long> ids);

    /** Estudiantes distintos que enseñaron a Robi sin que él cayera nunca en un patrón de error. */
    @Query("""
            select count(distinct e.estudiante.id) from Ensenanza e
            where e.mision.docente.id = :docenteId and e.mision.eliminada = false
              and not exists (select v.id from VersionEnsenanza v where v.ensenanza = e and v.patronDetectado is not null)
            """)
    long estudiantesSinErrores(@Param("docenteId") Long docenteId);

    interface EstadoPorMision {
        Long getMisionId();
        EstadoEnsenanza getEstado();
    }

    interface Indicadores {
        Long getTotal();
        Long getCompletadas();
        Long getInicialesCorrectas();
        Long getTransferenciasCorrectas();
    }
}
