package cl.reverso.dto.ensenanza;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * Respuesta al caso inicial, antes de enseñar: un número (cálculo) o un orden de tarjetas (secuencia).
 * El servicio exige el dato que corresponde al tipo de misión.
 */
public record RespuestaInicialRequest(@PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal respuesta,
                                      @Size(max = 12) List<Long> orden,
                                      @NotBlank @Size(min = 5, max = 500) String explicacion) {

    public RespuestaInicialRequest(BigDecimal respuesta, String explicacion) {
        this(respuesta, null, explicacion);
    }
}
