package cl.reverso.dto.apunte;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Apunte que un docente crea a nombre de un estudiante de su curso. */
public record ApunteDocenteForm(@NotNull Long estudianteId, @NotNull @Valid ApunteForm apunte) {
}
