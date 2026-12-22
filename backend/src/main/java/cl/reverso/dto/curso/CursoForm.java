package cl.reverso.dto.curso;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos para crear o editar un curso. El código de inscripción lo genera el servidor. */
public record CursoForm(@NotBlank @Size(min = 2, max = 40) String nombre,
                        @NotNull @Min(2024) @Max(2100) Integer anio) {
}
