package cl.reverso.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Valida que el texto tenga el formato de un objetivo de aprendizaje del
 * Currículum Nacional, por ejemplo «MA07 OA 04» (asignatura y nivel, «OA» y número).
 */
@Documented
@Constraint(validatedBy = CodigoOAValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface CodigoOA {
    String message() default "{validacion.codigoOA}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
