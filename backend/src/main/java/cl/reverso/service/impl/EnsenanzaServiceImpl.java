package cl.reverso.service.impl;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.ensenanza.*;
import cl.reverso.entity.*;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.EnsenanzaRepository;
import cl.reverso.repository.EstudianteRepository;
import cl.reverso.repository.MisionRepository;
import cl.reverso.repository.VersionEnsenanzaRepository;
import cl.reverso.security.UsuarioActual;
import cl.reverso.service.EnsenanzaService;
import cl.reverso.service.evento.PruebaRealizada;
import org.springframework.context.ApplicationEventPublisher;
import cl.reverso.dto.mision.AsignaturaDto;
import cl.reverso.service.motor.EjecutorEnsenanza;
import cl.reverso.service.motor.PruebaRobi;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Flujo del estudiante. La corrección siempre se calcula aquí: el navegador
 * nunca recibe el resultado esperado antes de completar la misión.
 */
@Service
@Transactional(readOnly = true)
public class EnsenanzaServiceImpl implements EnsenanzaService {

    static final String NO_INICIADA = "NO_INICIADA";
    private static final String PREGUNTA_GENERICA =
            "Revisa tus pasos uno por uno: ¿qué representa cada número que usaste?";
    private static final String PREGUNTA_GENERICA_SECUENCIA =
            "Revisa tus pasos uno por uno: ¿qué tiene que estar listo antes de cada uno?";

    private final MisionRepository misiones;
    private final EnsenanzaRepository ensenanzas;
    private final VersionEnsenanzaRepository versiones;
    private final EstudianteRepository estudiantes;
    /** Una estrategia por tipo de enseñanza (Spring inyecta todas las implementaciones). */
    private final Map<TipoEnsenanza, EjecutorEnsenanza> ejecutores;
    private final ApplicationEventPublisher eventos;
    private final UsuarioActual usuarioActual;

    public EnsenanzaServiceImpl(MisionRepository misiones, EnsenanzaRepository ensenanzas,
                                VersionEnsenanzaRepository versiones, EstudianteRepository estudiantes,
                                List<EjecutorEnsenanza> ejecutores, ApplicationEventPublisher eventos,
                                UsuarioActual usuarioActual) {
        this.misiones = misiones;
        this.ensenanzas = ensenanzas;
        this.versiones = versiones;
        this.estudiantes = estudiantes;
        this.ejecutores = new EnumMap<>(TipoEnsenanza.class);
        ejecutores.forEach(e -> this.ejecutores.put(e.tipo(), e));
        this.eventos = eventos;
        this.usuarioActual = usuarioActual;
    }

    @Override
    public PaginaDto<MisionDisponibleDto> misionesDisponibles(Pageable pageable) {
        Long estudianteId = usuarioActual.id();
        Page<Mision> pagina = misiones.publicadasParaEstudiante(estudianteId, pageable);
        List<Long> ids = pagina.getContent().stream().map(Mision::getId).toList();
        Map<Long, EstadoEnsenanza> estados = ids.isEmpty() ? Map.of()
                : ensenanzas.estadosDelEstudiante(estudianteId, ids).stream()
                .collect(Collectors.toMap(EnsenanzaRepository.EstadoPorMision::getMisionId,
                        EnsenanzaRepository.EstadoPorMision::getEstado));
        return PaginaDto.de(pagina, m -> new MisionDisponibleDto(m.getId(), m.getTitulo(), m.getObjetivo(),
                m.getCurso().getNombre(), AsignaturaDto.de(m.getAsignatura()), m.getTipoEnsenanza(), m.getTipoCalculo(),
                Optional.ofNullable(estados.get(m.getId())).map(Enum::name).orElse(NO_INICIADA)));
    }

