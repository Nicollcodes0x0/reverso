package cl.reverso.service.motor;

import cl.reverso.dto.ensenanza.ProbarRequest;
import cl.reverso.entity.*;
import cl.reverso.exception.ReglaNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Robi siguiendo secuencias: orden correcto, pasos invertidos, omitidos, distractores y desorden. */
class EjecutorSecuenciaTest {

    private final EjecutorSecuencia ejecutor = new EjecutorSecuencia();
    private Mision mision;
    private Desafio prueba;

    @BeforeEach
    void preparar() {
        // Prueba: tarjetas 11, 12, 13, 14 en ese orden y 15 como distractor.
        mision = new Mision(null, null);
        mision.actualizarDatos("Calentamiento", "Ordenar un calentamiento", "EF07 OA 05", "Robi va a correr",
                null, TipoEnsenanza.SECUENCIA, null, null);
        prueba = desafio(TipoDesafio.PRUEBA, 2, 10, 4, 1);
        mision.reemplazarDesafios(List.of(desafio(TipoDesafio.INICIAL, 1, 0, 3, 1), prueba,
                desafio(TipoDesafio.TRANSFERENCIA, 3, 20, 3, 1)));
        mision.sincronizarPatrones(Map.of(TipoPatron.INVIERTE_ORDEN, "¿Cuál va primero?",
                TipoPatron.OMITE_PASO, "¿Qué falta?", TipoPatron.USA_DISTRACTOR, "¿Cuál sobra?"));
    }

    private static Desafio desafio(TipoDesafio tipo, int orden, long base, int validas, int distractores) {
        List<TarjetaPaso> tarjetas = new ArrayList<>();
        for (int i = 0; i < validas + distractores; i++) {
            TarjetaPaso t = new TarjetaPaso("Paso " + (base + i + 1), i < validas ? i + 1 : null, validas + distractores - i);
            ReflectionTestUtils.setField(t, "id", base + i + 1);
            tarjetas.add(t);
        }
        return new Desafio(tipo, orden, "Caso " + orden, tarjetas);
    }

    private PruebaRobi probar(Long... ids) {
        return ejecutor.probar(mision, ProbarRequest.conTarjetas(List.of(ids), null));
    }

    @Test
    void conElOrdenCorrectoRobiAprende() {
        PruebaRobi r = probar(11L, 12L, 13L, 14L);
        assertThat(r.correcta()).isTrue();
        assertThat(r.patron()).isNull();
        assertThat(r.pasos()).extracting(Paso::getTarjetaId).containsExactly(11L, 12L, 13L, 14L);
        assertThat(r.casos().get(0).tarjetas()).allMatch(t -> t.estado().equals("CORRECTO"));
    }

    @Test
    void dosPasosSeguidosInvertidos() {
        PruebaRobi r = probar(11L, 13L, 12L, 14L);
        assertThat(r.correcta()).isFalse();
        assertThat(r.patron()).isEqualTo(TipoPatron.INVIERTE_ORDEN);
        assertThat(r.pasoConError()).isEqualTo(2);
        assertThat(r.mensajeRobi()).contains("paso 2");
    }

    @Test
    void unPasoOmitido() {
        PruebaRobi r = probar(11L, 12L, 14L);
        assertThat(r.patron()).isEqualTo(TipoPatron.OMITE_PASO);
        assertThat(r.casos().get(0).tarjetas()).anyMatch(t -> t.estado().equals("FALTA") && t.tarjetaId() == 13L);
    }

    @Test
    void elDistractorTienePrioridad() {
        PruebaRobi r = probar(11L, 15L, 12L, 13L);
        assertThat(r.patron()).isEqualTo(TipoPatron.USA_DISTRACTOR);
        assertThat(r.casos().get(0).tarjetas().get(1).estado()).isEqualTo("DISTRACTOR");
    }

    @Test
    void unDesordenGeneralNoActivadoNoTienePatron() {
        // ORDEN_INCORRECTO no está activo en esta misión: no hay patrón (el servicio usa la pregunta genérica).
        PruebaRobi r = probar(14L, 13L, 12L, 11L);
        assertThat(r.correcta()).isFalse();
        assertThat(r.patron()).isNull();
        assertThat(r.pasoConError()).isEqualTo(1);
    }

    @Test
    void rechazaTarjetasAjenasRepetidasOVacias() {
        assertThatThrownBy(() -> probar(11L, 99L)).isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("no pertenece");
        assertThatThrownBy(() -> probar(11L, 11L)).hasMessageContaining("dos veces");
        assertThatThrownBy(() -> ejecutor.probar(mision, ProbarRequest.conTarjetas(List.of(), null)))
                .hasMessageContaining("al menos una tarjeta");
    }

    @Test
    void corrigeElCasoInicialPorOrden() {
        Desafio inicial = mision.getDesafios().get(0);
        assertThat(ejecutor.corregir(inicial, null, List.of(1L, 2L, 3L))).isTrue();
        assertThat(ejecutor.corregir(inicial, null, List.of(2L, 1L, 3L))).isFalse();
    }
}
