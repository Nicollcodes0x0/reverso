package cl.reverso.service.impl;

import cl.reverso.document.ConversacionTutor.Origen;
import cl.reverso.dto.ia.ConversacionDto;
import cl.reverso.entity.PlanIA;
import cl.reverso.exception.IANoDisponibleException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.mongo.ConversacionTutorRepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.CuotaIAService;
import cl.reverso.service.ia.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TutorServiceImplTest {

    @Mock ConversacionTutorRepository conversaciones;
    @Mock ContextoTutor contexto;
    @Mock SelectorIA selector;
    @Mock CuotaIAService cuota;
    @Mock UsuarioActual usuarioActual;
    @Mock ProveedorIA proveedor;
    private TutorServiceImpl servicio;

    @BeforeEach
    void preparar() {
        servicio = new TutorServiceImpl(conversaciones, contexto, new FiltroTutor(), selector, cuota, usuarioActual);
        lenient().when(contexto.leer(5L)).thenReturn(new ContextoTutor.Datos(5L, "Mochila", 1L, 7L, "Tomás",
                "Misión: Mochila", "¿El 20 son pesos?", new ContextoTutor.Soluciones(List.of("16000"), List.of())));
        lenient().when(conversaciones.findByEstudianteIdAndMisionId(7L, 5L)).thenReturn(Optional.empty());
        lenient().when(conversaciones.save(any())).thenAnswer(i -> i.getArgument(0));
        lenient().when(cuota.plan()).thenReturn(PlanIA.GRATIS);
        lenient().when(proveedor.origen()).thenReturn(Origen.IA_LOCAL);
    }

    private void laIAResponde(String texto) {
        when(selector.responder(any(), any())).thenReturn(new SelectorIA.Respuesta(texto, proveedor));
    }

    private static String ultima(ConversacionDto c) { return c.mensajes().get(c.mensajes().size() - 1).texto(); }

    @Test
    void entregaLaPreguntaDeLaIA() {
        laIAResponde("¿Qué parte del precio es el 20 %?");
        ConversacionDto c = servicio.enviar(5L, "no entiendo");
        assertThat(c.mensajes()).hasSize(2);
        assertThat(ultima(c)).isEqualTo("¿Qué parte del precio es el 20 %?");
        verify(cuota).consumir();
        verify(cuota, never()).devolver();
    }

    @Test
    void reemplazaUnaRespuestaQueRevelaElResultado() {
        laIAResponde("Es fácil: son $16.000.");
        ConversacionDto c = servicio.enviar(5L, "dame la respuesta");
        assertThat(ultima(c)).doesNotContain("16.000").contains("¿El 20 son pesos?");
        assertThat(c.mensajes().get(1).origen()).isEqualTo(Origen.GUIA);
    }

    @Test
    void sinIAEntregaLaPreguntaDelDocenteYDevuelveLaConsulta() {
        when(selector.responder(any(), any())).thenThrow(new IANoDisponibleException("x", null));
        assertThat(ultima(servicio.enviar(5L, "ayuda"))).isEqualTo("¿El 20 son pesos?");
        verify(cuota).devolver();
    }

    @Test
    void unMensajeDeRiesgoNoVaALaIAYQuedaMarcadoParaElDocente() {
        ConversacionDto c = servicio.enviar(5L, "me quiero morir");
        assertThat(ultima(c)).contains("*4141");
        verifyNoInteractions(selector, cuota);
        ArgumentCaptor<cl.reverso.document.ConversacionTutor> guardada =
                ArgumentCaptor.forClass(cl.reverso.document.ConversacionTutor.class);
        verify(conversaciones).save(guardada.capture());
        assertThat(guardada.getValue().isAlerta()).isTrue();
    }

    @Test
    void siMongoEstaCaidoNoGastaLaConsulta() {
        when(conversaciones.findByEstudianteIdAndMisionId(7L, 5L)).thenThrow(new DataAccessResourceFailureException("caído"));
        assertThatThrownBy(() -> servicio.enviar(5L, "hola")).isInstanceOf(DataAccessResourceFailureException.class);
        verifyNoInteractions(cuota, selector);
    }

    @Test
    void sinCuotaNoLlamaALaIA() {
        doThrow(new ReglaNegocioException(null, "Ya usaste tus consultas")).when(cuota).consumir();
        assertThatThrownBy(() -> servicio.enviar(5L, "hola")).isInstanceOf(ReglaNegocioException.class);
        verifyNoInteractions(selector);
    }
}