    @Override
    public MisionEstudianteDto detalle(Long misionId) {
        Mision mision = buscarVisible(misionId);
        Optional<Ensenanza> ensenanza = ensenanzas.findByEstudianteIdAndMisionId(usuarioActual.id(), misionId);
        return aDto(mision, ensenanza.orElse(null));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MisionEstudianteDto registrarInicial(Long misionId, RespuestaInicialRequest solicitud) {
        Mision mision = buscarVisible(misionId);
        Long estudianteId = usuarioActual.id();
        if (ensenanzas.findByEstudianteIdAndMisionId(estudianteId, misionId).isPresent()) {
            throw ReglaNegocioException.estadoInvalido("Ya registraste tu respuesta inicial en esta misión.");
        }
        Desafio inicial = casoDeTipo(mision, TipoDesafio.INICIAL);
        boolean correcta = ejecutor(mision).corregir(inicial, solicitud.respuesta(), solicitud.orden());
        Estudiante estudiante = estudiantes.getReferenceById(estudianteId);
        Ensenanza ensenanza = ensenanzas.save(mision.getTipoEnsenanza() == TipoEnsenanza.SECUENCIA
                ? Ensenanza.conOrden(estudiante, mision, solicitud.orden(), solicitud.explicacion(), correcta)
                : new Ensenanza(estudiante, mision, solicitud.respuesta(), solicitud.explicacion(), correcta));
        return aDto(mision, ensenanza);
    }

    /**
     * Robi ejecuta la enseñanza en todos los casos de prueba. Guardar la versión,
     * sus pasos y el nuevo estado ocurre en una sola transacción.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultadoPruebaDto probar(Long misionId, ProbarRequest solicitud) {
        Mision mision = buscarVisible(misionId);
        Ensenanza ensenanza = ensenanzaEditable(misionId);
        PruebaRobi prueba = ejecutor(mision).probar(mision, solicitud);

        int numero = ensenanza.registrarVersion(prueba.correcta());
        VersionEnsenanza version = new VersionEnsenanza(ensenanza, numero, solicitud.justificacion(),
                prueba.correcta(), prueba.primerResultado(), prueba.patron());
        prueba.pasos().forEach(version::agregarPaso);
        versiones.save(version);

        eventos.publishEvent(new PruebaRealizada(misionId, ensenanza.getEstudiante().getId(),
                ensenanza.getEstudiante().getNombre(), numero, prueba.correcta(),
                prueba.patron() == null ? null : prueba.patron().name(), prueba.casos()));

        String pregunta = prueba.correcta() ? null : preguntaPara(mision, prueba.patron());
        return new ResultadoPruebaDto(numero, prueba.correcta(), prueba.casos(), prueba.patron(), pregunta,
                prueba.mensajeRobi(), prueba.pasoConError(), ensenanza.getEstado());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultadoFinalDto entregarTransferencia(Long misionId, TransferenciaRequest solicitud) {
        Mision mision = buscarVisible(misionId);
        Ensenanza ensenanza = ensenanzaEditable(misionId);
        if (ensenanza.getEstado() != EstadoEnsenanza.CORRECTA) {
            throw ReglaNegocioException.estadoInvalido(
                    "Primero logra que Robi resuelva bien todos los casos de prueba.");
        }
        Desafio transferencia = casoDeTipo(mision, TipoDesafio.TRANSFERENCIA);
        boolean correcta = ejecutor(mision).corregir(transferencia, solicitud.respuesta(), solicitud.orden());
        if (mision.getTipoEnsenanza() == TipoEnsenanza.SECUENCIA) {
            ensenanza.completarConOrden(solicitud.orden(), correcta, solicitud.reflexion());
        } else {
            ensenanza.completar(solicitud.respuesta(), correcta, solicitud.reflexion());
        }
        String mensaje = correcta
                ? "¡Lo resolviste sin ayuda! Ahora sabes explicar cómo se hace."
                : "Esta vez no calzó, pero Robi aprendió gracias a ti. Compara tu respuesta con la correcta y revisa tus pasos.";
        return new ResultadoFinalDto(ensenanza.isInicialCorrecta(), correcta, transferencia.getResultadoEsperado(),
                ensenanza.getTotalVersiones(), mensaje);
    }

    // ---------------------------------------------------------------- apoyo

    private Mision buscarVisible(Long misionId) {
        // Una misión en borrador, archivada, eliminada o de otro curso «no existe» para el estudiante.
        if (!misiones.esVisibleParaEstudiante(misionId, usuarioActual.id())) {
            throw new RecursoNoEncontradoException("Esta misión no está disponible.");
        }
        return misiones.findWithDetalleByIdAndEliminadaFalse(misionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Esta misión no está disponible."));
    }

    private Ensenanza ensenanzaEditable(Long misionId) {
        Ensenanza ensenanza = ensenanzas.findByEstudianteIdAndMisionId(usuarioActual.id(), misionId)
                .orElseThrow(() -> ReglaNegocioException.estadoInvalido("Primero responde el caso inicial."));
        if (ensenanza.getEstado() == EstadoEnsenanza.COMPLETADA) {
            throw ReglaNegocioException.estadoInvalido("Ya completaste esta misión; tu entrega no se puede modificar.");
        }
        return ensenanza;
    }

    private static Desafio casoDeTipo(Mision mision, TipoDesafio tipo) {
        return casosDeTipo(mision, tipo).stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("Misión sin caso " + tipo));
    }

    private static List<Desafio> casosDeTipo(Mision mision, TipoDesafio tipo) {
        return mision.getDesafios().stream().filter(d -> d.getTipo() == tipo).toList();
    }

    private EjecutorEnsenanza ejecutor(Mision mision) {
        EjecutorEnsenanza e = ejecutores.get(mision.getTipoEnsenanza());
        if (e == null) {
            throw new IllegalStateException("No hay ejecutor para " + mision.getTipoEnsenanza());
        }
        return e;
    }

    private static String preguntaPara(Mision mision, TipoPatron patron) {
        String generica = mision.getTipoEnsenanza() == TipoEnsenanza.SECUENCIA
                ? PREGUNTA_GENERICA_SECUENCIA : PREGUNTA_GENERICA;
        if (patron == null) {
            return generica;
        }
        return mision.getPatrones().stream().filter(p -> p.getTipo() == patron)
                .map(PatronError::getPreguntaGuia).findFirst().orElse(generica);
    }

    private MisionEstudianteDto aDto(Mision m, Ensenanza e) {
        // Las tarjetas van en su posición barajada y sin el orden válido.
        Function<Desafio, MisionEstudianteDto.Caso> caso = d ->
                new MisionEstudianteDto.Caso(d.getId(), d.getEnunciado(), d.getPrecio(), d.getPorcentaje(),
                        d.getTarjetas().stream().sorted(Comparator.comparingInt(TarjetaPaso::getPosicion))
                                .map(t -> new MisionEstudianteDto.Tarjeta(t.getId(), t.getTexto())).toList());
        EnsenanzaDto ensenanzaDto = null;
        if (e != null) {
            List<EnsenanzaDto.Version> historial = versiones.findByEnsenanzaIdOrderByNumeroAsc(e.getId()).stream()
                    .map(v -> new EnsenanzaDto.Version(v.getNumero(), v.isCorrecta(), v.getResultadoObtenido(),
                            v.getPatronDetectado(), v.getJustificacion(), v.getCreadoEn(),
                            v.getPasos().stream().map(p -> new EnsenanzaDto.PasoDto(p.getOrden(), p.getOperacion(),
                                    p.getOperandoA(), p.getOperandoB(), p.getTarjetaId(), p.getTexto())).toList()))
                    .toList();
            boolean completada = e.getEstado() == EstadoEnsenanza.COMPLETADA;
            Desafio transferencia = casoDeTipo(m, TipoDesafio.TRANSFERENCIA);
            BigDecimal solucionFinal = completada ? transferencia.getResultadoEsperado() : null;
            List<String> ordenFinal = completada && m.getTipoEnsenanza() == TipoEnsenanza.SECUENCIA
                    ? transferencia.getTarjetas().stream().filter(t -> !t.esDistractor())
                    .sorted(Comparator.comparing(TarjetaPaso::getOrdenCorrecto)).map(TarjetaPaso::getTexto).toList()
                    : null;
            ensenanzaDto = new EnsenanzaDto(e.getEstado(), e.getRespuestaInicial(), e.getOrdenInicial(),
                    e.getExplicacionInicial(), historial, e.getRespuestaTransferencia(), e.getOrdenTransferencia(),
                    e.getTransferenciaCorrecta(), solucionFinal, ordenFinal, e.getReflexion());
        }
        return new MisionEstudianteDto(m.getId(), m.getTitulo(), m.getObjetivo(), m.getContexto(), m.getCodigoOA(),
                AsignaturaDto.de(m.getAsignatura()), m.getTipoEnsenanza(),
                m.getTipoCalculo(), caso.apply(casoDeTipo(m, TipoDesafio.INICIAL)),
                casosDeTipo(m, TipoDesafio.PRUEBA).stream().map(caso).toList(),
                caso.apply(casoDeTipo(m, TipoDesafio.TRANSFERENCIA)),
                m.getRecursos().stream().map(r -> new MisionEstudianteDto.Recurso(r.getTitulo(), r.getTipo(),
                        r.getContenido())).toList(),
                ensenanzaDto);
    }
}
