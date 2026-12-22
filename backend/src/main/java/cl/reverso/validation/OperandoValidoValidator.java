package cl.reverso.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/** Implementación de {@link OperandoValido}. */
public class OperandoValidoValidator implements ConstraintValidator<OperandoValido, String> {

    public static final Pattern FORMATO =
            Pattern.compile("^(precio|porcentaje|paso:[1-9]\\d?|\\d{1,9}(\\.\\d{1,2})?)$");

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext contexto) {
        return valor != null && FORMATO.matcher(valor.trim()).matches();
    }
}
