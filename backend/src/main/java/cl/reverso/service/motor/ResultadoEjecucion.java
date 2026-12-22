package cl.reverso.service.motor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resultado de ejecutar un procedimiento sobre un caso.
 *
 * @param pasos     traza de los pasos que alcanzaron a ejecutarse
 * @param resultado resultado final redondeado a pesos, o {@code null} si hubo un error
 * @param error     explicación del error para el estudiante (por ejemplo, división por cero)
 */
public record ResultadoEjecucion(List<PasoEjecutado> pasos, BigDecimal resultado, String error) {

    public boolean tieneError() {
        return error != null;
    }
}
