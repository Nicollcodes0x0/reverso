package cl.reverso.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

/** Implementación de {@link SinDatosPersonales}. Un valor nulo lo deja a cargo de @NotBlank. */
public class SinDatosPersonalesValidator implements ConstraintValidator<SinDatosPersonales, String> {

    private static final Pattern CORREO = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.]{2,}");
    /** 12.345.678-9 o 12345678-K. */
    private static final Pattern RUT = Pattern.compile("\\b\\d{1,2}\\.?\\d{3}\\.?\\d{3}\\s?-\\s?[\\dkK]\\b");
    /** Celular chileno: +56 9 1234 5678 o 9 1234 5678. */
    private static final Pattern TELEFONO = Pattern.compile("(?<!\\d)(\\+?56\\s?)?9[\\s-]?\\d{4}[\\s-]?\\d{4}(?!\\d)");

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext contexto) {
        return valor == null || !(CORREO.matcher(valor).find() || RUT.matcher(valor).find()
                || TELEFONO.matcher(valor).find());
    }
}
