package cl.reverso.dto.ia;

import cl.reverso.validation.SinDatosPersonales;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MensajeTutorRequest(@NotBlank @Size(min = 2, max = 400) @SinDatosPersonales String mensaje) {
}
