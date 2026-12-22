package cl.reverso.dto.ia;

import cl.reverso.document.TrazaRobi;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record TrazaDto(String id, String estudiante, int version, boolean correcta, String patron,
                       List<Map<String, Object>> casos, Instant fecha) {

    public static TrazaDto de(TrazaRobi t) {
        return new TrazaDto(t.id(), t.estudiante(), t.version(), t.correcta(), t.patron(), t.casos(), t.fecha());
    }
}
