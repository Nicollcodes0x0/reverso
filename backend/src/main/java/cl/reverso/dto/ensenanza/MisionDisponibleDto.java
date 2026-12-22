package cl.reverso.dto.ensenanza;

import cl.reverso.dto.mision.AsignaturaDto;
import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoEnsenanza;

/** Tarjeta de misión en el mundo del estudiante, con su avance. */
public record MisionDisponibleDto(Long id, String titulo, String objetivo, String curso,
                                  AsignaturaDto asignatura, TipoEnsenanza tipoEnsenanza,
                                  TipoCalculo tipoCalculo, String miEstado) {
}
