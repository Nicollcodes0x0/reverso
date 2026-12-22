package cl.reverso.repository;

import cl.reverso.entity.Curso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CursoRepository extends JpaRepository<Curso, Long> {

    Optional<Curso> findByCodigoIgnoreCaseAndEliminadoFalse(String codigo);

    boolean existsByCodigoIgnoreCase(String codigo);

    Optional<Curso> findByIdAndDocenteIdAndEliminadoFalse(Long id, Long docenteId);

    boolean existsByDocenteIdAndAnioAndNombreIgnoreCaseAndEliminadoFalse(Long docenteId, int anio, String nombre);

    boolean existsByDocenteIdAndAnioAndNombreIgnoreCaseAndEliminadoFalseAndIdNot(Long docenteId, int anio,
                                                                                 String nombre, Long id);

    Page<Curso> findByDocenteIdAndEliminadoTrue(Long docenteId, Pageable pageable);

    @Query("""
            select c from Curso c where c.docente.id = :docenteId and c.eliminado = false
              and (lower(c.nombre) like :patron or lower(c.codigo) like :patron)
            """)
    Page<Curso> buscarDelDocente(@Param("docenteId") Long docenteId, @Param("patron") String patron, Pageable pageable);

    /** Cursos del docente con su cantidad de estudiantes, en una sola consulta (sin N+1). */
    @Query("""
            select c.id as id, c.nombre as nombre, c.codigo as codigo, c.anio as anio,
                   count(i.id) as estudiantes
            from Curso c left join Inscripcion i on i.curso = c
            where c.docente.id = :docenteId and c.eliminado = false
            group by c.id, c.nombre, c.codigo, c.anio
            order by c.nombre
            """)
    List<CursoConConteo> resumenPorDocente(@Param("docenteId") Long docenteId);

    /** Proyección de {@link #resumenPorDocente(Long)}. */
    interface CursoConConteo {
        Long getId();
        String getNombre();
        String getCodigo();
        int getAnio();
        long getEstudiantes();
    }
}
