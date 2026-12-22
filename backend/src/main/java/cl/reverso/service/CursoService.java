package cl.reverso.service;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.curso.CursoDetalleDto;
import cl.reverso.dto.curso.CursoForm;
import cl.reverso.dto.curso.EstudianteCursoDto;
import org.springframework.data.domain.Pageable;

/** CRUD de los cursos del docente autenticado. */
public interface CursoService {

    PaginaDto<CursoDetalleDto> listar(String texto, Pageable pageable);

    CursoDetalleDto obtener(Long id);

    CursoDetalleDto crear(CursoForm form);

    CursoDetalleDto actualizar(Long id, CursoForm form);

    /** Eliminación lógica. No se permite si el curso tiene misiones publicadas. */
    void eliminar(Long id);

    PaginaDto<CursoDetalleDto> papelera(Pageable pageable);

    CursoDetalleDto restaurar(Long id);

    /** Estudiantes de los cursos del docente ({@code cursoId} opcional). */
    PaginaDto<EstudianteCursoDto> estudiantes(Long cursoId, String texto, Pageable pageable);
}
