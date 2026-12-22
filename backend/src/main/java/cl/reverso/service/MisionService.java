package cl.reverso.service;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.mision.MisionDetalleDto;
import cl.reverso.dto.mision.MisionForm;
import cl.reverso.dto.mision.MisionResumenDto;
import cl.reverso.dto.mision.ResumenMisionDto;
import cl.reverso.entity.EstadoMision;
import org.springframework.data.domain.Pageable;

/**
 * CRUD de misiones del docente autenticado y sus transiciones de estado.
 * Todas las operaciones verifican que la misión pertenezca al docente.
 */
public interface MisionService {

    PaginaDto<MisionResumenDto> listar(String texto, EstadoMision estado, Pageable pageable);

    MisionDetalleDto obtener(Long id);

    MisionDetalleDto crear(MisionForm form);

    MisionDetalleDto actualizar(Long id, MisionForm form);

    /** Eliminación lógica: la misión pasa a la papelera. */
    void eliminar(Long id);

    PaginaDto<MisionResumenDto> papelera(Pageable pageable);

    MisionDetalleDto restaurar(Long id);

    MisionDetalleDto publicar(Long id);

    MisionDetalleDto archivar(Long id);

    MisionDetalleDto volverABorrador(Long id);

    /** Indicadores de la metodología para la misión (HU15). */
    ResumenMisionDto resumen(Long id);
}
