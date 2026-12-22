package cl.reverso.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Lo que hizo Robi en una prueba, paso a paso. El esquema de {@code casos} cambia según el tipo
 * de enseñanza (operaciones con números o tarjetas ordenadas): por eso es un documento y no una tabla.
 */
@Document("trazas_robi")
@CompoundIndex(name = "mision_fecha", def = "{'misionId': 1, 'fecha': -1}")
public record TrazaRobi(@Id String id, Long misionId, Long estudianteId, String estudiante, int version,
                        boolean correcta, String patron, List<Map<String, Object>> casos, Instant fecha) {
}
