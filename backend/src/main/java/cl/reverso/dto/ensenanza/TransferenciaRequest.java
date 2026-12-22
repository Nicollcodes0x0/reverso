package cl.reverso.dto.ensenanza;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/** Caso final sin Robi: un número (cálculo) o un orden de tarjetas (secuencia), más la reflexión. */
public record TransferenciaRequest(@PositiveOrZero @Digits(integer = 12, fraction = 2) BigDecimal respuesta,
                                   @Size(max = 12) List<Long> orden,
                                   @NotBlank @Size(min = 20, max = 800) String reflexion) {

    public TransferenciaRequest(BigDecimal respuesta, String reflexion) {
        this(respuesta, null, reflexion);
    }
}
