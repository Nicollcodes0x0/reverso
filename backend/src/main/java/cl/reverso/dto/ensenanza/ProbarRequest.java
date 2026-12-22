package cl.reverso.dto.ensenanza;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Lo que el estudiante quiere que Robi pruebe.
 * En misiones de cálculo se envían {@code pasos} (operaciones); en misiones de secuencia,
 * {@code tarjetas}: los ids del banco en el orden enseñado. Que venga lo que corresponde
 * al tipo de misión lo revisa el ejecutor de ese tipo en el servicio.
 */
public record ProbarRequest(@Size(max = 10, message = "{validacion.pasos.max}") List<@Valid PasoForm> pasos,
                            @Size(max = 12, message = "{validacion.tarjetas.max}") List<Long> tarjetas,
                            @Size(max = 500) String justificacion) {

    /** Atajo para misiones de cálculo (pruebas y semilla). */
    public static ProbarRequest conPasos(List<PasoForm> pasos, String justificacion) {
        return new ProbarRequest(pasos, null, justificacion);
    }

    /** Atajo para misiones de secuencia. */
    public static ProbarRequest conTarjetas(List<Long> tarjetas, String justificacion) {
        return new ProbarRequest(null, tarjetas, justificacion);
    }
}
