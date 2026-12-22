package cl.reverso.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/** Implementación de {@link CodigoOA}. Un valor nulo lo deja a cargo de @NotBlank. */
public class CodigoOAValidator implements ConstraintValidator<CodigoOA, String> {

    private static final Pattern FORMATO = Pattern.compile("^[A-Z]{2,3}\\d{2} OA \\d{1,2}$");

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext contexto) {
        return valor == null || valor.isBlank() || FORMATO.matcher(valor.trim().toUpperCase()).matches();
    }
}
