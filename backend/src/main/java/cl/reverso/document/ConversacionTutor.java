package cl.reverso.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Conversación de un estudiante con el tutor en una misión. Va en MongoDB porque es un documento
 * que crece con mensajes anidados y siempre se lee completo: en SQL serían dos tablas y un JOIN.
 */
@Document("conversaciones_tutor")
@CompoundIndexes({
        @CompoundIndex(name = "estudiante_mision", def = "{'estudianteId': 1, 'misionId': 1}", unique = true),
        @CompoundIndex(name = "docente_fecha", def = "{'docenteId': 1, 'actualizadaEn': -1}")
})
public class ConversacionTutor {

    /** Se conservan solo los últimos mensajes para que el documento no crezca sin límite. */
    public static final int MAX_MENSAJES = 60;

    @Id
    private String id;
    private Long estudianteId;
    private String estudiante;
    private Long misionId;
    private String mision;
    private Long docenteId;
    /** El estudiante escribió algo que necesita la atención de un adulto. */
    private boolean alerta;
    private Instant actualizadaEn;
    private List<Mensaje> mensajes = new ArrayList<>();

    /** Quién escribió el mensaje. */
    public enum Autor { ESTUDIANTE, TUTOR }

    /** De dónde salió la respuesta del tutor. GUIA es la pregunta preparada por el docente, sin IA. */
    public enum Origen { IA_LOCAL, IA_PREMIUM, GUIA }

    public record Mensaje(Autor autor, String texto, Origen origen, Instant fecha) { }

    protected ConversacionTutor() { }

    public ConversacionTutor(Long estudianteId, String estudiante, Long misionId, String mision, Long docenteId) {
        this.estudianteId = estudianteId;
        this.estudiante = estudiante;
        this.misionId = misionId;
        this.mision = mision;
        this.docenteId = docenteId;
    }

    public void agregar(Autor autor, String texto, Origen origen) {
        actualizadaEn = Instant.now();
        mensajes.add(new Mensaje(autor, texto, origen, actualizadaEn));
        if (mensajes.size() > MAX_MENSAJES) {
            mensajes = new ArrayList<>(mensajes.subList(mensajes.size() - MAX_MENSAJES, mensajes.size()));
        }
    }

    public void marcarAlerta() { alerta = true; }

    public String getId() { return id; }
    public Long getEstudianteId() { return estudianteId; }
    public String getEstudiante() { return estudiante; }
    public Long getMisionId() { return misionId; }
    public String getMision() { return mision; }
    public Long getDocenteId() { return docenteId; }
    public boolean isAlerta() { return alerta; }
    public Instant getActualizadaEn() { return actualizadaEn; }
    public List<Mensaje> getMensajes() { return List.copyOf(mensajes); }
}
