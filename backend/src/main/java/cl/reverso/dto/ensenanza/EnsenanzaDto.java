package cl.reverso.dto.ensenanza;

import cl.reverso.entity.EstadoEnsenanza;
import cl.reverso.entity.Operacion;
import cl.reverso.entity.TipoPatron;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Avance del estudiante en una misión, con su historial de versiones.
 * Las soluciones ({@code resultadoTransferencia}, {@code ordenCorrectoTransferencia}) solo
 * se envían cuando la misión ya está completada.
 */
public record EnsenanzaDto(EstadoEnsenanza estado, BigDecimal respuestaInicial, List<Long> ordenInicial,
                           String explicacionInicial,
                           List<Version> versiones,
                           BigDecimal respuestaTransferencia, List<Long> ordenTransferencia,
                           Boolean transferenciaCorrecta,
                           BigDecimal resultadoTransferencia, List<String> ordenCorrectoTransferencia,
                           String reflexion) {

    public record Version(int numero, boolean correcta, BigDecimal resultadoObtenido, TipoPatron patronDetectado,
                          String justificacion, Instant creadaEn, List<PasoDto> pasos) { }

    /** Paso de cálculo (operación y operandos) o de secuencia (tarjeta y texto). */
    public record PasoDto(int orden, Operacion operacion, String operandoA, String operandoB,
                          Long tarjetaId, String texto) { }
}
