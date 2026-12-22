package cl.reverso.dto.mision;

import cl.reverso.entity.TipoEnsenanza;
import cl.reverso.entity.TipoPatron;

/** Patrón de error disponible para activar en una misión, con su pregunta sugerida y el tipo al que aplica. */
public record PatronCatalogoDto(TipoPatron tipo, TipoEnsenanza tipoEnsenanza, String descripcion,
                                String preguntaSugerida) {
}
