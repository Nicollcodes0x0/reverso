package cl.reverso.dto.mision;

import cl.reverso.entity.TipoPatron;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PatronForm(@NotNull TipoPatron tipo, @NotBlank @Size(min = 10, max = 250) String preguntaGuia) {
}
