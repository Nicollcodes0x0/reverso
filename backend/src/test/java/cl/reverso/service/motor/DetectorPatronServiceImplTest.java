package cl.reverso.service.motor;

import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoPatron;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class DetectorPatronServiceImplTest {

    private final DetectorPatronService detector = new DetectorPatronServiceImpl();
    private final Set<TipoPatron> todos = EnumSet.allOf(TipoPatron.class);
    private static final BigDecimal PRECIO = new BigDecimal("20000");
    private static final BigDecimal VEINTE = new BigDecimal("20");

    @ParameterizedTest(name = "{0} con descuento → {1}")
    @CsvSource({
            "19980, PORCENTAJE_COMO_PESOS",
            "4000, SOLO_CALCULA_EL_PORCENTAJE",
            "24000, OPERACION_INVERTIDA",
            "-380000, OLVIDA_DIVIDIR_POR_CIEN"
    })
    void reconoceCadaPatronEnUnDescuento(String obtenido, TipoPatron esperado) {
        assertThat(detector.detectar(new BigDecimal(obtenido), TipoCalculo.DESCUENTO, PRECIO, VEINTE, todos))
                .contains(esperado);
    }

    @Test
    void reconocePorcentajeComoPesosEnUnAumento() {
        assertThat(detector.detectar(new BigDecimal("20020"), TipoCalculo.AUMENTO, PRECIO, VEINTE, todos))
                .contains(TipoPatron.PORCENTAJE_COMO_PESOS);
    }

    @Test
    void noDetectaNadaSiElResultadoEsCorrecto() {
        assertThat(detector.detectar(new BigDecimal("16000"), TipoCalculo.DESCUENTO, PRECIO, VEINTE, todos)).isEmpty();
    }

    @Test
    void soloConsideraLosPatronesActivosDeLaMision() {
        assertThat(detector.detectar(new BigDecimal("19980"), TipoCalculo.DESCUENTO, PRECIO, VEINTE,
                EnumSet.of(TipoPatron.OPERACION_INVERTIDA))).isEmpty();
    }

    @Test
    void noDetectaNadaSiNoHayResultado() {
        assertThat(detector.detectar(null, TipoCalculo.DESCUENTO, PRECIO, VEINTE, todos)).isEmpty();
    }
}
