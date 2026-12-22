package cl.reverso.service;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.historial.RegistroCambioDto;
import cl.reverso.entity.AccionCambio;
import cl.reverso.entity.TipoRecursoAuditado;
import org.springframework.data.domain.Pageable;

/** Historial de cambios: quién hizo qué y cuándo. */
public interface HistorialService {

    /** Anota un cambio dentro de la transacción que lo hizo (falla si no hay una abierta). */
    void registrar(Long docenteId, TipoRecursoAuditado tipo, Long recursoId, String nombre,
                   AccionCambio accion, String detalle);

    /** Historial que puede ver el docente autenticado. */
    PaginaDto<RegistroCambioDto> listar(TipoRecursoAuditado tipo, Pageable pageable);
}
