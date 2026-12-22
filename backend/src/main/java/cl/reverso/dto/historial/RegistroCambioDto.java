package cl.reverso.dto.historial;

import cl.reverso.entity.AccionCambio;
import cl.reverso.entity.RegistroCambio;
import cl.reverso.entity.TipoRecursoAuditado;

import java.time.Instant;

/** Quién ({@code usuario}) hizo qué ({@code accion}, {@code detalle}) y cuándo. */
public record RegistroCambioDto(Long id, TipoRecursoAuditado tipoRecurso, Long recursoId, String nombreRecurso,
                                AccionCambio accion, String detalle, String usuario, Instant fecha) {

    public static RegistroCambioDto de(RegistroCambio r) {
        return new RegistroCambioDto(r.getId(), r.getTipoRecurso(), r.getRecursoId(), r.getNombreRecurso(),
                r.getAccion(), r.getDetalle(), r.getCreadoPor(), r.getCreadoEn());
    }
}
