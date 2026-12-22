package cl.reverso.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Impide escribir un RUT, un correo o un teléfono en un texto libre. Protege a estudiantes
 * menores de edad en su cuaderno y en el chat con el tutor.
 */
@Documented
@Constraint(validatedBy = SinDatosPersonalesValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface SinDatosPersonales {
    String message() default "{validacion.datosPersonales}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
