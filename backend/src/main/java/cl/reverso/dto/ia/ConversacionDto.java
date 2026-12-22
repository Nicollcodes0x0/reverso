package cl.reverso.dto.ia;

import cl.reverso.document.ConversacionTutor;

import java.time.Instant;
import java.util.List;

public record ConversacionDto(String id, Long misionId, String mision, String estudiante, boolean alerta,
                              Instant actualizadaEn, List<ConversacionTutor.Mensaje> mensajes) {

    public static ConversacionDto de(ConversacionTutor c) {
        return new ConversacionDto(c.getId(), c.getMisionId(), c.getMision(), c.getEstudiante(), c.isAlerta(),
                c.getActualizadaEn(), c.getMensajes());
    }

    /** Lo que ve el estudiante: sin la marca de alerta. */
    public static ConversacionDto paraEstudiante(ConversacionTutor c) {
        return new ConversacionDto(c.getId(), c.getMisionId(), c.getMision(), c.getEstudiante(), false,
                c.getActualizadaEn(), c.getMensajes());
    }
}
