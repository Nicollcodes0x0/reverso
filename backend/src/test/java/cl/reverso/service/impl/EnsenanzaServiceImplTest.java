package cl.reverso.service.impl;

import cl.reverso.dto.ensenanza.*;
import cl.reverso.entity.*;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.EnsenanzaRepository;
import cl.reverso.repository.EstudianteRepository;
import cl.reverso.repository.MisionRepository;
import cl.reverso.repository.VersionEnsenanzaRepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.motor.DetectorPatronServiceImpl;
import cl.reverso.service.motor.EjecutorCalculo;
import cl.reverso.service.motor.EjecutorProcedimientoServiceImpl;
import cl.reverso.service.motor.EjecutorSecuencia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnsenanzaServiceImplTest {

    @Mock MisionRepository misiones;
    @Mock EnsenanzaRepository ensenanzas;
    @Mock VersionEnsenanzaRepository versiones;
    @Mock EstudianteRepository estudiantes;
    @Mock org.springframework.context.ApplicationEventPublisher eventos;
    @Mock UsuarioActual usuarioActual;

    private EnsenanzaServiceImpl servicio;
    private Mision mision;
    private Estudiante estudiante;

    private static final List<PasoForm> CORRECTO = List.of(
            new PasoForm(Operacion.MULTIPLICAR, "precio", "porcentaje"),
            new PasoForm(Operacion.DIVIDIR, "paso:1", "100"),
            new PasoForm(Operacion.RESTAR, "precio", "paso:2"));
    private static final List<PasoForm> COMO_PESOS = List.of(new PasoForm(Operacion.RESTAR, "precio", "porcentaje"));

    @BeforeEach
    void preparar() {
        // Se usa el motor real: así la prueba verifica la regla de negocio completa.
        servicio = new EnsenanzaServiceImpl(misiones, ensenanzas, versiones, estudiantes,
                List.of(new EjecutorCalculo(new EjecutorProcedimientoServiceImpl(), new DetectorPatronServiceImpl()),
                        new EjecutorSecuencia()), eventos, usuarioActual);
        Docente docente = Fixtures.docente(1L);
        mision = Fixtures.misionPublicada(5L, docente, Fixtures.curso(10L, docente));
        estudiante = Fixtures.estudiante(7L);
        lenient().when(usuarioActual.id()).thenReturn(7L);
        lenient().when(misiones.esVisibleParaEstudiante(5L, 7L)).thenReturn(true);
        lenient().when(misiones.findWithDetalleByIdAndEliminadaFalse(5L)).thenReturn(Optional.of(mision));
    }

    @Test
    void unaMisionNoVisibleNoExisteParaElEstudiante() {
        when(misiones.esVisibleParaEstudiante(5L, 7L)).thenReturn(false);
        assertThatThrownBy(() -> servicio.detalle(5L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void elDetalleNoRevelaLasSoluciones() {
        MisionEstudianteDto dto = servicio.detalle(5L);
        assertThat(dto.casosPrueba()).hasSize(1);
        assertThat(dto.ensenanza()).isNull();
        // El DTO del estudiante no tiene ningún campo de resultado esperado.
        assertThat(MisionEstudianteDto.Caso.class.getRecordComponents())
                .extracting(c -> c.getName()).doesNotContain("resultadoEsperado");
    }

    @Test
    void registraLaRespuestaInicialYEvaluaSiEraCorrecta() {
        when(estudiantes.getReferenceById(7L)).thenReturn(estudiante);
        when(ensenanzas.save(any(Ensenanza.class))).thenAnswer(inv -> inv.getArgument(0));

        servicio.registrarInicial(5L, new RespuestaInicialRequest(new BigDecimal("14400"), "saqué el 20 %"));

        ArgumentCaptor<Ensenanza> captor = ArgumentCaptor.forClass(Ensenanza.class);
        verify(ensenanzas).save(captor.capture());
        assertThat(captor.getValue().isInicialCorrecta()).isTrue();
    }

    @Test
    void noPermiteResponderDosVecesElCasoInicial() {
        when(ensenanzas.findByEstudianteIdAndMisionId(7L, 5L))
                .thenReturn(Optional.of(new Ensenanza(estudiante, mision, BigDecimal.ONE, "x", false)));
        assertThatThrownBy(() -> servicio.registrarInicial(5L, new RespuestaInicialRequest(BigDecimal.TEN, "otra vez")))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void probarConUnErrorTipicoDevuelveLaPreguntaGuiaYNoLaSolucion() {
        Ensenanza ensenanza = new Ensenanza(estudiante, mision, BigDecimal.ONE, "x", false);
        when(ensenanzas.findByEstudianteIdAndMisionId(7L, 5L)).thenReturn(Optional.of(ensenanza));

        ResultadoPruebaDto r = servicio.probar(5L, ProbarRequest.conPasos(COMO_PESOS, null));

        assertThat(r.correcta()).isFalse();
        assertThat(r.patronDetectado()).isEqualTo(TipoPatron.PORCENTAJE_COMO_PESOS);
        assertThat(r.preguntaGuia()).isEqualTo("¿Son pesos o una parte?");
        assertThat(r.casos().get(0).resultado()).isEqualByComparingTo("19980");
        assertThat(r.estado()).isEqualTo(EstadoEnsenanza.EN_PROGRESO);
        verify(versiones).save(any(VersionEnsenanza.class));
    }

    @Test
    void probarCorrectamenteDejaLaEnsenanzaCorrectaYGuardaLosPasos() {
        Ensenanza ensenanza = new Ensenanza(estudiante, mision, BigDecimal.ONE, "x", false);
        when(ensenanzas.findByEstudianteIdAndMisionId(7L, 5L)).thenReturn(Optional.of(ensenanza));

        ResultadoPruebaDto r = servicio.probar(5L, ProbarRequest.conPasos(CORRECTO, "primero calculo el 20 %"));

        assertThat(r.correcta()).isTrue();
        assertThat(r.preguntaGuia()).isNull();
        assertThat(ensenanza.getEstado()).isEqualTo(EstadoEnsenanza.CORRECTA);
        ArgumentCaptor<VersionEnsenanza> captor = ArgumentCaptor.forClass(VersionEnsenanza.class);
        verify(versiones).save(captor.capture());
        assertThat(captor.getValue().getPasos()).hasSize(3);
        assertThat(captor.getValue().getNumero()).isEqualTo(1);
    }

    @Test
    void sinPatronReconocidoDaUnaPreguntaGenerica() {
        Ensenanza ensenanza = new Ensenanza(estudiante, mision, BigDecimal.ONE, "x", false);
        when(ensenanzas.findByEstudianteIdAndMisionId(7L, 5L)).thenReturn(Optional.of(ensenanza));

        ResultadoPruebaDto r = servicio.probar(5L, ProbarRequest.conPasos(
                List.of(new PasoForm(Operacion.SUMAR, "precio", "1")), null));

        assertThat(r.patronDetectado()).isNull();
        assertThat(r.preguntaGuia()).contains("Revisa tus pasos");
    }

    @Test
    void laTransferenciaExigeUnaEnsenanzaCorrecta() {
        Ensenanza ensenanza = new Ensenanza(estudiante, mision, BigDecimal.ONE, "x", false);
        when(ensenanzas.findByEstudianteIdAndMisionId(7L, 5L)).thenReturn(Optional.of(ensenanza));

        assertThatThrownBy(() -> servicio.entregarTransferencia(5L,
                new TransferenciaRequest(new BigDecimal("33750"), "Reflexión suficientemente larga")))
                .hasMessageContaining("Primero logra");
    }

    @Test
    void laTransferenciaCompletaLaMisionYLuegoNoSeEdita() {
        Ensenanza ensenanza = new Ensenanza(estudiante, mision, BigDecimal.ONE, "x", false);
        ensenanza.registrarVersion(true);
        when(ensenanzas.findByEstudianteIdAndMisionId(7L, 5L)).thenReturn(Optional.of(ensenanza));

        ResultadoFinalDto r = servicio.entregarTransferencia(5L,
                new TransferenciaRequest(new BigDecimal("33750"), "El porcentaje es una parte del precio"));

        assertThat(r.transferenciaCorrecta()).isTrue();
        assertThat(r.inicialCorrecta()).isFalse();
        assertThat(r.resultadoCorrecto()).isEqualByComparingTo("33750");
        assertThat(ensenanza.getEstado()).isEqualTo(EstadoEnsenanza.COMPLETADA);
        assertThatThrownBy(() -> servicio.probar(5L, ProbarRequest.conPasos(CORRECTO, null)))
                .hasMessageContaining("Ya completaste");
    }

    @Test
    void coincideCompararEnPesosEnteros() {
        assertThat(EjecutorCalculo.coincide(new BigDecimal("16000.4"), new BigDecimal("16000"))).isTrue();
        assertThat(EjecutorCalculo.coincide(new BigDecimal("16000.5"), new BigDecimal("16000"))).isFalse();
        assertThat(EjecutorCalculo.coincide(null, new BigDecimal("16000"))).isFalse();
    }

    @Test
    void enUnaSecuenciaElEstudianteNoVeElOrdenYElServicioCorrige() {
        Docente docente = Fixtures.docente(1L);
        Mision artes = Fixtures.misionSecuencia(6L, docente, Fixtures.curso(10L, docente));
        when(misiones.esVisibleParaEstudiante(6L, 7L)).thenReturn(true);
        when(misiones.findWithDetalleByIdAndEliminadaFalse(6L)).thenReturn(Optional.of(artes));
        when(estudiantes.getReferenceById(7L)).thenReturn(estudiante);
        when(ensenanzas.save(any(Ensenanza.class))).thenAnswer(inv -> inv.getArgument(0));

        MisionEstudianteDto dto = servicio.registrarInicial(6L,
                new RespuestaInicialRequest(null, List.of(102L, 101L, 103L), "Los ordené como me acordaba"));

        // Las tarjetas salen en su posición barajada, sin orden válido.
        assertThat(dto.casosPrueba().get(0).tarjetas()).extracting(MisionEstudianteDto.Tarjeta::id)
                .containsExactly(202L, 204L, 201L, 203L);
        assertThat(MisionEstudianteDto.Tarjeta.class.getRecordComponents())
                .extracting(c -> c.getName()).containsExactly("id", "texto");
        assertThat(dto.ensenanza().ordenInicial()).containsExactly(102L, 101L, 103L);

        Ensenanza ensenanza = Ensenanza.conOrden(estudiante, artes, List.of(102L, 101L, 103L), "x", false);
        when(ensenanzas.findByEstudianteIdAndMisionId(7L, 6L)).thenReturn(Optional.of(ensenanza));
        ResultadoPruebaDto r = servicio.probar(6L, ProbarRequest.conTarjetas(List.of(201L, 204L, 202L, 203L), null));
        assertThat(r.patronDetectado()).isEqualTo(TipoPatron.USA_DISTRACTOR);
        assertThat(r.preguntaGuia()).isEqualTo("¿Cuál sobra?");

        r = servicio.probar(6L, ProbarRequest.conTarjetas(List.of(201L, 202L, 203L), null));
        assertThat(r.correcta()).isTrue();
        assertThatThrownBy(() -> servicio.entregarTransferencia(6L,
                new TransferenciaRequest(new BigDecimal("1"), null, "Aprendí que el orden de los pasos importa")))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("al menos una tarjeta");
        ResultadoFinalDto fin = servicio.entregarTransferencia(6L,
                new TransferenciaRequest(null, List.of(301L, 302L, 303L), "Aprendí que el orden de los pasos importa"));
        assertThat(fin.transferenciaCorrecta()).isTrue();
        assertThat(ensenanza.getOrdenTransferencia()).containsExactly(301L, 302L, 303L);
    }
}
