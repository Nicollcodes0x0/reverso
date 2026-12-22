package cl.reverso.validation;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class SinDatosPersonalesValidatorTest {

    private final SinDatosPersonalesValidator validador = new SinDatosPersonalesValidator();

    @ParameterizedTest
    @ValueSource(strings = {"mi correo es ana.perez@colegio.cl", "soy 12.345.678-9", "rut 12345678-K",
            "llámame al +56 9 1234 5678", "912345678"})
    void rechazaDatosPersonales(String texto) {
        assertThat(validador.isValid(texto, null)).isFalse();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"El 25 % de $12.000 es $3.000", "Precio 18000 - 20 %", "¿Primero multiplico o divido?",
            "En 1810 fue la Primera Junta"})
    void aceptaTextoDeClase(String texto) {
        assertThat(validador.isValid(texto, null)).isTrue();
    }
}
