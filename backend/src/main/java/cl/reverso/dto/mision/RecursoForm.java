package cl.reverso.dto.mision;

import cl.reverso.entity.TipoRecurso;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RecursoForm(@NotBlank @Size(max = 80) String titulo,
                          @NotNull TipoRecurso tipo,
                          @NotBlank @Size(max = 1000) String contenido) {
}
