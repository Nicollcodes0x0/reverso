package cl.reverso.dto.mision;

import cl.reverso.entity.EstadoMision;
import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoEnsenanza;

import java.time.Instant;

/**
 * Fila del listado de misiones del docente.
 * {@code avance} es el porcentaje del curso que completó la misión (lo calcula el backend).
 */
public record MisionResumenDto(Long id, String titulo, String objetivo, String codigoOA,
                               AsignaturaDto asignatura, TipoEnsenanza tipoEnsenanza,
                               TipoCalculo tipoCalculo, EstadoMision estado, String curso,
                               long estudiantes, long completaron, double avance,
                               Instant actualizadoEn, Instant eliminadaEn) {
}
