package cl.reverso.dto.ensenanza;

import cl.reverso.entity.EstadoEnsenanza;
import cl.reverso.entity.Operacion;
import cl.reverso.entity.TipoPatron;

import java.math.BigDecimal;
import java.util.List;

/**
 * Lo que hizo Robi con la enseñanza: la traza de cada caso de prueba paso a paso,
 * si acertó y, si no, la pregunta guía del patrón de error (nunca la solución).
 * {@code pasoConError} es el primer paso donde Robi se confundió (para «Me confundí en el paso 2»).
 */
public record ResultadoPruebaDto(int version, boolean correcta, List<TrazaCaso> casos,
                                 TipoPatron patronDetectado, String preguntaGuia, String mensajeRobi,
                                 Integer pasoConError, EstadoEnsenanza estado) {

    /**
     * Traza de un caso. En cálculo se llenan {@code pasos} y {@code resultado};
     * en secuencia, {@code tarjetas} con el estado de cada una.
     */
    public record TrazaCaso(Long desafioId, String enunciado, List<PasoTraza> pasos,
                            BigDecimal resultado, List<TarjetaTraza> tarjetas, boolean correcto, String error) { }

    public record PasoTraza(int orden, Operacion operacion, String operandoA, BigDecimal valorA,
                            String operandoB, BigDecimal valorB, BigDecimal resultado) { }

    /**
     * @param orden  posición en lo que enseñó el estudiante (nula si es un paso que faltó)
     * @param estado CORRECTO, FUERA_DE_ORDEN, DISTRACTOR o FALTA
     */
    public record TarjetaTraza(Integer orden, Long tarjetaId, String texto, String estado) { }
}
