package cl.reverso.dto.apunte;

import cl.reverso.entity.TipoApunte;
import cl.reverso.validation.SinDatosPersonales;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos de un apunte del cuaderno. */
public record ApunteForm(@NotBlank @Size(min = 3, max = 80) @SinDatosPersonales String titulo,
                         @NotBlank @Size(min = 5, max = 2000) @SinDatosPersonales String contenido,
                         @NotNull TipoApunte tipo,
                         @NotNull Long asignaturaId,
                         /** Versión que se estaba editando (bloqueo optimista). Nula al crear. */
                         Long version) {
}
