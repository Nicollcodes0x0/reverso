package cl.reverso.dto.ensenanza;

import cl.reverso.entity.Operacion;
import cl.reverso.validation.OperandoValido;
import jakarta.validation.constraints.NotNull;

/** Un paso que el estudiante le enseña a Robi. */
public record PasoForm(@NotNull Operacion operacion, @OperandoValido String operandoA, @OperandoValido String operandoB) {
}
