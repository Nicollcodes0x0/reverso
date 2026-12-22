package cl.reverso.dto.mision;

import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoEnsenanza;
import cl.reverso.validation.CodigoOA;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Datos que envía el docente para crear o editar una misión.
 * Bean Validation revisa formato y obligatoriedad; las reglas que cruzan
 * datos (duplicados, cantidad de desafíos, coherencia del porcentaje)
 * viven en MisionService.
 */
public record MisionForm(
        @NotBlank @Size(min = 4, max = 80) String titulo,
        @NotBlank @Size(min = 10, max = 200) String objetivo,
        @NotBlank @CodigoOA String codigoOA,
        @NotBlank @Size(min = 20, max = 600) String contexto,
        @NotNull Long asignaturaId,
        @NotNull TipoEnsenanza tipoEnsenanza,
        /** Obligatorio solo en misiones de cálculo (lo revisa el servicio). */
        TipoCalculo tipoCalculo,
        @NotNull Long cursoId,
        @NotEmpty @Size(max = 5) List<@Valid DesafioForm> desafios,
        @Size(max = 4) List<@Valid PatronForm> patrones,
        @Size(max = 3) List<@Valid RecursoForm> recursos,
        /** Versión que el docente estaba editando (bloqueo optimista). Nula al crear. */
        Long version) {

    public List<PatronForm> patronesOVacio() {
        return patrones == null ? List.of() : patrones;
    }

    public List<RecursoForm> recursosOVacio() {
        return recursos == null ? List.of() : recursos;
    }
}
