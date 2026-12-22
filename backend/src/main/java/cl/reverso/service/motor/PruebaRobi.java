package cl.reverso.service.motor;

import cl.reverso.dto.ensenanza.ResultadoPruebaDto;
import cl.reverso.entity.Paso;
import cl.reverso.entity.TipoPatron;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resultado de una prueba de Robi, común a todas las estrategias.
 *
 * @param correcta        si resolvió bien todos los casos de prueba
 * @param casos           traza de cada caso
 * @param patron          patrón de error detectado (entre los que activó el docente), o null
 * @param pasoConError    primer paso donde Robi se confundió, o null
 * @param mensajeRobi     lo que dice Robi
 * @param primerResultado resultado numérico del primer caso (solo cálculo; para el historial)
 * @param pasos           pasos a guardar en la versión
 */
public record PruebaRobi(boolean correcta, List<ResultadoPruebaDto.TrazaCaso> casos, TipoPatron patron,
                         Integer pasoConError, String mensajeRobi, BigDecimal primerResultado, List<Paso> pasos) {
}
