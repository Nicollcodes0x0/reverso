package cl.reverso.service.motor;

import cl.reverso.entity.Operacion;

import java.math.BigDecimal;

/** Un paso ya ejecutado por Robi: qué valores usó y qué obtuvo. */
public record PasoEjecutado(int orden, Operacion operacion, String operandoA, BigDecimal valorA,
                            String operandoB, BigDecimal valorB, BigDecimal resultado) {
}
