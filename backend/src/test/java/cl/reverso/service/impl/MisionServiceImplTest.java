package cl.reverso.service.impl;

import cl.reverso.dto.mision.DesafioForm;
import cl.reverso.dto.mision.MisionDetalleDto;
import cl.reverso.dto.mision.MisionForm;
import cl.reverso.entity.*;
import cl.reverso.exception.AccesoDenegadoException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.*;
import cl.reverso.security.UsuarioActual;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MisionServiceImplTest {

    @Mock MisionRepository misiones;
    @Mock AsignaturaRepository asignaturas;
    @Mock CursoRepository cursos;
    @Mock DocenteRepository docentes;
    @Mock EnsenanzaRepository ensenanzas;
    @Mock VersionEnsenanzaRepository versiones;
    @Mock InscripcionRepository inscripciones;
    @Mock cl.reverso.service.HistorialService historial;
    @Mock UsuarioActual usuarioActual;
    @InjectMocks MisionServiceImpl servicio;

    private Docente docente;
    private Curso curso;

    @BeforeEach
    void preparar() {
        docente = Fixtures.docente(1L);
        curso = Fixtures.curso(10L, docente);
        lenient().when(usuarioActual.id()).thenReturn(1L);
        lenient().when(cursos.findByIdAndDocenteIdAndEliminadoFalse(10L, 1L)).thenReturn(Optional.of(curso));
        lenient().when(asignaturas.existsById(anyLong())).thenReturn(true);
        lenient().when(asignaturas.getReferenceById(anyLong()))
                .thenAnswer(inv -> Fixtures.asignatura(inv.getArgument(0), "MA"));
    }

    @Test
    void creaLaMisionEnBorradorYCalculaLaSolucion() {
        when(docentes.getReferenceById(1L)).thenReturn(docente);
        when(misiones.save(any(Mision.class))).thenAnswer(inv -> inv.getArgument(0));
        // Los casos llegan desordenados (transferencia primero): el servicio los ordena.
        List<DesafioForm> desordenados = new ArrayList<>(Fixtures.casos(18000, 20, 20000, 20, 45000, 25));
        Collections.reverse(desordenados);
        MisionForm form = Fixtures.form("Mochila", TipoCalculo.DESCUENTO, desordenados);

        MisionDetalleDto creada = servicio.crear(form);

        assertThat(creada.estado()).isEqualTo(EstadoMision.BORRADOR);
        assertThat(creada.desafios()).extracting(MisionDetalleDto.Desafio::tipo)
                .containsExactly(TipoDesafio.INICIAL, TipoDesafio.PRUEBA, TipoDesafio.TRANSFERENCIA);
        assertThat(creada.desafios().get(1).resultadoEsperado()).isEqualByComparingTo("16000");
    }

    @Test
    void rechazaTituloDuplicadoCon409() {
        when(misiones.existsByDocenteIdAndTituloIgnoreCaseAndEliminadaFalse(1L, "Mochila")).thenReturn(true);

        assertThatThrownBy(() -> servicio.crear(Fixtures.form("Mochila", TipoCalculo.DESCUENTO,
                Fixtures.casos(1000, 10, 2000, 10, 3000, 10))))
                .isInstanceOf(ReglaNegocioException.class)
                .satisfies(e -> {
                    ReglaNegocioException r = (ReglaNegocioException) e;
                    assertThat(r.getCampo()).isEqualTo("titulo");
                    assertThat(r.getEstado()).isEqualTo(HttpStatus.CONFLICT);
                });
        verify(misiones, never()).save(any());
    }

    @Test
    void rechazaDescuentoMayorACien() {
        assertThatThrownBy(() -> servicio.crear(Fixtures.form("Mochila", TipoCalculo.DESCUENTO,
                Fixtures.casos(1000, 10, 2000, 10, 3000, 150))))
                .isInstanceOf(ReglaNegocioException.class)
                .extracting("campo").isEqualTo("desafios[2].porcentaje");
    }

    @Test
    void permiteAumentoMayorACien() {
        when(docentes.getReferenceById(1L)).thenReturn(docente);
        when(misiones.save(any(Mision.class))).thenAnswer(inv -> inv.getArgument(0));
        assertThat(servicio.crear(Fixtures.form("Alza", TipoCalculo.AUMENTO,
                Fixtures.casos(1000, 10, 2000, 10, 3000, 150))).desafios()).hasSize(3);
    }

    @Test
    void exigeUnCasoDeCadaTipo() {
        MisionForm sinPrueba = Fixtures.form("Mochila", TipoCalculo.DESCUENTO, Fixtures.casos(1000, 10, 3000, 10));
        assertThatThrownBy(() -> servicio.crear(sinPrueba))
                .isInstanceOf(ReglaNegocioException.class).extracting("campo").isEqualTo("desafios");
    }

    @Test
    void rechazaCasosRepetidos() {
        assertThatThrownBy(() -> servicio.crear(Fixtures.form("Mochila", TipoCalculo.DESCUENTO,
                Fixtures.casos(1000, 10, 2000, 10, 2000, 10))))
                .isInstanceOf(ReglaNegocioException.class).extracting("campo").isEqualTo("desafios[2].precio");
    }

    @Test
    void rechazaCasosDondeElErrorDaLoMismoQueLaRespuesta() {
        // Con precio 100, el 10 % son $10: restar «10 pesos» da lo mismo que restar el 10 %.
        assertThatThrownBy(() -> servicio.crear(Fixtures.form("Mochila", TipoCalculo.DESCUENTO,
                Fixtures.casos(1000, 10, 100, 10, 3000, 10))))
                .isInstanceOf(ReglaNegocioException.class).extracting("campo").isEqualTo("desafios[1].precio");
    }

    @Test
    void rechazaCursoAjeno() {
        when(cursos.findByIdAndDocenteIdAndEliminadoFalse(10L, 1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> servicio.crear(Fixtures.form("Mochila", TipoCalculo.DESCUENTO,
                Fixtures.casos(1000, 10, 2000, 10, 3000, 10))))
                .isInstanceOf(ReglaNegocioException.class).extracting("campo").isEqualTo("cursoId");
    }

    @Test
    void noPermiteVerMisionesDeOtroDocente() {
        Mision ajena = Fixtures.misionPublicada(5L, Fixtures.docente(2L), curso);
        when(misiones.findWithDetalleByIdAndEliminadaFalse(5L)).thenReturn(Optional.of(ajena));

        assertThatThrownBy(() -> servicio.obtener(5L)).isInstanceOf(AccesoDenegadoException.class);
        assertThatThrownBy(() -> servicio.eliminar(5L)).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void detectaEdicionesSimultaneas() {
        Mision mision = Fixtures.misionPublicada(5L, docente, curso);
        when(misiones.findWithDetalleByIdAndEliminadaFalse(5L)).thenReturn(Optional.of(mision));
        MisionForm base = Fixtures.form("Otro título", TipoCalculo.DESCUENTO, Fixtures.casos(1000, 10, 2000, 10, 3000, 10));
        MisionForm conVersionVieja = new MisionForm(base.titulo(), base.objetivo(), base.codigoOA(), base.contexto(),
                base.asignaturaId(), base.tipoEnsenanza(), base.tipoCalculo(), base.cursoId(), base.desafios(), base.patrones(), base.recursos(), 99L);

        assertThatThrownBy(() -> servicio.actualizar(5L, conVersionVieja))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void conEstudiantesTrabajandoNoSeCambianLosNumeros() {
        Mision mision = Fixtures.misionPublicada(5L, docente, curso);
        when(misiones.findWithDetalleByIdAndEliminadaFalse(5L)).thenReturn(Optional.of(mision));
        when(ensenanzas.existsByMisionId(5L)).thenReturn(true);

        assertThatThrownBy(() -> servicio.actualizar(5L, Fixtures.form("Comprar con presupuesto",
                TipoCalculo.DESCUENTO, Fixtures.casos(1000, 10, 2000, 10, 3000, 10))))
                .isInstanceOf(ReglaNegocioException.class).extracting("campo").isEqualTo("desafios");

        // Cambiar solo los textos sí está permitido.
        MisionDetalleDto editada = servicio.actualizar(5L, Fixtures.form("Nuevo título",
                TipoCalculo.DESCUENTO, Fixtures.casos(18000, 20, 20000, 20, 45000, 25)));
        assertThat(editada.titulo()).isEqualTo("Nuevo título");
    }

    @Test
    void eliminarEsLogicoYRestaurarLaDevuelve() {
        Mision mision = Fixtures.misionPublicada(5L, docente, curso);
        when(misiones.findWithDetalleByIdAndEliminadaFalse(5L)).thenReturn(Optional.of(mision));

        servicio.eliminar(5L);
        assertThat(mision.isEliminada()).isTrue();
        assertThat(mision.getEliminadaEn()).isNotNull();

        when(misiones.findByIdAndEliminadaTrue(5L)).thenReturn(Optional.of(mision));
        servicio.restaurar(5L);
        assertThat(mision.isEliminada()).isFalse();
    }

    @Test
    void noRestauraSiHayOtraMisionConElMismoTitulo() {
        Mision mision = Fixtures.misionPublicada(5L, docente, curso);
        mision.eliminar();
        when(misiones.findByIdAndEliminadaTrue(5L)).thenReturn(Optional.of(mision));
        when(misiones.existsByDocenteIdAndTituloIgnoreCaseAndEliminadaFalse(eq(1L), anyString())).thenReturn(true);

        assertThatThrownBy(() -> servicio.restaurar(5L)).isInstanceOf(ReglaNegocioException.class);
        assertThat(mision.isEliminada()).isTrue();
    }

    @Test
    void transicionesDeEstadoCoherentes() {
        Mision mision = Fixtures.misionPublicada(5L, docente, curso);
        when(misiones.findWithDetalleByIdAndEliminadaFalse(5L)).thenReturn(Optional.of(mision));

        assertThatThrownBy(() -> servicio.publicar(5L)).hasMessageContaining("ya está publicada");
        assertThat(servicio.archivar(5L).estado()).isEqualTo(EstadoMision.ARCHIVADA);
        assertThatThrownBy(() -> servicio.archivar(5L)).isInstanceOf(ReglaNegocioException.class);
        assertThat(servicio.publicar(5L).estado()).isEqualTo(EstadoMision.PUBLICADA);

        when(ensenanzas.existsByMisionId(5L)).thenReturn(true);
        assertThatThrownBy(() -> servicio.volverABorrador(5L)).hasMessageContaining("ya empezaron");
    }

    @Test
    void noPublicaSinPatronesDeError() {
        Mision mision = Fixtures.misionPublicada(5L, docente, curso);
        mision.archivar();
        mision.sincronizarPatrones(Map.of());
        when(misiones.findWithDetalleByIdAndEliminadaFalse(5L)).thenReturn(Optional.of(mision));

        assertThatThrownBy(() -> servicio.publicar(5L)).hasMessageContaining("patrón de error");
    }

    @Test
    void resumenCalculaLaGananciaYLosPatrones() {
        Mision mision = Fixtures.misionPublicada(5L, docente, curso);
        when(misiones.findWithDetalleByIdAndEliminadaFalse(5L)).thenReturn(Optional.of(mision));
        Ensenanza a = new Ensenanza(Fixtures.estudiante(7L), mision, BigDecimal.ONE, "No sé", false);
        a.registrarVersion(false);
        a.registrarVersion(true);
        a.completar(new BigDecimal("33750"), true, "Aprendí que el porcentaje es una parte del precio");
        Ensenanza b = new Ensenanza(Fixtures.estudiante(8L), mision, new BigDecimal("14400"), "Bien", true);
        b.registrarVersion(true);
        b.completar(new BigDecimal("33750"), true, "Lo hice igual que antes y me resultó bien");
        when(ensenanzas.findByMisionConEstudiante(5L)).thenReturn(List.of(a, b));
        when(inscripciones.countByCursoId(10L)).thenReturn(4L);
        VersionEnsenanzaRepository.ConteoPatron conteo = mock(VersionEnsenanzaRepository.ConteoPatron.class);
        when(conteo.getPatron()).thenReturn(TipoPatron.PORCENTAJE_COMO_PESOS);
        when(conteo.getEstudiantes()).thenReturn(1L);
        when(versiones.contarPatronesPorMision(5L)).thenReturn(List.of(conteo));

        var resumen = servicio.resumen(5L);

        assertThat(resumen.aciertoInicial()).isEqualTo(50.0);
        assertThat(resumen.aciertoTransferencia()).isEqualTo(100.0);
        assertThat(resumen.ganancia()).isEqualTo(50.0);
        assertThat(resumen.tasaCompletitud()).isEqualTo(50.0);
        assertThat(resumen.promedioVersiones()).isEqualTo(1.5);
        assertThat(resumen.patrones()).singleElement().extracting("estudiantes").isEqualTo(1L);
    }

    // ---------------------------------------------------------------- misiones de secuencia

    private List<DesafioForm> casosSecuencia() {
        return List.of(Fixtures.casoSecuencia(TipoDesafio.INICIAL, "Ini"),
                Fixtures.casoSecuencia(TipoDesafio.PRUEBA, "Pru"),
                Fixtures.casoSecuencia(TipoDesafio.TRANSFERENCIA, "Tra"));
    }

    @Test
    void creaUnaMisionDeSecuenciaConElOrdenValidoYLasTarjetasBarajadas() {
        when(docentes.getReferenceById(1L)).thenReturn(docente);
        when(misiones.save(any(Mision.class))).thenAnswer(inv -> inv.getArgument(0));

        MisionDetalleDto creada = servicio.crear(Fixtures.formSecuencia("Mezclar colores", casosSecuencia()));

        assertThat(creada.tipoEnsenanza()).isEqualTo(TipoEnsenanza.SECUENCIA);
        assertThat(creada.tipoCalculo()).isNull();
        assertThat(creada.desafios().get(1).tarjetas()).extracting(MisionDetalleDto.Tarjeta::ordenCorrecto)
                .containsExactly(1, 2, 3, null);
    }

    @Test
    void unaSecuenciaNecesitaAlMenosTresPasosValidos() {
        List<DesafioForm> casos = new ArrayList<>(casosSecuencia());
        casos.set(1, new DesafioForm(TipoDesafio.PRUEBA, "Caso de prueba muy corto", null, null,
                List.of(new cl.reverso.dto.mision.TarjetaForm("Solo uno", false),
                        new cl.reverso.dto.mision.TarjetaForm("Solo dos", false))));
        assertThatThrownBy(() -> servicio.crear(Fixtures.formSecuencia("Corta", casos)))
                .isInstanceOf(ReglaNegocioException.class)
                .satisfies(e -> assertThat(((ReglaNegocioException) e).getCampo()).isEqualTo("desafios[1].tarjetas"));
    }

    @Test
    void unaSecuenciaNoAceptaPatronesDeCalculo() {
        MisionForm base = Fixtures.formSecuencia("Colores", casosSecuencia());
        MisionForm conPatronAjeno = new MisionForm(base.titulo(), base.objetivo(), base.codigoOA(), base.contexto(),
                base.asignaturaId(), base.tipoEnsenanza(), null, base.cursoId(), base.desafios(),
                List.of(new cl.reverso.dto.mision.PatronForm(TipoPatron.OLVIDA_DIVIDIR_POR_CIEN, "¿Dividiste por 100?")),
                List.of(), null);
        assertThatThrownBy(() -> servicio.crear(conPatronAjeno))
                .satisfies(e -> assertThat(((ReglaNegocioException) e).getCampo()).isEqualTo("patrones[0].tipo"));
    }

    @Test
    void unaMisionDeCalculoExigeElTipoDeCalculo() {
        assertThatThrownBy(() -> servicio.crear(Fixtures.form("Sin tipo", null, Fixtures.casos(1000, 10, 2000, 10, 3000, 10))))
                .satisfies(e -> assertThat(((ReglaNegocioException) e).getCampo()).isEqualTo("tipoCalculo"));
    }
}
