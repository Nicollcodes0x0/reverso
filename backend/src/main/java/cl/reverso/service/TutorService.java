package cl.reverso.service;

import cl.reverso.dto.comun.PaginaDto;
import cl.reverso.dto.ia.ConversacionDto;
import org.springframework.data.domain.Pageable;

/** Tutor con IA: hace preguntas para que el estudiante encuentre su error, nunca entrega la solución. */
public interface TutorService {

    /** Conversación del estudiante en la misión (vacía si aún no escribe). */
    ConversacionDto conversacion(Long misionId);

    ConversacionDto enviar(Long misionId, String mensaje);

    /** Conversaciones de los estudiantes, para que el docente las revise. */
    PaginaDto<ConversacionDto> delDocente(Pageable pageable);
}
