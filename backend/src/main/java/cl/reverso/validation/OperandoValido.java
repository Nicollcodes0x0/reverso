package cl.reverso.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Valida que un operando de un paso sea algo que Robi entiende:
 * «precio», «porcentaje», «paso:N» (resultado de un paso anterior)
 * o un número no negativo con hasta 2 decimales.
 */
@Documented
@Constraint(validatedBy = OperandoValidoValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface OperandoValido {
    String message() default "{validacion.operando}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
