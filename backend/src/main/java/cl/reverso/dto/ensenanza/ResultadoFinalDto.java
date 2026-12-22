package cl.reverso.dto.ensenanza;

import java.math.BigDecimal;

/** Cierre de la misión: compara el caso inicial con el de transferencia (ganancia). */
public record ResultadoFinalDto(boolean inicialCorrecta, boolean transferenciaCorrecta,
                                BigDecimal resultadoCorrecto, int versionesNecesarias, String mensaje) {
}
