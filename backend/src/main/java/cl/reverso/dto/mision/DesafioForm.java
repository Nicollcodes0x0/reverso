package cl.reverso.dto.mision;

import cl.reverso.entity.TipoDesafio;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

/**
 * Un caso de la misión. En cálculo se usan precio y porcentaje; en secuencia, las tarjetas.
 * Qué campos son obligatorios según el tipo de enseñanza lo revisa MisionService.
 */
public record DesafioForm(
        @NotNull TipoDesafio tipo,
        @NotBlank @Size(min = 10, max = 300) String enunciado,
        @DecimalMin(value = "1", message = "{validacion.precio}")
        @Digits(integer = 10, fraction = 2) BigDecimal precio,
        @DecimalMin(value = "0.01", message = "{validacion.porcentaje.min}")
        @DecimalMax(value = "1000", message = "{validacion.porcentaje.max}")
        @Digits(integer = 4, fraction = 2) BigDecimal porcentaje,
        @Size(max = 11) List<@Valid TarjetaForm> tarjetas) {

    /** Atajo para casos de cálculo. */
    public DesafioForm(TipoDesafio tipo, String enunciado, BigDecimal precio, BigDecimal porcentaje) {
        this(tipo, enunciado, precio, porcentaje, null);
    }

    public List<TarjetaForm> tarjetasOVacio() {
        return tarjetas == null ? List.of() : tarjetas;
    }
}
