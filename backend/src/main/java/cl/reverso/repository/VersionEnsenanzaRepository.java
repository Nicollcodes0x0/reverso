package cl.reverso.repository;

import cl.reverso.entity.TipoPatron;
import cl.reverso.entity.VersionEnsenanza;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VersionEnsenanzaRepository extends JpaRepository<VersionEnsenanza, Long> {

    /** Historial de versiones con sus pasos cargados de una vez. */
    @EntityGraph(attributePaths = {"pasos"})
    List<VersionEnsenanza> findByEnsenanzaIdOrderByNumeroAsc(Long ensenanzaId);

    /** Cuántos estudiantes distintos cayeron en cada patrón de error en una misión. */
    @Query("""
            select v.patronDetectado as patron, count(distinct v.ensenanza.estudiante.id) as estudiantes
            from VersionEnsenanza v
            where v.ensenanza.mision.id = :misionId and v.patronDetectado is not null
            group by v.patronDetectado
            order by count(distinct v.ensenanza.estudiante.id) desc
            """)
    List<ConteoPatron> contarPatronesPorMision(@Param("misionId") Long misionId);

    /** Último patrón detectado por enseñanza de una misión (para la tabla de evidencia). */
    @Query("""
            select v.ensenanza.id as ensenanzaId, v.patronDetectado as patron from VersionEnsenanza v
            where v.ensenanza.mision.id = :misionId and v.patronDetectado is not null
              and v.numero = (select max(v2.numero) from VersionEnsenanza v2
                              where v2.ensenanza = v.ensenanza and v2.patronDetectado is not null)
            """)
    List<UltimoPatron> ultimoPatronPorEnsenanza(@Param("misionId") Long misionId);

    /** Estudiantes distintos por patrón de error en todas las misiones vigentes de un docente (panel). */
    @Query("""
            select v.patronDetectado as patron, count(distinct v.ensenanza.estudiante.id) as estudiantes
            from VersionEnsenanza v
            where v.ensenanza.mision.docente.id = :docenteId and v.ensenanza.mision.eliminada = false
              and v.patronDetectado is not null
            group by v.patronDetectado
            order by count(distinct v.ensenanza.estudiante.id) desc
            """)
    List<ConteoPatron> contarPatronesPorDocente(@Param("docenteId") Long docenteId);

    /** Total de explicaciones (versiones) que los estudiantes le dieron a Robi en las misiones del docente. */
    @Query("""
            select count(v) from VersionEnsenanza v
            where v.ensenanza.mision.docente.id = :docenteId and v.ensenanza.mision.eliminada = false
            """)
    long contarExplicacionesDelDocente(@Param("docenteId") Long docenteId);

    interface ConteoPatron {
        TipoPatron getPatron();
        long getEstudiantes();
    }

    interface UltimoPatron {
        Long getEnsenanzaId();
        TipoPatron getPatron();
    }
}
