package cl.reverso.service;

import cl.reverso.dto.apunte.ApunteDto;
import cl.reverso.dto.apunte.ApunteDocenteForm;
import cl.reverso.dto.apunte.ApunteForm;
import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.entity.TipoApunte;
import org.springframework.data.domain.Pageable;

/**
 * Cuaderno del estudiante. El estudiante hace CRUD de lo suyo; el docente ve los apuntes de sus
 * cursos, puede crearlos en nombre de un estudiante, editarlos, eliminarlos y restaurarlos.
 * El permiso sobre cada apunte se revisa aquí según el rol del usuario autenticado.
 */
public interface ApunteService {

    PaginaDto<ApunteDto> misApuntes(String texto, TipoApunte tipo, Pageable pageable);

    ApunteDto obtener(Long id);

    ApunteDto crearPropio(ApunteForm form);

    ApunteDto crearParaEstudiante(ApunteDocenteForm form);

    ApunteDto actualizar(Long id, ApunteForm form);

    void eliminar(Long id);

    PaginaDto<ApunteDto> deMisCursos(Long cursoId, String texto, Pageable pageable);

    PaginaDto<ApunteDto> papelera(Pageable pageable);

    ApunteDto restaurar(Long id);
}
