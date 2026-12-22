package cl.reverso.service.motor;

import cl.reverso.dto.ensenanza.PasoForm;
import cl.reverso.entity.Operacion;
import cl.reverso.exception.ReglaNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EjecutorProcedimientoServiceImplTest {

    private final EjecutorProcedimientoService ejecutor = new EjecutorProcedimientoServiceImpl();

    private static final List<PasoForm> DESCUENTO_CORRECTO = List.of(
            new PasoForm(Operacion.MULTIPLICAR, "precio", "porcentaje"),
            new PasoForm(Operacion.DIVIDIR, "paso:1", "100"),
            new PasoForm(Operacion.RESTAR, "precio", "paso:2"));

    @Test
    void ejecutaElEjemploDeLaMochila() {
        ResultadoEjecucion r = ejecutor.ejecutar(DESCUENTO_CORRECTO, new BigDecimal("20000"), new BigDecimal("20"));

        assertThat(r.tieneError()).isFalse();
        assertThat(r.resultado()).isEqualByComparingTo("16000");
        assertThat(r.pasos()).extracting(PasoEjecutado::resultado)
                .usingElementComparator(BigDecimal::compareTo)
                .containsExactly(new BigDecimal("400000"), new BigDecimal("4000"), new BigDecimal("16000"));
    }

    @Test
    void redondeaElResultadoFinalAPesosConHalfUp() {
        // 999 con 15 % de descuento = 849,15 → 849
        ResultadoEjecucion r = ejecutor.ejecutar(DESCUENTO_CORRECTO, new BigDecimal("999"), new BigDecimal("15"));
        assertThat(r.resultado()).isEqualByComparingTo("849");
        // 1001 con 50 % = 500,5 → 501
        r = ejecutor.ejecutar(DESCUENTO_CORRECTO, new BigDecimal("1001"), new BigDecimal("50"));
        assertThat(r.resultado()).isEqualByComparingTo("501");
    }

    @Test
    void informaLaDivisionPorCeroSinLanzarExcepcion() {
        ResultadoEjecucion r = ejecutor.ejecutar(
                List.of(new PasoForm(Operacion.DIVIDIR, "precio", "0")), BigDecimal.TEN, BigDecimal.ONE);

        assertThat(r.tieneError()).isTrue();
        assertThat(r.resultado()).isNull();
        assertThat(r.error()).contains("dividir por cero");
    }

    @Test
    void sumaYUsaConstantesConDecimales() {
        ResultadoEjecucion r = ejecutor.ejecutar(List.of(
                new PasoForm(Operacion.MULTIPLICAR, "precio", "1.19"),
                new PasoForm(Operacion.SUMAR, "paso:1", "0")), new BigDecimal("10000"), BigDecimal.ONE);
        assertThat(r.resultado()).isEqualByComparingTo("11900");
    }

    @Test
    void rechazaReferenciasAPasosQueNoHanOcurrido() {
        assertThatThrownBy(() -> ejecutor.validarEstructura(List.of(
                new PasoForm(Operacion.SUMAR, "precio", "1"),
                new PasoForm(Operacion.SUMAR, "precio", "paso:2"))))
                .isInstanceOf(ReglaNegocioException.class)
                .extracting("campo").isEqualTo("pasos[1].operandoB");
    }

    @Test
    void aceptaReferenciasValidas() {
        ejecutor.validarEstructura(DESCUENTO_CORRECTO);
    }
}
