package cl.reverso.dto.ia;

import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoEnsenanza;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Lo que el docente le pide a la IA para armar un borrador de misión. */
public record BorradorMisionRequest(@NotBlank @Size(min = 5, max = 200) String tema,
                                    @NotNull Long asignaturaId,
                                    @NotNull TipoEnsenanza tipoEnsenanza,
                                    TipoCalculo tipoCalculo) {
}
