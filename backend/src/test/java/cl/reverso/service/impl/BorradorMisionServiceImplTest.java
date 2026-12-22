package cl.reverso.service.impl;

import cl.reverso.dto.ia.BorradorMisionDto;
import cl.reverso.dto.ia.BorradorMisionRequest;
import cl.reverso.entity.Asignatura;
import cl.reverso.entity.TipoCalculo;
import cl.reverso.entity.TipoEnsenanza;
import cl.reverso.exception.IANoDisponibleException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.AsignaturaRepository;
import cl.reverso.service.CuotaIAService;
import cl.reverso.service.ia.ProveedorIA;
import cl.reverso.service.ia.SelectorIA;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorradorMisionServiceImplTest {

    @Mock AsignaturaRepository asignaturas;
    @Mock Asignatura asignatura;
    @Mock SelectorIA selector;
    @Mock CuotaIAService cuota;
    @Mock ProveedorIA proveedor;
    private BorradorMisionServiceImpl servicio;

    private static final BorradorMisionRequest CALCULO =
            new BorradorMisionRequest("ofertas en la feria", 1L, TipoEnsenanza.CALCULO, TipoCalculo.DESCUENTO);
    private static final BorradorMisionRequest SECUENCIA =
            new BorradorMisionRequest("calentamiento", 1L, TipoEnsenanza.SECUENCIA, null);

    @BeforeEach
    void preparar() {
        servicio = new BorradorMisionServiceImpl(asignaturas, selector, cuota, new ObjectMapper());
        lenient().when(asignaturas.findById(1L)).thenReturn(Optional.of(asignatura));
    }

    private void laIAResponde(String texto) {
        when(selector.responder(any(), any())).thenReturn(new SelectorIA.Respuesta(texto, proveedor));
    }

    @Test
    void losNumerosLosPoneElServidorYNoLaIA() {
        laIAResponde("""
                ```json
                {"titulo":"Feria","objetivo":"Calcular","contexto":"Robi va a la feria",
                 "objetos":["una mochila","un polerón","unas zapatillas"]}
                ```""");
        BorradorMisionDto b = servicio.proponer(CALCULO);
        assertThat(b.desafios()).hasSize(3).allSatisfy(d -> {
            assertThat(d.precio()).isPositive();
            assertThat(d.porcentaje().intValue()).isBetween(1, 99);
            assertThat(d.enunciado()).contains(d.porcentaje() + " %");
        });
        assertThat(b.desafios().stream().map(d -> d.precio()).distinct()).hasSize(3);
        assertThat(b.patrones()).isNotEmpty();
    }

    @Test
    void armaLasTarjetasConSuDistractor() {
        String caso = "{\"enunciado\":\"¿Cómo caliento?\",\"pasos\":[\"Trotar\",\"Rotar\",\"Estirar\"],\"distractor\":\"Dormir\"}";
        laIAResponde("{\"titulo\":\"t\",\"objetivo\":\"o\",\"contexto\":\"c\",\"casos\":[" + caso + "," + caso + "," + caso + "]}");
        BorradorMisionDto b = servicio.proponer(SECUENCIA);
        assertThat(b.desafios()).hasSize(3);
        assertThat(b.desafios().get(0).tarjetas()).hasSize(4);
        assertThat(b.desafios().get(0).tarjetas().get(3).distractor()).isTrue();
    }

    @Test
    void unBorradorIncompletoDevuelveLaConsulta() {
        laIAResponde("Lo siento, no puedo.");
        assertThatThrownBy(() -> servicio.proponer(SECUENCIA)).isInstanceOf(IANoDisponibleException.class);
        verify(cuota).devolver();
    }

    @Test
    void elCalculoExigeElegirDescuentoOAumento() {
        assertThatThrownBy(() -> servicio.proponer(new BorradorMisionRequest("tema", 1L, TipoEnsenanza.CALCULO, null)))
                .isInstanceOf(ReglaNegocioException.class);
        verifyNoInteractions(cuota, selector);
    }
}
