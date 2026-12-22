package cl.reverso.dto.estudiante;

import cl.reverso.entity.Companero;
import cl.reverso.entity.Tratamiento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** E29: el estudiante elige a Robi o Rubí, le pone nombre (opcional) y dice cómo le hablamos. */
public record CompaneroForm(
        @NotNull(message = "Elige a Robi o a Rubí.") Companero companero,
        @Size(max = 20, message = "El nombre puede tener hasta 20 caracteres.")
        @Pattern(regexp = "^$|^[\\p{L}][\\p{L} ]{1,19}$", message = "Usa solo letras (mínimo 2).") String nombre,
        @NotNull(message = "Elige cómo le hablamos.") Tratamiento tratamiento) {
}
