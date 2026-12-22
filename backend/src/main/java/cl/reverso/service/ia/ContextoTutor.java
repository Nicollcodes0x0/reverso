package cl.reverso.service.ia;

import cl.reverso.entity.Desafio;
import cl.reverso.entity.Ensenanza;
import cl.reverso.entity.Mision;
import cl.reverso.entity.PatronError;
import cl.reverso.entity.TarjetaPaso;
import cl.reverso.entity.TipoDesafio;
import cl.reverso.entity.TipoPatron;
import cl.reverso.entity.VersionEnsenanza;
import cl.reverso.exception.RecursoNoEncontradoException;
import cl.reverso.exception.ReglaNegocioException;
import cl.reverso.repository.EnsenanzaRepository;
import cl.reverso.repository.MisionRepository;
import cl.reverso.repository.VersionEnsenanzaRepository;
import cl.reverso.security.UsuarioActual;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Lee de PostgreSQL lo que el tutor necesita saber. Está aparte del servicio para que la transacción
 * termine antes de llamar a la IA, que puede tardar varios segundos.
 */
@Component
public class ContextoTutor {

    private static final String PREGUNTA_GENERAL =
            "Revisa tus pasos uno por uno: ¿qué le pediste a Robi que hiciera en cada uno y por qué?";

    private final MisionRepository misiones;
    private final EnsenanzaRepository ensenanzas;
    private final VersionEnsenanzaRepository versiones;
    private final UsuarioActual usuarioActual;

    public ContextoTutor(MisionRepository misiones, EnsenanzaRepository ensenanzas,
                         VersionEnsenanzaRepository versiones, UsuarioActual usuarioActual) {
        this.misiones = misiones;
        this.ensenanzas = ensenanzas;
        this.versiones = versiones;
        this.usuarioActual = usuarioActual;
    }

    /**
     * @param resumen      texto para el modelo; nunca incluye la respuesta correcta
     * @param preguntaGuia pregunta preparada por el docente, para responder sin IA
     * @param soluciones   lo que el tutor no puede decir (se revisa en su respuesta)
     */
    public record Datos(Long misionId, String mision, Long docenteId, Long estudianteId, String estudiante,
                        String resumen, String preguntaGuia, Soluciones soluciones) { }

    /** @param resultados cifras correctas; {@code pasos}: tarjetas válidas de cada caso, en orden */
    public record Soluciones(List<String> resultados, List<List<String>> pasos) { }

    @Transactional(readOnly = true)
    public Datos leer(Long misionId) {
        Long estudianteId = usuarioActual.id();
        if (!misiones.esVisibleParaEstudiante(misionId, estudianteId)) {
            throw new RecursoNoEncontradoException("La misión no existe o ya no está disponible.");
        }
        Mision mision = misiones.findWithDetalleByIdAndEliminadaFalse(misionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La misión no existe o ya no está disponible."));
        Ensenanza ensenanza = ensenanzas.findByEstudianteIdAndMisionId(estudianteId, misionId)
                .orElseThrow(() -> ReglaNegocioException.estadoInvalido(
                        "Primero responde el caso inicial. Después el tutor te puede acompañar."));
        List<VersionEnsenanza> historial = versiones.findByEnsenanzaIdOrderByNumeroAsc(ensenanza.getId());
        VersionEnsenanza ultima = historial.isEmpty() ? null : historial.get(historial.size() - 1);
        TipoPatron patron = ultima == null ? null : ultima.getPatronDetectado();
        String pregunta = mision.getPatrones().stream().filter(p -> p.getTipo() == patron)
                .map(PatronError::getPreguntaGuia).findFirst().orElse(PREGUNTA_GENERAL);
        return new Datos(misionId, mision.getTitulo(), mision.getDocente().getId(), estudianteId,
                ensenanza.getEstudiante().getNombre(), resumen(mision, ultima, patron, pregunta), pregunta,
                soluciones(mision));
    }

    private static String resumen(Mision m, VersionEnsenanza ultima, TipoPatron patron, String pregunta) {
        StringBuilder sb = new StringBuilder("Asignatura: ").append(m.getAsignatura().getNombre())
                .append("\nMisión: ").append(m.getTitulo())
                .append("\nObjetivo: ").append(m.getObjetivo())
                .append("\nSituación: ").append(m.getContexto());
        m.getDesafios().stream().filter(d -> d.getTipo() == TipoDesafio.PRUEBA).findFirst().ifPresent(d -> {
            sb.append("\nCaso que está trabajando: ").append(d.getEnunciado());
            if (!d.getTarjetas().isEmpty()) {
                sb.append("\nTarjetas disponibles (barajadas, algunas sobran): ").append(d.getTarjetas().stream()
                        .sorted(Comparator.comparingInt(TarjetaPaso::getPosicion))
                        .map(TarjetaPaso::getTexto).collect(Collectors.joining("; ")));
            }
        });
        if (ultima == null) {
            return sb.append("\nEl estudiante aún no prueba sus pasos con Robi.").toString();
        }
        sb.append("\nPasos que enseñó en su último intento: ").append(ultima.getPasos().stream()
                .map(p -> p.getTexto() != null ? p.getTexto()
                        : p.getOperacion() + " " + p.getOperandoA() + " y " + p.getOperandoB())
                .collect(Collectors.joining("; ")));
        if (ultima.isCorrecta()) {
            sb.append("\nRobi lo resolvió bien. Ayuda a explicar por qué funciona.");
        } else {
            if (patron != null) {
                sb.append("\nError detectado: ").append(patron.getDescripcion());
            }
            sb.append("\nPregunta sugerida por el docente: ").append(pregunta);
        }
        return sb.toString();
    }

    private static Soluciones soluciones(Mision m) {
        return new Soluciones(
                m.getDesafios().stream().map(Desafio::getResultadoEsperado).filter(Objects::nonNull)
                        .map(r -> r.toBigInteger().toString()).toList(),
                m.getDesafios().stream().filter(d -> !d.getTarjetas().isEmpty())
                        .map(d -> d.getTarjetas().stream().filter(t -> !t.esDistractor())
                                .sorted(Comparator.comparing(TarjetaPaso::getOrdenCorrecto))
                                .map(TarjetaPaso::getTexto).toList()).toList());
    }
}
