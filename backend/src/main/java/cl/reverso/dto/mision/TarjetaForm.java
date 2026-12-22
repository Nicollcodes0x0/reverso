package cl.reverso.dto.mision;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Tarjeta de un desafío de secuencia. Las tarjetas que no son distractores se
 * guardan en el orden en que el docente las envía: ese es el orden válido.
 */
public record TarjetaForm(@NotBlank @Size(min = 2, max = 120) String texto, boolean distractor) {
}
