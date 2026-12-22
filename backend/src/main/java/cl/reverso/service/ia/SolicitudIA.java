package cl.reverso.service.ia;

import java.util.List;
import java.util.Map;

/**
 * Lo que se le envía a un modelo.
 *
 * @param esquema   JSON Schema de la respuesta, o {@code null} si se espera texto
 * @param maxTokens largo máximo de la respuesta (controla tiempo y costo)
 */
public record SolicitudIA(String sistema, List<Turno> turnos, Map<String, Object> esquema, int maxTokens) {

    /** @param rol «user» o «assistant» */
    public record Turno(String rol, String texto) { }
}
